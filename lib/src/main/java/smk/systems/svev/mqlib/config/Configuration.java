package smk.systems.svev.mqlib.config;

import lombok.Getter;

@Getter
public class Configuration {
    private String amqpUri = "amqp://guest:guest@192.168.2.77:5672";
    private String prefix = "moalex";
    private String exchangeName = "ex";
    private String statusWebQueueName = "statusweb-01";
    private String statusWebRoutingKey = "status.web.web-01";
    private String lifecycleWebQueueName = "webxml-01";
    private String lifecycleWebRoutingKey = "lifecycle.web.xml.xml-01";
    private String lifecycleXmlQueueName = "xmlbroker-01";
    private String lifecycleXmlRoutingKey = "lifecycle.xml.broker.broker-01";
    private String lifecycleBrokerQueueName = "brokerweb-01";
    private String lifecycleBrokerRoutingKey = "lifecycle.broker.web.web-01";

    public String getExchangeName() {
        return getPrefix() + "-" + this.exchangeName;
    }

    public String getLifecycleWebQueueName() {
        return getPrefix() + "-" + this.lifecycleWebQueueName;
    }

    public String getLifecycleWebRoutingKey() {
        return this.lifecycleWebRoutingKey;
    }
}
