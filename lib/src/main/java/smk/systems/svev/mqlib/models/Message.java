package smk.systems.svev.mqlib.models;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.*;
import java.util.UUID;

@Getter
@Setter
public class Message {
    @JsonIgnore
    private Long id;
    private UUID messageId;
    private String userId;
    private String createdBy;
    private String from;
    private String to;
    private String body;
    private SmevRequest smevRequest;
//    @JsonIgnore
    private byte[] data;

    public Message(){
        this.messageId = UUID.randomUUID();
    }

    public Message(UUID messageId){
        this.messageId = messageId;
    }

    public Message(UUID messageId, String userId, String body) {
        this.messageId = messageId;
        this.userId = userId;
        this.body = body;
    }

    public Message(String userId, String body) {
        this.messageId = UUID.randomUUID();
        this.userId = userId;
        this.body = body;
    }

    @SneakyThrows
    public static Message fromString(String input){
        ObjectMapper objectMapper = new ObjectMapper();
        Message message = objectMapper.readValue(input, Message.class);
        return message;
    }

    @SneakyThrows
    @Override
    public String toString() {
        ObjectMapper objectMapper = new ObjectMapper();
        String line;
        line = objectMapper.writeValueAsString(this);
        return line;
    }
}
