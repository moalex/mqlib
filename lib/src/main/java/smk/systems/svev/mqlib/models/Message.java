package smk.systems.svev.mqlib.models;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.*;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
public class Message {
    private UUID id;
    private ModuleName from;
    private ModuleName to;
    private String body;
    private List<MessageFile> files;

    public Message(){
        this.id = UUID.randomUUID();
    }

    public Message(String moduleName2){
        this.id = UUID.randomUUID();
        this.setFrom(new ModuleName(moduleName2));
    }

    public Message(ModuleName moduleName){
        this.id = UUID.randomUUID();
        this.setFrom(moduleName);
    }



    @SneakyThrows
    public static Message fromString(String input){
        ObjectMapper objectMapper = new ObjectMapper();
//        try {
            Message message = objectMapper.readValue(input, Message.class);
            return message;
/*        } catch (Throwable()){

        }*/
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
