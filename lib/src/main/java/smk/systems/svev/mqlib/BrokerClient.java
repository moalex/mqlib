package smk.systems.svev.mqlib;

import com.rabbitmq.client.*;
import smk.systems.svev.mqlib.models.Message;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeoutException;

public class BrokerClient extends Client {
    public BrokerClient() throws IOException, TimeoutException {
        super();
    }

    public BrokerClient(String url_, String prefix_) throws IOException, TimeoutException {
        super(url_, prefix_);
    }

    public BrokerClient(String url_) throws IOException, TimeoutException {
        super(url_);
    }


    @Override
    public void declare() throws IOException {
        channel.exchangeDeclare(configuration.getExchangeName(), BuiltinExchangeType.TOPIC, true);

        channel.queueDeclare(configuration.getXmlQueueName(), true, false, false, null);
        channel.queueBind(configuration.getXmlQueueName(), configuration.getExchangeName(), configuration.getXmlRoutingKey());
    }


    public void sendToWeb(Message message) throws IOException {
        message.setFrom("broker");
        channel.basicPublish(
                configuration.getExchangeName(),
                configuration.getBrokerRoutingKey(),
                null,
                jsonEncode(message).getBytes("UTF-8")
        );
    }

    public void receive(DeliverCallback deliverCallback) throws IOException {
        Consumer consumer = new DefaultConsumer(channel) {
            @Override
            public void handleDelivery(String consumerTag, Envelope envelope,
                                       AMQP.BasicProperties properties, byte[] body) throws IOException {
//                String data = new String(body, "UTF-8");


                deliverCallback.handle(consumerTag, new Delivery(envelope, properties, body));
//                System.out.println(" [x] Received '" + envelope.getRoutingKey() + "':'" + message + "'");
            }
        };
        channel.basicConsume(configuration.getXmlQueueName(), true, consumer);
    }
}
