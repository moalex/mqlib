package smk.systems.svev.mqlib;
import com.rabbitmq.client.BuiltinExchangeType;
import com.rabbitmq.client.Channel;
import smk.systems.svev.mqlib.config.Configuration;
import smk.systems.svev.mqlib.config.Connection;
import smk.systems.svev.mqlib.models.Message;

import java.io.IOException;
import java.util.concurrent.TimeoutException;
import java.util.logging.Logger;

public class WebClient {
    private Logger logger = Logger.getLogger(WebClient.class.getName());
    private Channel channel = null;
    private Configuration configuration = null;

    WebClient() throws IOException, TimeoutException {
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

        logger.info("webRoutingKey: " + configuration.getWebRoutingKey());
        logger.info("webQueueName: " + configuration.getWebQueueName());
        channel.queueDeclare(configuration.getWebQueueName(), true, false, false, null);

        logger.info("brokerRoutingKey: " + configuration.getBrokerRoutingKey());
        logger.info("brokerQueueName: " + configuration.getBrokerQueueName());
        channel.queueDeclare(configuration.getBrokerQueueName(), true, false, false, null);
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
        channel.basicPublish(
                configuration.getExchangeName(),
                configuration.getWebRoutingKey(),
                null,
                message.toStringJson().getBytes("UTF-8")
        );
    }
}
