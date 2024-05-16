package smk.systems.svev.mqlib.models;

import com.rabbitmq.client.Channel;

import java.util.UUID;
import java.util.logging.Logger;
import java.io.Serializable;


public class Message implements Serializable {

    private String messageId;
    private String clientId;
    private String from;
    private String data;
    private Channel rabbitChannel;
    private String exchangeName = null;

    private String queueName = null;

    private String routingKey = null;

    Logger logger = Logger.getLogger(Message.class.getSimpleName());
    private byte[] zip;


    public Message(String clientId, String from, String data) {
        this.clientId = clientId;
        this.from = from;
        this.data = data;
        this.zip = null;
    }

    public Message(Channel channel) {
        setRabbitChannel(channel);
    }

    public Message() {
    }

    public String getMessageId() {
        return this.messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public void setExchangeName(String name) {
        exchangeName = name;
    }

    public void setRabbitChannel(Channel channel) {
        rabbitChannel = channel;
    }

    public void setRoutingKey(String key) {
        routingKey = key;
    }

    @Override
    public String toString() {
        return "{" +
                "messageId ='" + getMessageId() + '\'' +
                "clientId ='" + clientId + '\'' +
                ", from ='" + from + '\'' +
                ", data =" + data +
                ", zip =" + zip +
                '}';
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public void setFrom(String from){
        if (from.equals("web")) {
            UUID uuid = UUID.randomUUID();
            setMessageId(uuid.toString());
        }
        this.from = from;
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }

    public void setQueueName(String name){
        exchangeName = null;
        routingKey = null;
        queueName = name;
    }

/*    public void send() {
        if (exchangeName != null) {
//            logger.info("Emit to exchange " + exchangeName + " with route " + routingKey);
//            logger.info(this.toString());
            rabbitTemplate.convertAndSend(exchangeName, routingKey, this);
        } else if (queueName != null) {
//            logger.info("Emit to queue " + queueName);
//            logger.info(this.toString());
            rabbitTemplate.convertAndSend(queueName, this);
        }
    }*/

    public byte[] getZip() {
        return zip;
    }

    public void setZip(byte[] zip) {
        this.zip = zip;
    }
}