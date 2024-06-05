package smk.systems.svev.mqlib.common;

import com.rabbitmq.client.BuiltinExchangeType;
import com.rabbitmq.client.Channel;
import lombok.Getter;
import com.rabbitmq.client.AMQP.Queue;
import com.rabbitmq.client.AMQP.Exchange;
import java.io.IOException;

@Getter
public class Condition {
    private final String moduleName;
    private final String exchangeName;
    private final String routeName;
    private final String queueName;
    private Queue.BindOk queueBindOk;
    private Queue.DeclareOk queueDeclareOk;
    private Exchange.DeclareOk exchangeDeclareOk;
    public Condition(String moduleName, String exchangeName, String routeName, String queueName) {
        this.moduleName = moduleName;
        this.exchangeName = exchangeName;
        this.routeName = routeName;
        this.queueName = queueName;
    }

    public void declareAndBind(Channel channel) throws IOException {
        this.exchangeDeclareOk = channel.exchangeDeclare(exchangeName, BuiltinExchangeType.TOPIC, true);
        this.queueDeclareOk = channel.queueDeclare(queueName, true, false, false, null);
        this.queueBindOk = channel.queueBind(queueName, exchangeName, routeName);
    }
}
