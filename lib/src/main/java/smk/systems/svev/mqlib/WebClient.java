package smk.systems.svev.mqlib;

import com.rabbitmq.client.*;
import smk.systems.svev.mqlib.common.Client;
import smk.systems.svev.mqlib.models.Message;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeoutException;

public class WebClient extends Client {


    public WebClient() throws IOException, TimeoutException {
        super();
    }

    public WebClient(String url_, String prefix_) throws IOException, TimeoutException {
        super(url_, prefix_);
    }

    public WebClient(String url_) throws IOException, TimeoutException {
        super(url_);
    }


    @Override
    public void declare() throws IOException {
        logger.info("exchangeName: " + configuration.getExchangeName());
        channel.exchangeDeclare(configuration.getExchangeName(), BuiltinExchangeType.TOPIC, true);

        logger.info("webRoutingKey: " + configuration.getWebRoutingKey());
        logger.info("webQueueName: " + configuration.getWebQueueName());
        channel.queueDeclare(configuration.getWebQueueName(), true, false, false, null);

        logger.info("brokerRoutingKey: " + configuration.getBrokerRoutingKey());
        logger.info("brokerQueueName: " + configuration.getBrokerQueueName());
        channel.queueDeclare(configuration.getBrokerQueueName(), true, false, false, null);
        channel.queueBind(configuration.getBrokerQueueName(), configuration.getExchangeName(), configuration.getBrokerRoutingKey());
    }

    public void send(String clientId, String massageData) throws IOException {
        this.send(clientId, massageData, false);
    }

    public void send(String clientId, String massageData, Boolean toBroker) throws IOException {
        if (toBroker)
            this.send(clientId, massageData, configuration.getXmlRoutingKey());
        else
            this.send(clientId, massageData, configuration.getWebRoutingKey());;
    }

    public void send(String clientId, String massageData, String messageRoutingKey) throws IOException {
        Message message = new Message();
        message.setFrom("web");
        message.setClientId(clientId);
        message.setRoutingKey(messageRoutingKey);
        message.setData(massageData);
        String data = jsonEncode(message);
        channel.basicPublish(
                configuration.getExchangeName(),
                configuration.getWebRoutingKey(),
                null,
                data.getBytes("UTF-8")
        );
    }

    public void receive(DeliverCallback deliverCallback) throws IOException {
        Consumer consumer = new DefaultConsumer(channel) {
            @Override
            public void handleDelivery(String consumerTag, Envelope envelope,
                                       AMQP.BasicProperties properties, byte[] body) throws IOException {
                String data = new String(body, "UTF-8");


                deliverCallback.handle(consumerTag, new Delivery(envelope, properties, body));
//                System.out.println(" [x] Received '" + envelope.getRoutingKey() + "':'" + message + "'");
            }
        };
        channel.basicConsume(configuration.getBrokerQueueName(), true, consumer);
    }
}
