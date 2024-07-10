package smk.systems.svev.mqlib;

import com.rabbitmq.client.*;
import smk.systems.svev.mqlib.common.Condition;
import smk.systems.svev.mqlib.models.Message;
import smk.systems.svev.mqlib.models.MessageReceiverCallback;
import smk.systems.svev.mqlib.models.Status;
import smk.systems.svev.mqlib.models.ModuleName;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class ConsumerFactory {
    private Channel channel;
    private Condition statusCondition;

    public ConsumerFactory(Channel channel, Condition statusCondition) {
        this.channel = channel;
        this.statusCondition = statusCondition;
    }

    public Consumer newConsumer(String moduleName, MessageReceiverCallback  messageReceiverCallback) {
        Consumer consumer = new DefaultConsumer(channel) {
            @Override
            public void handleDelivery(String consumerTag, Envelope envelope,
                                       AMQP.BasicProperties properties, byte[] body) throws IOException {
                Message message = null;
                if (body.length > 0) {
                    String messageJson = new String(body, StandardCharsets.UTF_8);
                    message = Message.fromString(messageJson);
                    Status status = new Status(channel, statusCondition, moduleName, message.getId(), message.getFrom().getLast());
                    status.setStatus("RECEIVED");
                    status.send();

                    ModuleName toModuleName = message.getTo();

                    toModuleName.shift();

                    message.setTo(toModuleName);
                }
                messageReceiverCallback.handle(consumerTag, message);
            }
        };

        return consumer;
    }
}
