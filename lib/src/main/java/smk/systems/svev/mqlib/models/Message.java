package smk.systems.svev.mqlib.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.rabbitmq.client.Channel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Objects;
import java.util.UUID;
import java.util.logging.Logger;
import java.io.Serializable;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Message {
    @JsonIgnore
    private Logger logger = Logger.getLogger(Message.class.getSimpleName());
    private String messageId;
    private String clientId;
    private String from;
    private String data;
    private String exchangeName;
    private String routingKey;
    private Object viaBroker = false;
    @JsonIgnore
    private byte[] zip;

    public Message(String messageId, String clientId, String from, String data, String exchangeName, String routingKey, Boolean viaBroker) {
        this.messageId = messageId;
        this.clientId = clientId;
        this.from = from;
//        setFrom(from);
        this.data = data;
        this.exchangeName = exchangeName;
        this.routingKey = routingKey;
        this.viaBroker = viaBroker;
    }


/*    public Message(String clientId, String from, String data) {
        this.clientId = clientId;
        this.from = from;
        this.data = data;
        this.zip = null;
    }*/

//    public Message(Channel channel) {
//        setRabbitChannel(channel);
//    }

//    @Override


    public void setFrom(String from){
        if (from.equals("web")) {
            UUID uuid = UUID.randomUUID();
            setMessageId(uuid.toString());
        }
        this.from = from;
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
}