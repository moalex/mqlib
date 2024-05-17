package smk.systems.svev.mqlib;
import com.rabbitmq.client.*;
import smk.systems.svev.mqlib.config.Configuration;
import smk.systems.svev.mqlib.config.Connection;
import smk.systems.svev.mqlib.models.Message;

import java.io.IOException;
import java.util.concurrent.TimeoutException;
import java.util.logging.Logger;

public class XmlClient {
    private Logger logger = Logger.getLogger(XmlClient.class.getName());
    private Channel channel = null;
    private Configuration configuration = null;

    XmlClient() throws IOException, TimeoutException {
        this.configuration = new Configuration();
        this.connect();
        this.declare();
    }

    public void connect() throws IOException, TimeoutException {
        Connection rabbitConnection = new Connection();
        this.channel = rabbitConnection.connect(configuration.getAmqpUri());

    }

    public Channel getChannel() {
        return channel;
    }


    public void declare() throws IOException {
        logger.info("exchangeName: " + configuration.getExchangeName());
        channel.exchangeDeclare(configuration.getExchangeName(), BuiltinExchangeType.TOPIC, true);

        logger.info("brokerRoutingKey: " + configuration.getBrokerRoutingKey());
        logger.info("brokerQueueName: " + configuration.getBrokerQueueName());
        channel.queueDeclare(configuration.getBrokerQueueName(), true, false, false, null);

        logger.info("webRoutingKey: " + configuration.getWebRoutingKey());
        logger.info("webQueueName: " + configuration.getWebQueueName());
        channel.queueDeclare(configuration.getWebQueueName(), true, false, false, null);
        channel.queueBind(configuration.getWebQueueName(), configuration.getExchangeName(), configuration.getWebRoutingKey());
    }


    public void sendToWeb(Message message) throws IOException {
//        Message message = new Message();
        message.setFrom("xml");
        channel.basicPublish(
                configuration.getExchangeName(),
                configuration.getBrokerRoutingKey(),
                null,
                message.toString().getBytes("UTF-8")
        );
    }

    public void sendToBroker(Message message) throws IOException {
//        Message message = new Message();
        message.setFrom("xml");
        channel.basicPublish(
                configuration.getExchangeName(),
                configuration.getBrokerRoutingKey(),
                null,
                message.toString().getBytes("UTF-8")
        );
    }

    public void receive(DeliverCallback deliverCallback) throws IOException {
        /*Consumer consumer = new DefaultConsumer(channel) {
            @Override
            public void handleDelivery(String consumerTag, Envelope envelope,
                                       AMQP.BasicProperties properties, byte[] body) throws IOException {
                String message = new String(body, "UTF-8");
                System.out.println(" [x] Received '" + envelope.getRoutingKey() + "':'" + message + "'");
            }
        };*/
//        channel.basicConsume(configuration.getWebQueueName(), true, consumer);
        channel.basicConsume(configuration.getWebQueueName(), true, deliverCallback, consumerTag -> { });
    }
}
