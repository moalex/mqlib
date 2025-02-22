package ru.smk_systems.svev.mqlib;

import com.rabbitmq.client.*;
import ru.smk_systems.svev.mqlib.common.Condition;
import ru.smk_systems.svev.mqlib.common.Database;
import ru.smk_systems.svev.mqlib.models.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

public class ClientConsumerFactory {
    private Channel channel;
    private Condition statusCondition;

    protected ClientConsumerFactory(Channel channel, Condition statusCondition) {
        this.channel = channel;
        this.statusCondition = statusCondition;
    }

    protected Consumer newConsumer(Client client, MessageReceiverCallback messageReceiverCallback) {
        return newConsumer(client, messageReceiverCallback, false);
    }

    protected Consumer newConsumer(Client client, MessageReceiverCallback messageReceiverCallback, boolean silent) {
        Consumer consumer = new DefaultConsumer(channel) {
            @Override
            public void handleDelivery(String consumerTag, Envelope envelope,
                                       AMQP.BasicProperties properties, byte[] body) throws IOException {
                Message message = null;
                if (body.length > 0) {
                    String messageJson = new String(body, StandardCharsets.UTF_8);
                    message = Message.fromString(messageJson);
                    if ((!silent) && (client.isAutoAck())) {
                        Status status = new Status(channel, statusCondition, client.getModuleName(), message.getId(), message.getAction(),  message.getFrom().getLast());
                        status.setStatus("RECEIVED");
//                        status.setStatusMessage(message.getBody());
                        status.send();
                    }
                    ModuleName toModuleName = message.getTo();

                    toModuleName.shift();

                    message.setTo(toModuleName);
                }
                messageReceiverCallback.handle(envelope.getDeliveryTag(), message);
            }
        };

        return consumer;
    }


    protected Consumer newConsumer(StatusReceiverCallback statusReceiverCallback, Database database) {
        Consumer consumer = new DefaultConsumer(channel) {
            @Override
            public void handleDelivery(String consumerTag, Envelope envelope,
                                       AMQP.BasicProperties properties, byte[] body) throws IOException {
                String statusLine = null;
                Status status = null;
                if (body.length > 0) {
                    statusLine = new String(body, StandardCharsets.UTF_8);
                    status = Status.fromString(statusLine);
                    try {
                        status.insertToDB(database.getConnection());
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }

                }
                statusReceiverCallback.handle(consumerTag, status);
            }
        };

        return consumer;
    }
}
