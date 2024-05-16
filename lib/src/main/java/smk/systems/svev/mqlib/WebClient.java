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
    Logger logger = Logger.getLogger(WebClient.class.getName());
    public void send(String clientId, String massageData) throws IOException, TimeoutException {
        Configuration configuration = new Configuration();
        Connection rabbitConnection = new Connection();

        Channel channel = rabbitConnection.connect(configuration.getAmqpUri());
        logger.info("configuration.getExchangeName(): " + configuration.getExchangeName());
        logger.info("configuration.getLifecycleWebRoutingKey(): " + configuration.getLifecycleWebRoutingKey());
//        channel.exchangeDeclarePassive(configuration.getExchangeName());
        channel.exchangeDeclare(configuration.getExchangeName(), BuiltinExchangeType.TOPIC, true);
        channel.queueDeclare(configuration.getLifecycleWebQueueName(), true, false, false, null);
        Message message = new Message();
        message.setFrom("web");
        message.setClientId(clientId);
        message.setData(massageData);
        channel.basicPublish(
                configuration.getExchangeName(),
                configuration.getLifecycleWebRoutingKey(),
                null,
                message.toString().getBytes("UTF-8")
        );
    }
}
