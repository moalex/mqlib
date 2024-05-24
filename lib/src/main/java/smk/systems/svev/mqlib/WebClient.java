package smk.systems.svev.mqlib;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.rabbitmq.client.*;
import smk.systems.svev.mqlib.models.Message;
import smk.systems.svev.mqlib.models.Status;

import java.util.logging.Logger;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.concurrent.TimeoutException;



public class WebClient extends Client {
    Logger logger = Logger.getLogger(WebClient.class.getName());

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
//        channel.exchangeDeclare(configuration.getExchangeName(), BuiltinExchangeType.TOPIC, true);
//        channel.queueDeclare(configuration.getBrokerQueueName(), true, false, false, null);
//        channel.queueBind(configuration.getBrokerQueueName(), configuration.getExchangeName(), configuration.getBrokerRoutingKey());
    }

    public void sendToXml(String clientId, String massageData) throws IOException {
        this.sendToXml(clientId, massageData, false);
    }

    public void sendToXml(String clientId, String massageData, Boolean viaBroker) throws IOException {
        Message message = new Message();
        message.setFrom("web");
        message.setClientId(clientId);
        message.setViaBroker(viaBroker);
//        message.setRoutingKey(messageRoutingKey);
        message.setData(massageData);
        this.sendToXml(message);
    }

    public void sendToXml(Message message) throws IOException {
        String data = jsonEncode(message);
        channel.basicPublish(
                configuration.getExchangeName(),
                configuration.getWebRoutingKey(),
                null,
                data.getBytes("UTF-8")
        );
    }

    public void sendToBroker(String clientId, String massageData) throws IOException {
        Message message = new Message();
        message.setFrom("web");
        message.setClientId(clientId);
        message.setViaBroker(false);
//        message.setRoutingKey(messageRoutingKey);
        message.setData(massageData);
        this.sendToBroker(message);
    }

    public void sendToBroker(Message message) throws IOException {
        String messageData = jsonEncode(message);
        Status status = new Status(channel, configuration, message.getFrom(), message.getMessageId());
        try {
            channel.basicPublish(
                    configuration.getExchangeName(),
                    configuration.getXmlRoutingKey(),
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
        channel.exchangeDeclare(configuration.getExchangeName(), BuiltinExchangeType.TOPIC, true);
        channel.queueDeclare(configuration.getBrokerQueueName(), true, false, false, null);
        channel.queueBind(configuration.getBrokerQueueName(), configuration.getExchangeName(), configuration.getBrokerRoutingKey());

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
        channel.basicConsume(configuration.getBrokerQueueName(), true, consumer);
    }
}
