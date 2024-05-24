package smk.systems.svev.mqlib.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.util.UUID;
import java.util.logging.Logger;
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


    /**
     * All args constructor for demarshalling
     * @param messageId
     * @param clientId
     * @param from
     * @param data
     * @param exchangeName
     * @param routingKey
     * @param viaBroker
     */
    public Message(String messageId, String clientId, String from, String data, String exchangeName, String routingKey, Boolean viaBroker) {
        this.messageId = messageId;
        this.clientId = clientId;
        this.from = from;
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


    /**
     * Set from field of Message and generate message id, and generate messageId
     * Set status and current timestamp
     * @param from web, xml or broker
     */
    public void setFrom(String from){
        if (from.equals("web")) {
            UUID uuid = UUID.randomUUID();
            setMessageId(uuid.toString());
        }
        this.from = from;
    }
}