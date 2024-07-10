package smk.systems.svev.test.mqlib;

import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeoutException;

import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;
import java.util.logging.Logger;

import smk.systems.svev.mqlib.ModuleClient;
import smk.systems.svev.mqlib.StatusClient;
import smk.systems.svev.mqlib.models.*;
import smk.systems.svev.mqlib.common.ColorDump;

class ClientTest {
    private Logger logger = Logger.getLogger(ClientTest.class.getName());
    protected void start() throws IOException, TimeoutException, InterruptedException, SQLException {
        StatusClient statusClient = new StatusClient(
            "moalex", "amqp://guest:guest@fisndv.smk-systems.ru:5672",
            "jdbc:postgresql://hp-trofimov-ubuntu.smk-systems.ru:5432/mqsql?user=mqsql&password=mqsql"
        );

        statusClient.receiveAsync((consumerTag, delivery) -> {
            Status statusLine = Status.fromString(new String(delivery.getBody(), "UTF-8"));

            ColorDump.println("statusClient: " + statusLine.toString(), ColorDump.ANSI_YELLOW);
        });


        ModuleClient webClient = new ModuleClient(
                new ModuleName("web"), "moalex",
            "amqp://guest:guest@fisndv.smk-systems.ru:5672"
        );

        webClient.receiveAsync((consumerTag, delivery) -> {
            Message messageWeb = Message.fromString(new String(delivery.getBody(), "UTF-8"));

            System.out.println(webClient.getModuleName() +" <-- " + messageWeb.getFrom().getFirst());
        });

        Message newMessage = new Message(webClient.getModuleName());
        newMessage.setId(UUID.randomUUID());
        newMessage.setTo(new ModuleName(Arrays.asList(
                "xml", "broker", "web"
        )));

        newMessage.setBody("`fileid1` and `fileid2` example body");
        newMessage.setFiles(Arrays.asList(
            new MessageFile("fileid1", "filename1.txt", "text/plain"),

            new MessageFile("fileid2", "filename2.txt", "text/plain",
                                "ftp", "ftp://user:password@localhost",
                                "/upload",
                                "filename2.txt")
        ));

        webClient.sendCustomStatusError(newMessage, "CREATED", "Message with body: " + newMessage.getBody());

        webClient.send(newMessage);
//        webClient.closeConnection();

        ModuleClient xmlClient = new ModuleClient(
                new ModuleName("xml"), "moalex",
                "amqp://guest:guest@fisndv.smk-systems.ru:5672"
        );

        xmlClient.receiveAsync((consumerTag, delivery) -> {
            Message messageXml = Message.fromString(new String(delivery.getBody(), "UTF-8"));

            System.out.println(xmlClient.getModuleName() + " <-- " + messageXml.getFrom().getFirst());
            xmlClient.send(messageXml);
        });



        ModuleClient brokerClient = new ModuleClient(
                new ModuleName("broker"), "moalex",
                "amqp://guest:guest@fisndv.smk-systems.ru:5672"
        );

        brokerClient.receiveAsync((consumerTag, delivery) -> {
            Message messageBroker = Message.fromString(new String(delivery.getBody(), "UTF-8"));
            System.out.println(brokerClient.getModuleName() + " <-- " + messageBroker.getFrom().getFirst() + " createdBy: " + messageBroker.getAuthor());

            List<MessageFile> brokerFiles = messageBroker.getFiles();
            System.out.println("messageFile: " + brokerFiles.get(0).getName());
            System.out.println("messageFile: " + brokerFiles.get(1).getStorageFilename());
            brokerClient.sendCustomStatusError(messageBroker, "BROKER_TEST", "Broker test status message");

            brokerClient.send(messageBroker);
        });


        System.out.println("Thread.sleep(300000)");
        Thread.sleep(300000);
    }
    @Test
    void someLibraryMethodReturnsTrue() throws IOException, InterruptedException, TimeoutException, SQLException {
        start();
        assertTrue(true, "someLibraryMethod should return 'true'");

    }
}
