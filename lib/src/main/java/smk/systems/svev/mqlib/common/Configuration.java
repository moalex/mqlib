package smk.systems.svev.mqlib.common;

import lombok.Getter;

@Getter
public class Configuration {
    private String amqpUri = "amqp://guest:guest@192.168.2.77:5672";
    private String prefix = "moalex";
    private String exchangeName = "ex";
    private String statusWebQueueName = "statusweb-01";
    private String statusWebRoutingKey = "status.web.web-01";
    private String webQueueName = "webxml-01";
    private String webRoutingKey = "lifecycle.web.xml.xml-01";
    private String xmlQueueName = "xmlbroker-01";
    private String xmlRoutingKey = "lifecycle.xml.broker.broker-01";
    private String brokerQueueName = "brokerweb-01";
    private String brokerRoutingKey = "lifecycle.broker.web.web-01";

    public void setPrefix(String prefix) {
        this.prefix = prefix;
    }

    public String getExchangeName() {
        return getPrefix() + "-" + this.exchangeName;
    }

    public String getWebQueueName() {
        return getPrefix() + "-" + this.webQueueName;
    }

    public String getXmlQueueName() {
        return getPrefix() + "-" + this.xmlQueueName;
    }

    public String getBrokerQueueName() {
        return getPrefix() + "-" + this.brokerQueueName;
    }

    public String getStatusWebQueueName() {
        return getPrefix() + "-" + this.statusWebQueueName;
    }

}
