package ru.smk_systems.svev.mqlib.common;
import lombok.*;

@Getter
@Setter
public class ConditionFactory {
    static final private String exchangeNamePattern = "mqlib-exchange-%s";
    static final private String routeNamePattern = "route-to.%s.%s-01";
    static final private String queueNamePattern = "mqlib-queue-%s-%s-01";
    private String moduleName;
    private String prefix;
    private String exchangeName;
    private String routeName;
    private String queueName;
    private Condition condition;


    public ConditionFactory(String moduleName, String prefix) {
        this.prefix = prefix;
        this.moduleName = moduleName;
        this.exchangeName = String.format(exchangeNamePattern, prefix);
        this.routeName = String.format(routeNamePattern, moduleName, moduleName);
        this.queueName = String.format(queueNamePattern, prefix, moduleName);
        this.condition = newCondition();
    }

    /**
     * Build new Condition, only for constuctor
     * @return
     */
    private Condition newCondition() {
        return new Condition(
                this.moduleName,
                this.exchangeName,
                this.routeName,
                this.queueName,
                this.prefix
        );
    }

    /**
     * Build new Condition by new moduleName, without constructor
     * @param moduleName
     * @return
     */
    public static Condition newCondition(String moduleName, String newPrefix) {
        ConditionFactory tempFactory = new ConditionFactory(moduleName, newPrefix);
        return tempFactory.newCondition();
    }
    public Condition newCondition(String moduleName) {
        ConditionFactory tempFactory = new ConditionFactory(moduleName, this.prefix);
        return tempFactory.newCondition();
    }
}

