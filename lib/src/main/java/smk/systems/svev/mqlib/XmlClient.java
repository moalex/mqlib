package smk.systems.svev.mqlib;

import com.rabbitmq.client.*;
import smk.systems.svev.mqlib.common.Client;
import smk.systems.svev.mqlib.models.Message;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeoutException;

public class XmlClient extends Client {
    public XmlClient() throws IOException, TimeoutException {
        super();
    }

    public XmlClient(String url_, String prefix_) throws IOException, TimeoutException {
        super(url_, prefix_);
    }

    public XmlClient(String url_) throws IOException, TimeoutException {
        super(url_);
    }


    @Override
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
                jsonEncode(message).getBytes("UTF-8")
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
        Consumer consumer = new DefaultConsumer(channel) {
            @Override
            public void handleDelivery(String consumerTag, Envelope envelope,
                                       AMQP.BasicProperties properties, byte[] body) throws IOException {
                String data = new String(body, "UTF-8");


                deliverCallback.handle(consumerTag, new Delivery(envelope, properties, data.getBytes(StandardCharsets.UTF_8)));
//                System.out.println(" [x] Received '" + envelope.getRoutingKey() + "':'" + message + "'");
            }
        };
        channel.basicConsume(configuration.getWebQueueName(), true, consumer);
    }
}
