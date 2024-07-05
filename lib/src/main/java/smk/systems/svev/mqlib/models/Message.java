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
    private ModuleName from;
    private ModuleName to;
    private String body;
    private SmevRequest smevRequest;
//    @JsonIgnore
    private byte[] data;

    public Message(){
        this.messageId = UUID.randomUUID();
    }

    public Message(String moduleName){
        this.messageId = UUID.randomUUID();
        this.setFrom(new ModuleName(moduleName));
    }

    public Message(ModuleName moduleName){
        this.messageId = UUID.randomUUID();
        this.setFrom(moduleName);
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
