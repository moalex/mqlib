package smk.systems.svev.mqlib;

import com.rabbitmq.client.*;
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
        channel.exchangeDeclare(configuration.getExchangeName(), BuiltinExchangeType.TOPIC, true);

        channel.queueDeclare(configuration.getXmlQueueName(), true, false, false, null);
        channel.queueDeclare(configuration.getBrokerQueueName(), true, false, false, null);

        channel.queueDeclare(configuration.getWebQueueName(), true, false, false, null);
//        channel.queueBind(configuration.getWebQueueName(), configuration.getExchangeName(), configuration.getWebRoutingKey());
//        channel.queueBind(configuration.getBrokerQueueName(), configuration.getExchangeName(), configuration.getBrokerRoutingKey());
    }


    public void sendToWeb(Message message) throws IOException {
//        Message message = new Message();
        message.setFrom("xml");
        String data = jsonEncode(message);
        channel.basicPublish(
                configuration.getExchangeName(),
                configuration.getBrokerRoutingKey(),
                null,
                data.getBytes("UTF-8")
        );
    }


    protected void sendToBroker(Message message) throws IOException {
//        Message message = new Message();
        message.setFrom("xml");
        String data = jsonEncode(message);
        channel.basicPublish(
                configuration.getExchangeName(),
                configuration.getXmlRoutingKey(),
                null,
                data.getBytes("UTF-8")
        );
    }

    public void send(Message message) throws IOException {
        if ((Boolean) message.getViaBroker())
            sendToBroker(message);
        else sendToWeb(message);
    }

    public void receive(DeliverCallback deliverCallback) throws IOException {
        Consumer consumer = new DefaultConsumer(channel) {
            @Override
            public void handleDelivery(String consumerTag, Envelope envelope,
                                       AMQP.BasicProperties properties, byte[] body) throws IOException {
//                String data = new String(body, "UTF-8");


                System.out.println(" [x] Received '" + envelope.getRoutingKey() + "':'" + new String(body, "UTF-8") + "'");
                deliverCallback.handle(consumerTag, new Delivery(envelope, properties, body));
            }
        };
        channel.basicConsume(configuration.getWebQueueName(), true, consumer);
    }
}
