package smk.systems.svev.mqlib;

import com.rabbitmq.client.*;

import java.nio.charset.StandardCharsets;
import java.util.logging.Logger;
import java.io.IOException;
import java.util.concurrent.TimeoutException;

import com.fasterxml.jackson.databind.ObjectMapper;
import smk.systems.svev.mqlib.common.Condition;
import smk.systems.svev.mqlib.common.ConditionFactory;
import smk.systems.svev.mqlib.common.RabbitConnection;
import smk.systems.svev.mqlib.models.ModuleName;
import smk.systems.svev.mqlib.models.MessageReceiverCallback;
import smk.systems.svev.mqlib.models.Status;
import smk.systems.svev.mqlib.models.Message;

public class Client {
    protected Logger logger = Logger.getLogger(Client.class.getName());
    protected RabbitConnection rabbitConnection;

    protected Connection connection;
    protected ModuleName moduleName;
    protected Integer modulePosition;
    protected ConditionFactory conditionFactory;
    protected Condition statusCondition;

    protected AMQP.BasicProperties basicProperties;
    protected ConsumerFactory consumerFactory;
    protected ObjectMapper objectMapper;
    protected Channel channel = null;
    protected DeliverCallback deliverCallbackForSubscribe;
    protected Thread receiveThread;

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
        this.channel = this.rabbitConnection.connectChannel(url_);
        this.connection = this.rabbitConnection.getConnection();
        this.conditionFactory = new ConditionFactory(getModuleName(), prefix_);
        this.conditionFactory.getCondition().declareAndBind(this.channel);

        AMQP.BasicProperties.Builder basicPropertiesBuilder = new AMQP.BasicProperties.Builder();
        basicPropertiesBuilder.contentType("application/json");
        this.basicProperties = basicPropertiesBuilder.build();

        this.statusCondition = this.conditionFactory.newCondition("status");
        this.consumerFactory = new ConsumerFactory(this.channel, this.statusCondition);
    }

    /**
     * Send message to message.getTo().getFirst() module
     * @param message
     * @throws IOException
     */
    public void send(Message message) throws IOException {
        ModuleName fromModuleName = message.getFrom();
        fromModuleName.prepend(getModuleName());
        message.setFrom(fromModuleName);
//        String messageData = message.toString();
        Condition publishCondition = conditionFactory.newCondition(message.getTo().getFirst());
        Status status = new Status(channel, statusCondition, getModuleName(), message.getId(), message.getFrom().getLast());
        try {
            channel.basicPublish(
                    publishCondition.getExchangeName(),
                    publishCondition.getRouteName(),
                    basicProperties,
                    message.toString().getBytes(StandardCharsets.UTF_8)
            );
            status.setStatus("SENDED");
            status.send();
        } catch (IOException e) {
            status.setStatus("ERROR");
            status.setStatusMessage(e.getMessage());
            status.send();
        }
    }

    /**
     * Send custom status message to status queue, without event (error) details
     * @param message for getting params Message.getId
     *                  and Message.getFrom().getLast() (author)
     * @param statusName SENDED, RECIEVED, ERROR or another one
     * @throws IOException
     */
    public void sendCustomStatusError(Message message, String statusName) throws IOException {
        sendCustomStatusError(message, statusName, null);
    }

    /**
     * Send custom status message to status queue
     * @param message for getting params Message.getId
     *                  and Message.getFrom().getLast() (author)
     * @param statusName SENDED, RECIEVED, ERROR or another one
     * @param statusMessage Event (error) details
     * @throws IOException
     */
    public void sendCustomStatusError(Message message, String statusName, String statusMessage) throws IOException {
        Status customStatus = new Status(channel, statusCondition, getModuleName(), message.getId(), message.getAuthor());
        customStatus.setStatus(statusName);
        if (!statusMessage.isEmpty()){
            customStatus.setStatusMessage(statusMessage);
        }
        customStatus.send();
    }

    public void receive(MessageReceiverCallback messageReceiverCallback) throws IOException {
        Consumer consumer = consumerFactory.newConsumer(getModuleName(), messageReceiverCallback);

        channel.basicConsume(conditionFactory.getQueueName(), true, consumer);
    }


    protected void receiveWhile(MessageReceiverCallback messageReceiverCallback) throws IOException, InterruptedException {
            Consumer consumer = consumerFactory.newConsumer(getModuleName(), messageReceiverCallback);

            while (true) {
                Thread.sleep(1000);
                channel.basicConsume(conditionFactory.getQueueName(), true, consumer);
            }
    }

    protected void receiveThread(MessageReceiverCallback messageReceiverCallback) throws IOException, InterruptedException {
            Consumer consumer = consumerFactory.newConsumer(getModuleName(), messageReceiverCallback);

            Thread.sleep(1000);
            channel.basicConsume(conditionFactory.getQueueName(), true, consumer);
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
        this.receiveThread = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    receiveThread(messageReceiverCallback);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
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
            Thread.sleep(1000);
            receiveThread.interrupt();
        }
        getConnection().close();
    }

    public Connection getConnection(){
        return this.connection;
    }
}
