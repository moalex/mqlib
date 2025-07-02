package ru.smk_systems.svev.mqlib;

import com.rabbitmq.client.*;

import java.nio.charset.StandardCharsets;
import java.io.IOException;
import java.util.concurrent.TimeoutException;

import com.fasterxml.jackson.databind.ObjectMapper;
import ru.smk_systems.svev.mqlib.common.Condition;
import ru.smk_systems.svev.mqlib.common.ConditionFactory;
import ru.smk_systems.svev.mqlib.common.RabbitConnection;
import ru.smk_systems.svev.mqlib.models.*;
import static ru.smk_systems.svev.mqlib.models.constants.Message.*;

public abstract class Client {
    protected RabbitConnection rabbitConnection;
    protected Connection connection;
    protected ModuleName moduleName;
    protected Integer modulePosition;
    protected ConditionFactory conditionFactory;
    protected Condition statusCondition;

    protected AMQP.BasicProperties basicProperties;
    protected ClientConsumerFactory clientConsumerFactory;
    protected ObjectMapper objectMapper;
    protected Channel channel = null;
    protected Integer prefetchCount;
    protected Integer consumerDelay = 1000;
    protected Thread receiveThread;
    private boolean silent = false;
    private boolean autoAck = true;

    private boolean multiple = false;

    /**
     *
     * @param moduleName ModuleName with single element
     * @param prefix_ Exchange, queues and route names prefix
     * @param url_ RabbitMQ Connection url,
     *             for example: "amqp://guest:guest@fisndv.smk-systems.ru:5672"
     * @throws IOException
     * @throws TimeoutException
     */
    protected Client(ModuleName moduleName, String prefix_, String url_) throws IOException, TimeoutException {
        this.moduleName = moduleName;

        this.objectMapper = new ObjectMapper();

        this.rabbitConnection = new RabbitConnection();
        this.channel = this.rabbitConnection.connectChannel(url_, true);

        this.connection = this.rabbitConnection.getConnection();
        this.conditionFactory = new ConditionFactory(getModuleName(), prefix_);
        this.conditionFactory.getCondition().declare(this.channel);

        AMQP.BasicProperties.Builder basicPropertiesBuilder = new AMQP.BasicProperties.Builder();
        basicPropertiesBuilder.contentType("application/json");
        this.basicProperties = basicPropertiesBuilder.build();

        this.statusCondition = conditionFactory.newCondition("status");
        this.clientConsumerFactory = new ClientConsumerFactory(this.channel, this.statusCondition);
    }

    /**
     *  Create Client
     * @param moduleName
     * @param prefix_
     * @param url_
     * @param automaticRecoveryEnabled default `true`
     * @throws IOException
     * @throws TimeoutException
     */
    protected Client(ModuleName moduleName, String prefix_, String url_, Boolean automaticRecoveryEnabled) throws IOException, TimeoutException {
        this.moduleName = moduleName;

        this.objectMapper = new ObjectMapper();

        this.rabbitConnection = new RabbitConnection();
        this.channel = this.rabbitConnection.connectChannel(url_, automaticRecoveryEnabled);

        this.connection = this.rabbitConnection.getConnection();
        this.conditionFactory = new ConditionFactory(getModuleName(), prefix_);
        this.conditionFactory.getCondition().declare(this.channel);

        AMQP.BasicProperties.Builder basicPropertiesBuilder = new AMQP.BasicProperties.Builder();
        basicPropertiesBuilder.contentType("application/json");
        this.basicProperties = basicPropertiesBuilder.build();

        this.statusCondition = conditionFactory.newCondition("status");
        this.clientConsumerFactory = new ClientConsumerFactory(this.channel, this.statusCondition);
    }

    /**
     * Send message to message.getTo().getFirst() module
     * @param message
     * @throws IOException
     */
    public void send(Message message) {
        ModuleName fromModuleName = message.getFrom();
        fromModuleName.prepend(getModuleName());
        message.setFrom(fromModuleName);
        Condition publishCondition = conditionFactory.newCondition(message.getTo().getFirst());
        Status status = new Status(channel, statusCondition, getModuleName(), message.getId(), message.getAction(), message.getFrom().getLast());
        try {
            channel.basicPublish(
                    publishCondition.getExchangeName(),
                    publishCondition.getRouteName(),
                    basicProperties,
                    message.toString().getBytes(StandardCharsets.UTF_8)
            );
            if (!silent) {
                status.setStatus("SENDED");
//                status.setStatusMessage(message.getBody());
                status.send();
            }
        } catch (IOException e) {
            status.setStatus("ERROR");
            status.setStatusMessage(e.getMessage());
            try {
                if (!silent) status.send();
            } catch (IOException ex) {
                System.err.println("Status `"+e.getMessage()+"` on Message ERROR, can't by send to Error queue");
//                throw new RuntimeException(ex);
            }
        }
    }

    /**
     * Send custom status message to status queue, without event (error) details
     * @param message for getting params Message.getId
     *                  and Message.getFrom().getLast() (author)
     * @param statusName SENDED, RECEIVED, ERROR or another one
     * @throws IOException
     */
    public void sendCustomStatus(Message message, String statusName) throws IOException {
        if (silent) return;
        sendCustomStatus(message, statusName, null);
    }

    public void sendAck(Message incomingMessage, Long deliveryTag){
        try {
            channel.basicAck(deliveryTag, multiple);
            Status status = new Status(channel, statusCondition, getModuleName(), incomingMessage.getId(), incomingMessage.getAction(), incomingMessage.getFrom().getLast());
            status.setStatus("RECEIVED");
//            status.setStatusMessage(incomingMessage.getBody());
            status.send();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void sendNack(Long deliveryTag){
        sendNack(null, deliveryTag, true);
    }

    public void sendNack(Message incomingMessage,Long deliveryTag){
        sendNack(incomingMessage, deliveryTag, true);
    }

    public void sendNack(Message incomingMessage, Long deliveryTag, boolean requeue) {
        try {
            Status status;
            channel.basicNack(deliveryTag, multiple, requeue);
            if (incomingMessage != null) {
                status = new Status(channel, statusCondition, getModuleName(), incomingMessage.getId(), incomingMessage.getAction(), incomingMessage.getFrom().getLast());
                status.setStatusMessage("UNACKNOWLEDGED: ");
            } else {
                status = new Status(channel, statusCondition, getModuleName(), null, BASE, null);
                status.setStatusMessage("UNACKNOWLEDGED: No message");
            }
            status.setStatus("ERROR");
            if (!isSilent())
                status.send();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void sendReject(Long deliveryTag) {
        sendReject(null, deliveryTag, false);
    }

    public void sendReject(Message incomingMessage, Long deliveryTag) {
        sendReject(incomingMessage, deliveryTag, false);
    }
    public void sendReject(Message incomingMessage, Long deliveryTag, boolean requeue){
        try {
            channel.basicReject(deliveryTag, requeue);
            Status status;
            if (incomingMessage != null) {
                status = new Status(channel, statusCondition, getModuleName(), incomingMessage.getId(), incomingMessage.getAction(), incomingMessage.getFrom().getLast());
                status.setStatusMessage("REJECT: ");
            } else {
                status = new Status(channel, statusCondition, getModuleName(), null, BASE, null);
                status.setStatusMessage("REJECT: no message");
            }
            status.setStatus("ERROR");
            if (!isSilent())
                status.send();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Send custom status message to status queue
     * @param message for getting params Message.getId
     *                  and Message.getFrom().getLast() (author)
     * @param statusName SENDED, RECEIVED, ERROR or another one
     * @param statusMessage Event (error) details
     * @throws IOException
     */
    public void sendCustomStatus(Message message, String statusName, String statusMessage) throws IOException {
        if (silent) return;

        Status customStatus = new Status(channel, statusCondition, getModuleName(), message.getId(), message.getAction(), message.getAuthor());
        customStatus.setStatus(statusName);

        if (statusMessage != null) if (!statusMessage.isEmpty()) {
            customStatus.setStatusMessage(statusMessage);
        }
        customStatus.send();
    }

    public MessageGetResponse receive() throws IOException {
        if (prefetchCount != null) {
            channel.basicQos(prefetchCount);
        }
        GetResponse getResponse = channel.basicGet(conditionFactory.getQueueName(), autoAck);
        Message incomingMessage = null;
        if (getResponse == null) return null;
        if (getResponse.getBody().length > 0) {
            String messageJson = new String(getResponse.getBody(), StandardCharsets.UTF_8);
            incomingMessage = Message.fromString(messageJson);
            if ((!silent) && (autoAck)) {
                Status status = new Status(channel, statusCondition, getModuleName(), incomingMessage.getId(), incomingMessage.getAction(), incomingMessage.getFrom().getLast());
                status.setStatus("RECEIVED");
//                status.setStatusMessage(incomingMessage.getBody());
                status.send();
            }
            ModuleName toModuleName = incomingMessage.getTo();
            toModuleName.shift();
            incomingMessage.setTo(toModuleName);
        }
        MessageGetResponse response = new MessageGetResponse(getResponse.getEnvelope(), getResponse.getProps(), incomingMessage, getResponse.getMessageCount());
        return response;
    }

    protected void receiveThread(MessageReceiverCallback messageReceiverCallback) throws IOException, InterruptedException {
            Consumer consumer = clientConsumerFactory.newConsumer(this, messageReceiverCallback, silent);

            Thread.sleep(consumerDelay);
            if (prefetchCount != null) {
                channel.basicQos(prefetchCount);
            }
            channel.basicConsume(conditionFactory.getQueueName(), autoAck, consumer);
    }


    /**
     * Async consuming messages
     * @param messageReceiverCallback Example:
     *  (consumerTag, delivery) -> {
            Message messageXml = Message.fromString(new String(delivery.getBody(), "UTF-8"));

            System.out.println(xmlClient.getModuleName() +" <-- " + messageXml.getFrom().getFirst());
            xmlClient.send(messageXml);
        }
     * @return Thread with consuming process
     * @throws InterruptedException
     */
    public Thread receiveAsync(MessageReceiverCallback messageReceiverCallback) throws InterruptedException {
        this.receiveThread = new Thread(() -> {
            try {
                receiveThread(messageReceiverCallback);
            } catch (IOException | InterruptedException e) {
                throw new RuntimeException(e);
            }
        });
        this.receiveThread.start();
        return this.receiveThread;
    }

    /**
     * Get current ModuleName as String
     * @return
     */
    public String getModuleName(){
        return this.moduleName.getFirst();
    }

    public void closeConnection() throws IOException, InterruptedException {
        if (receiveThread.isAlive()) {
            Thread.sleep(consumerDelay);
            receiveThread.interrupt();
        }
        getConnection().close();
    }

    public void setPrefetchCount(Integer prefetchCount) {
        this.prefetchCount = prefetchCount;
        /*try {
            this.channel.basicQos(prefetchCount);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }*/
    }

    public void setConsumerDelay(Integer consumerDelay) {
        this.consumerDelay = consumerDelay;
    }

    public Connection getConnection(){
        return this.connection;
    }

    /**
     *
     * @return
     */
    public ConnectionFactory getConnectionFactory(){
        return this.rabbitConnection.getConnectionFactory();
    }
    public Channel getChannel(){
        return channel;
    }

    /**
     * Disable status messages
     * @param silent
     */
    public void setSilent(boolean silent) {
        this.silent = silent;
    }

    public boolean isSilent(){
        return this.silent;
    }


    /**
     * Disable autoAck
     * @param autoAck
     */
    public void setAutoAck(boolean autoAck){
        this.autoAck = autoAck;
    }

    public boolean isAutoAck(){
        return this.autoAck;
    }
}
