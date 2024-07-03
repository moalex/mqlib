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
import smk.systems.svev.mqlib.models.Status;
import smk.systems.svev.mqlib.models.Message;

public class Client {
    protected Logger logger = Logger.getLogger(Client.class.getName());
    protected RabbitConnection rabbitConnection;
    protected String moduleName;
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
     * @param moduleName
     * @param prefix_
     * @param url_
     * @throws IOException
     * @throws TimeoutException
     */
    protected Client(String moduleName,  String prefix_, String url_) throws IOException, TimeoutException {
        this.moduleName = moduleName;

        this.objectMapper = new ObjectMapper();

        this.rabbitConnection = new RabbitConnection();
        this.channel = this.rabbitConnection.connectChannel(url_);

        this.conditionFactory = new ConditionFactory(this.moduleName, prefix_);
        this.conditionFactory.getCondition().declareAndBind(this.channel);

        AMQP.BasicProperties.Builder basicPropertiesBuilder = new AMQP.BasicProperties.Builder();
        basicPropertiesBuilder.contentType("application/json");
        this.basicProperties = basicPropertiesBuilder.build();

        this.statusCondition = this.conditionFactory.newCondition("status");
        this.consumerFactory = new ConsumerFactory(this.channel, this.statusCondition);
    }

    public void send(String toModuleName, Message message) throws IOException {
        message.setTo(toModuleName);
        this.send(message);
    }
    public void send(Message message) throws IOException {
        message.setFrom(moduleName);
//        String messageData = message.toString();
        Condition publishCondition = conditionFactory.newCondition(message.getTo());
        Status status = new Status(channel, statusCondition, moduleName, message.getMessageId());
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

    public void receive(DeliverCallback deliverCallback) throws IOException {
        Consumer consumer = consumerFactory.newConsumer(moduleName, deliverCallback);

        channel.basicConsume(conditionFactory.getQueueName(), true, consumer);
    }


    protected void receiveWhile(DeliverCallback deliverCallback) throws IOException, InterruptedException {
            Consumer consumer = consumerFactory.newConsumer(moduleName, deliverCallback);

            while (true) {
                Thread.sleep(1000);
                channel.basicConsume(conditionFactory.getQueueName(), true, consumer);
            }
    }


    public Thread receiveAsync(DeliverCallback deliverCallback) throws InterruptedException {
        this.receiveThread = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    receiveWhile(deliverCallback);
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

    public String getModuleName(){
        return this.moduleName;
    }
}
