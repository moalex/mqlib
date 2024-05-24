package smk.systems.svev.mqlib;

import com.fasterxml.jackson.databind.JsonNode;
import com.rabbitmq.client.*;

import java.io.FileOutputStream;
import java.io.UnsupportedEncodingException;
import java.util.*;
import java.util.logging.Logger;
import java.io.IOException;
import java.util.concurrent.TimeoutException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import smk.systems.svev.mqlib.common.Configuration;
import smk.systems.svev.mqlib.common.Connection;
import smk.systems.svev.mqlib.models.Message;

public class Client {
    protected Logger logger = Logger.getLogger(Client.class.getName());
    protected ObjectMapper objectMapper;
    protected Channel channel = null;
    protected Configuration configuration = null;

    protected Client() throws IOException, TimeoutException {
        objectMapper = new ObjectMapper();
        this.configuration = new Configuration();
        this.connect();
        this.declare();
    }

    protected Client(String url_) throws IOException, TimeoutException {
        objectMapper = new ObjectMapper();
        this.configuration = new Configuration();
        this.connect(url_);
        this.declare();
    }

    protected Client(String url_, String prefix_) throws IOException, TimeoutException {
        objectMapper = new ObjectMapper();
        this.configuration = new Configuration();
        this.configuration.setPrefix(prefix_);
        this.connect(url_);
        this.declare();
    }
    protected void connect() throws IOException, TimeoutException {
        this.connect(configuration.getAmqpUri());
    }

    protected void connect(String url_) throws IOException, TimeoutException {
        smk.systems.svev.mqlib.common.Connection rabbitConnection = new Connection();
        this.channel = rabbitConnection.connect(url_);
    }

    protected void declare() throws IOException {
//        logger.info("exchangeName: " + configuration.getExchangeName());
//        channel.exchangeDeclare(configuration.getExchangeName(), BuiltinExchangeType.TOPIC, true);

    }

    public String jsonEncode(Message message) throws RuntimeException, JsonProcessingException {

        if (message.getViaBroker().equals(true))
            message.setViaBroker("true");
        else
            message.setViaBroker("false");

        return objectMapper.writeValueAsString(message);
    }

    public void writeToCSV(String fileName, String statusLine) throws IOException {
            FileOutputStream writeUser = new FileOutputStream(fileName, true);
            logger.info("statusLine: " + statusLine);
            writeUser.write(statusLine.getBytes());
            writeUser.write("\n".getBytes());
            writeUser.close();
    }


    public Message jsonDecode(String input) throws JsonProcessingException, UnsupportedEncodingException {
        logger.info("jsonDecode: " + input);
                ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(input);
        Iterator<Map.Entry<String, JsonNode>> fields = root.fields();

        Map<String, Object> receiveMap = new HashMap<>();

        while(fields.hasNext()) {
            Map.Entry<String, JsonNode> field = fields.next();
            String   fieldName  = field.getKey();
            String fieldValue = field.getValue().asText();
            receiveMap.put(fieldName, fieldValue);
//                    System.out.println(fieldName + " = " + fieldValue);
        }
        Boolean viaBroker = false;

        if (receiveMap.get("viaBroker").equals("true"))
            viaBroker = true;

        Message receiveMessage = new Message(
                (String) receiveMap.get("messageId"),
                (String) receiveMap.get("clientId"),
                (String) receiveMap.get("from"),
                (String) receiveMap.get("data"),
                (String) receiveMap.get("exchangeName"),
                (String) receiveMap.get("routingKey"),
                viaBroker
        );
        return receiveMessage;
    }
}
