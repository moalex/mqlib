package ru.smk_systems.svev.mqlib.models;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.*;
import java.util.List;
import java.util.UUID;
import static ru.smk_systems.svev.mqlib.models.constants.Message.*;

/**
 * @see Message
 * @see ru.smk_systems.svev.mqlib.Client#send(Message)
 */
@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class Message {
    private UUID id;
    private ModuleName from;
    private ModuleName to;
    private String action = BASE;
    private String body;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private List<MessageFile> files;
    /**
     * Create message with new id
     */
    protected Message(){
        this.id = UUID.randomUUID();
    }

    /**
     * Create message with String moduleName new id
     * @param moduleName
     */
    public Message(String moduleName){
        this.id = UUID.randomUUID();
        this.setFrom(new ModuleName(moduleName));
    }

    /**
     * Create message with moduleName new id. Get first, if Module name better one
     * @param moduleName
     * @see ModuleName
     */
    public Message(ModuleName moduleName){
        this.id = UUID.randomUUID();
        this.setFrom(new ModuleName(moduleName.getFirst()));
    }

    /** Module name where construct Message
     * @return module name
     * @see Message#getFrom()
     * @see ModuleName#getLast()
     */
    public String getAuthor(){
        return getFrom().getLast();
    }


    /**
     * Message from json string
     * @param input json string
     * @return
     * @see Message
     */
    @SneakyThrows
    public static Message fromString(String input){
        ObjectMapper objectMapper = new ObjectMapper();
//        try {
            Message message = objectMapper.readValue(input, Message.class);
            return message;
/*        } catch (Throwable()){

        }*/
    }

    /**
     * @param files
     * @see MessageFile
     */
    public void setFiles(List<MessageFile> files){
        this.files = files;
    }

    /**
     * Serialize to json
     * @return
     */
    @SneakyThrows
    @Override
    public String toString() {
        ObjectMapper objectMapper = new ObjectMapper();
        String line;
        line = objectMapper.writeValueAsString(this);
        return line;
    }
}
