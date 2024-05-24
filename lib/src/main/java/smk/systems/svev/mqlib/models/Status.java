package smk.systems.svev.mqlib.models;
import com.rabbitmq.client.Channel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.io.IOException;
import java.io.StringReader;
import java.time.Instant;
import lombok.Setter;
import smk.systems.svev.mqlib.common.Configuration;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Status {
    private Integer id;
    private String messageId;
    private String from;
    private String route;
    private String userId;
    private String status;
    private String statusMessage;
    private Integer timestamp = null;
    private Channel channel;
    private Configuration configuration;

    /**
     * Init Status with params
     * @param channel RabbitMQ Channel
     * @param configuration common Configuration
     * @param from flild form Message from
     * @param messageId message id from Message messageId
     */
    public Status(Channel channel, Configuration configuration, String from, String messageId) {
        this.channel = channel;
        this.configuration = configuration;
        this.from = from;
        this.messageId = messageId;
    }

    /**
     * Set status and current timestamp
     * @param status SENDED, RECEIVED or ERROR
     */
    public void setStatus(String status) {
        this.timestamp = Math.toIntExact(Instant.now().getEpochSecond());
        this.status = status;
    }

    /**
     * Set message for ERROR status
     * @param statusMessage e.message
     */
    public void setStatusMessage(String statusMessage){
        this.setStatusMessage(statusMessage);
    }

    /**
     * Send status message to common Configuration statusWebRoutingKey
     * @throws IOException
     */
    public void send() throws IOException {
        channel.basicPublish(
                configuration.getExchangeName(),
                configuration.getStatusWebRoutingKey(),
                null,
                this.toString().getBytes("UTF-8")
        );
    }


    public static String toStringGetHeaderLine(){
        String line = "messageId;from;route;userId;status;statusMessage;timestamp";
        return line;
    }
    /**
     * Status object as csv line
     * @return
     */
    @Override
    public String toString() {
        String line = messageId + ";" + from + ";" + route + ";" + userId + ";" + status + ";\"" + statusMessage +"\";" + String.valueOf(timestamp);
        return line;
    }
}
