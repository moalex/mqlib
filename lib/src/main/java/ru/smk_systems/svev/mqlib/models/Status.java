package ru.smk_systems.svev.mqlib.models;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.AlreadyClosedException;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Envelope;
import lombok.*;

import java.awt.*;
import java.sql.Timestamp;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.Date;
import java.io.IOException;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.Instant;
import java.util.UUID;

import ru.smk_systems.svev.mqlib.StatusClient;
import ru.smk_systems.svev.mqlib.common.Condition;
import ru.smk_systems.svev.mqlib.utils.ColorDump;

import static ru.smk_systems.svev.mqlib.models.constants.Message.*;


@Getter
@Setter
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class Status {
    @JsonIgnore
    private Integer id;
    private UUID messageId;
    private String action = BASE;
    private String moduleName;
    private String moduleNameAuthor;
    private Integer modulePosition;
    private String status;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String statusMessage;
    private Long timestamp = null;
    @JsonIgnore
    private Channel channel;
    @JsonIgnore
    private Condition statusCondition;

    /**
     * Init Status with params
     * @param channel RabbitMQ Channel
     * @param statusCondition Condition for status module,
     *                        conditionFactory.newCondition("status");
     * @param moduleName name of module, where the story takes place
     * @param messageId message id from Message messageId
     * @see ru.smk_systems.svev.mqlib.Client
     */
    public Status(Channel channel, Condition statusCondition, String moduleName, UUID messageId, String messageAction, String moduleNameAuthor) {
        this.channel = channel;
        this.statusCondition = statusCondition;
        this.moduleName = moduleName;
        this.moduleNameAuthor = moduleNameAuthor;
        this.modulePosition = 1;
        this.messageId = messageId;
        this.action = messageAction;
    }

    /**
     * Set status and current timestamp in milliseconds
     * @param status SENDED, RECEIVED or ERROR
     */
    public void setStatus(String status) {
        this.timestamp = Instant.now().toEpochMilli();
        this.status = status.toUpperCase();
    }

    /**
     * Send status message to common Configuration statusWebRoutingKey
     * @throws IOException
     */
    public void send() throws IOException {
        channel.basicPublish(
                statusCondition.getExchangeName(),
                statusCondition.getRouteName(),
                null,
                this.toString().getBytes("UTF-8")
        );
    }

    /**
     *
     * @param input
     * @return new Status object
     */
    @SneakyThrows
    public static Status fromString(String input){
        ObjectMapper objectMapper = new ObjectMapper();
        Status status = objectMapper.readValue(input, Status.class);
        return status;
    }


    /**
     * Status to json String
     * @return json String
     */
    @SneakyThrows
    @Override
    public String toString() {
        ObjectMapper objectMapper = new ObjectMapper();
        String line;
        line = objectMapper.writeValueAsString(this);
        return line;
    }

    private void statisticsDayIncrement(java.sql.Connection connection_, String moduleName_, String status_, Long day_) {
        statisticsDayIncrement(connection_, moduleName_, status_, new java.sql.Date(day_));
    }

    private void statisticsDayIncrement(java.sql.Connection connection_, String moduleName_, String status_, Date day_) {
        statisticsDayIncrement(connection_, moduleName_, status_, new java.sql.Date(day_.getTime()));
    }

    private void statisticsDayIncrement(java.sql.Connection connection_, String moduleName_, String status_, java.sql.Date day_) {
        PreparedStatement preparedStatement;
        try {
            preparedStatement = connection_.prepareStatement(
                    "INSERT INTO mqlib.mqlib_status_statistics (\"date\", \"module_name\",\"status\", \"count\")"
                    + " VALUES (?, ?, ?, 1)"
                    + " ON CONFLICT (\"date\", \"module_name\", \"status\")"
                    + " DO UPDATE SET \"count\" =  mqlib.mqlib_status_statistics.count + 1;"
            );

            preparedStatement.setDate(1,  day_);
            preparedStatement.setString(2, moduleName_);
            preparedStatement.setString(3, status_);
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            ColorDump.println("SQLException: SQLState(" + e.getSQLState() + ") by  statisticsDayIncrement() "+ e.getMessage(), ColorDump.ANSI_YELLOW);
//            throw new RuntimeException(e);
        }
    }

    /**
     * Write status line to Database
     * @param connection PosrgeSQL connection
     */
    public void insertToDB(java.sql.Connection connection, Channel channel_, Envelope envelope) {
        PreparedStatement preparedStatementInsert = null;
        Boolean isError = false;
        try {
            preparedStatementInsert = connection.prepareStatement(
                    "INSERT INTO mqlib.mqlib_status"
                            + "(\"message_id\",\"action\",\"module_name_author\",\"module_name\",\"module_position\",\"status\",\"status_message\",\"timestamp\")"
                            + " VALUES (?, ?, ?, ?, ?, ?, ?, ?)"
            );
            preparedStatementInsert.setObject(1, this.getMessageId());
            preparedStatementInsert.setString(2, this.getAction());
            preparedStatementInsert.setString(3, this.getModuleNameAuthor());
            preparedStatementInsert.setString(4, this.getModuleName());
            preparedStatementInsert.setInt(5, this.getModulePosition());
            preparedStatementInsert.setString(6, this.getStatus());
            preparedStatementInsert.setString(7, this.getStatusMessage());
            preparedStatementInsert.setTimestamp(8, new Timestamp(this.getTimestamp()));
            preparedStatementInsert.executeUpdate();
        } catch (SQLException e) {
            isError = true;
            switch (e.getSQLState()) {
                case "08000":
                case "08001":
                case "08003":
                case "08004":
                case "08006":
                    ColorDump.println("SQLException: SQLState(" + e.getSQLState() + ") by insertToDB() "+ e.getMessage());
                    try {
                        channel_.basicNack(envelope.getDeliveryTag(), false, true);
                        ColorDump.println("NACK: " + this.toString());
                    } catch (IOException ex) {
                        ColorDump.println("ERROR basicNack IOException: " + ex.getMessage());
//                        throw new RuntimeException(ex);
                    }
                    break;

                default:
                    ColorDump.println("SQLException: SQLState(" + e.getSQLState() + ") by insertToDB() "+ e.getMessage());
                    try {
                        channel_.basicReject(envelope.getDeliveryTag(), false);
                        ColorDump.println("REJECT: " + this.toString());
                    } catch (IOException ex) {
                        ColorDump.println("ERROR basicReject IOException: " + ex.getMessage());
//                        throw new RuntimeException(ex);
                    }
                    break;

            }

//            throw new RuntimeException(e);
        }
        if (!isError) {
            try {
                channel_.basicAck(envelope.getDeliveryTag(), false);
            } catch (IOException | AlreadyClosedException e) {
                ColorDump.println("ERROR basicAck IOException: " + e.getMessage());
//                throw new RuntimeException(e);
            }
            switch (this.getStatus()) {
                case "CREATED":
                case "RECEIVED":
                case "SENDED":
                case "ERROR":
                case "WARNING":
                    statisticsDayIncrement(connection, this.getModuleName(), this.getStatus(), this.getTimestamp());
                    break;
            }
        }
    }
}
