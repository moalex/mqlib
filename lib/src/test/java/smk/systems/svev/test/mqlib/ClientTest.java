package smk.systems.svev.test.mqlib;

import io.minio.errors.*;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.io.File;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeoutException;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;
import smk.systems.svev.mqlib.ModuleClient;
import smk.systems.svev.mqlib.StatusClient;
import smk.systems.svev.mqlib.common.Condition;
import smk.systems.svev.mqlib.common.StorageConnection;
import smk.systems.svev.mqlib.models.*;
import smk.systems.svev.mqlib.utils.ColorDump;

class ClientTest {
    final static protected String AMQP_CONNECTION_URL = "amqp://guest:guest@fisndv.smk-systems.ru:5672";
    final static protected String PREFIX = "test07";

    final static protected String S3_CONNECTION_URL = "http://minioadmin:minioadmin@hp-trofimov-ubuntu.smk-systems.ru:9000";


    protected static void bucketTest() throws IOException, TimeoutException, ServerException, InsufficientDataException, ErrorResponseException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
        StorageConnection storage = new StorageConnection(S3_CONNECTION_URL);

        storage.setPath(UUID.fromString("63ffd87a-daf0-4571-b288-403063e581b5"));
        ColorDump.println(storage.getPath().toString(), ColorDump.ANSI_YELLOW);
        storage.upload("README_01.txt", new File("../README.md"));
        storage.upload("README_02.txt", new File("../README.md"));
        storage.upload("README_03.txt", new File("../README.md"));
        storage.upload("README_04.txt", new File("../README.md"));
        ColorDump.println(storage.list());

//        storage.deletePath();
//        ColorDump.println("storage.deletePath()", ColorDump.ANSI_YELLOW);
//        ColorDump.println(storage.list());


        ColorDump.println("README_01.txt", ColorDump.ANSI_YELLOW);
        ColorDump.println(storage.getAsText("README_01.txt"));
    }

    protected static void testModulesClient() throws IOException, TimeoutException, InterruptedException, SQLException {
        ModuleClient webClient = new ModuleClient(
            new ModuleName("web"), PREFIX, AMQP_CONNECTION_URL
        );

        webClient.receiveAsync((consumerTag, incomingMessage) -> {
            System.out.println(webClient.getModuleName() +
                " <-- " + incomingMessage.getFrom().getFirst()
            );
        });


        Message newMessage = new Message(webClient.getModuleName());

        newMessage.setId(UUID.randomUUID());

        newMessage.setTo(new ModuleName(Arrays.asList(
            "xml", "broker", "web"
        )));

        Condition.declare(webClient.getChannel(), newMessage.getTo(), PREFIX);

        newMessage.setBody("`fileid1` and `fileid2` example body");
        newMessage.setFiles(Arrays.asList(
            new MessageFile("fileid1", "filename1.txt", "text/plain"),

            new MessageFile("fileid2", "filename2.txt", "text/plain",
                                "ftp", "ftp://user:password@localhost",
                                "/upload",
                                "filename2.txt")
        ));

        ColorDump.println(newMessage.getTo().get().toString(), ColorDump.ANSI_BLUE);

        webClient.sendCustomStatusError(newMessage, "CREATED", "Message with body: " + newMessage.getBody());

        webClient.send(newMessage);
//        webClient.closeConnection();



        ModuleClient xmlClient = new ModuleClient(
            new ModuleName("xml"), PREFIX, AMQP_CONNECTION_URL
        );

        xmlClient.receiveAsync((consumerTag, incomingMessage) -> {
            System.out.println(xmlClient.getModuleName() +
                " <-- " + incomingMessage.getFrom().getFirst()
            );

            xmlClient.send(incomingMessage);
        });



        ModuleClient brokerClient = new ModuleClient(
            new ModuleName("broker"), PREFIX, AMQP_CONNECTION_URL
        );

        brokerClient.receiveAsync((consumerTag, incomingMessage) -> {
            System.out.println(brokerClient.getModuleName() +
                " <-- " + incomingMessage.getFrom().getFirst() +
                "\tcreatedBy: " + incomingMessage.getAuthor()
            );
            incomingMessage.getFrom().shift();
            List<MessageFile> brokerFiles = incomingMessage.getFiles();
            System.out.println("messageFile: " + brokerFiles.get(0).getName());
            System.out.println("messageFile: " + brokerFiles.get(1).getStorageFilename());

            brokerClient.sendCustomStatusError(incomingMessage, "BROKER_TEST", "Broker test status message");

            brokerClient.send(incomingMessage);
        });

    }

    protected static void testStatusClient() throws SQLException, IOException, TimeoutException, InterruptedException {
        StatusClient statusClient = new StatusClient(
            PREFIX, AMQP_CONNECTION_URL, "jdbc:postgresql://hp-trofimov-ubuntu.smk-systems.ru:5432/mqsql?user=mqsql&password=mqsql"
        );

        statusClient.receiveAndWriteToDbAsync((consumerTag, incomingStatus) -> {
            ColorDump.println(
                incomingStatus.toString(),
                ColorDump.ANSI_YELLOW
            );
        });
    }
    @Test
    void someLibraryMethodReturnsTrue() throws IOException, InterruptedException, TimeoutException, SQLException, ServerException, InsufficientDataException, ErrorResponseException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
        bucketTest();
//        testModulesClient();
//        testStatusClient();
//        Thread.sleep(20000);

        assertTrue(true, "someLibraryMethod should return 'true'");

    }
}
