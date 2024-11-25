package ru.smk_systems.svev.mqlib.common;

import com.rabbitmq.client.BuiltinExchangeType;
import com.rabbitmq.client.Channel;
import lombok.Getter;
import com.rabbitmq.client.AMQP.Queue;
import com.rabbitmq.client.AMQP.Exchange;
import ru.smk_systems.svev.mqlib.models.ModuleName;

import java.io.IOException;

@Getter
public class Condition {
    private final String moduleName;
    private final String exchangeName;
    private final String routeName;
    private final String queueName;
    private final String prefix;
    private Queue.BindOk queueBindOk;
    private Queue.DeclareOk queueDeclareOk;
    private Exchange.DeclareOk exchangeDeclareOk;

    public Condition(String moduleName, String exchangeName, String routeName, String queueName, String prefix) {
        this.moduleName = moduleName;
        this.exchangeName = exchangeName;
        this.routeName = routeName;
        this.queueName = queueName;
        this.prefix = prefix;
    }

    public void declare(Channel channel) throws IOException {
        this.exchangeDeclareOk = declareExchange(channel, this);
        this.queueDeclareOk = declareQueue(channel, this);
        this.queueBindOk = declareBindRoute(channel, this);
    }

    public static Exchange.DeclareOk declareExchange(Channel channel, Condition condition) throws IOException {
        return channel.exchangeDeclare(condition.getExchangeName(), BuiltinExchangeType.TOPIC, true);
    }

    public static Queue.DeclareOk declareQueue(Channel channel, Condition condition) throws IOException {
        return channel.queueDeclare(condition.getQueueName(), true, false, false, null);
    }

    public static Queue.BindOk declareBindRoute(Channel channel, Condition condition) throws IOException {
        return channel.queueBind(condition.getQueueName(), condition.getExchangeName(), condition.getRouteName());
    }

    /**
     * Declare and bind
     * @param channel
     * @param moduleName
     * @param prefix
     * @throws IOException
     * @code Condition.declare(
                webClient.getChannel(),
                new ModuleName(Arrays.asList( "xml", "broker", "web" )),
                "test07"
             );
     */
    public static void declare(Channel channel, ModuleName moduleName, String prefix) throws IOException {
        Exchange.DeclareOk exchangeOk = declareExchange(channel, ConditionFactory.newCondition(moduleName.getFirst(), prefix));
        Condition entryCondition;

        for (String name : moduleName.get().stream().toList()) {
            entryCondition = ConditionFactory.newCondition(name, prefix);

            Queue.DeclareOk queueOk = declareQueue(channel, entryCondition);
            Queue.BindOk bindOk = declareBindRoute(channel, entryCondition);
        }
    }
}
