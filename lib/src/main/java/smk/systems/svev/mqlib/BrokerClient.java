package smk.systems.svev.mqlib;

import com.rabbitmq.client.*;
import smk.systems.svev.mqlib.models.Message;
import smk.systems.svev.mqlib.models.Status;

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
        String messageData = jsonEncode(message);
        Status status = new Status(channel, configuration, message.getFrom(), message.getMessageId());
        try {
            channel.basicPublish(
                    configuration.getExchangeName(),
                    configuration.getBrokerRoutingKey(),
                    null,
                    messageData.getBytes("UTF-8")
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
        Consumer consumer = new DefaultConsumer(channel) {
            @Override
            public void handleDelivery(String consumerTag, Envelope envelope,
                                       AMQP.BasicProperties properties, byte[] body) throws IOException {
                if (body.length > 0) {
                    Message message = jsonDecode(new String(body, "UTF-8"));
                    Status status = new Status(channel, configuration, message.getFrom(), message.getMessageId());
                    status.setStatus("RECEIVED");
                    status.send();
                }
                deliverCallback.handle(consumerTag, new Delivery(envelope, properties, body));
            }
        };
        channel.basicConsume(configuration.getXmlQueueName(), true, consumer);
    }
}
