package ru.smk_systems.svev.test.mqlib;


import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.io.IOException;
import ru.smk_systems.svev.mqlib.ModuleClient;
import ru.smk_systems.svev.mqlib.common.Condition;
import ru.smk_systems.svev.mqlib.models.*;
import ru.smk_systems.svev.mqlib.utils.ColorDump;
import lombok.SneakyThrows;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.utility.DockerImageName;

@Disabled
public class ClientContainerTest {
    final protected String AMQP_CONNECTION_URL;
    final protected String PREFIX = "testxml";
    final protected ModuleClient testClient;

    final protected ModuleClient xmlClient;
    private static final String IMAGE = "rabbitmq:management";
    private final RabbitMQContainer container;

    private final UUID MESSAGE_ID_NEW;
    private UUID xmlMID;
    private UUID testMID;



//    @SneakyThrows
    public ClientContainerTest() {
        this.container = new RabbitMQContainer(
            DockerImageName.parse(IMAGE).asCompatibleSubstituteFor("rabbitmq")
        );
        container.start();
        /*container.execInContainer(
            "rabbitmqadmin"
        );*/
        AMQP_CONNECTION_URL  = "amqp://"
                + container.getAdminUsername()+ ":" + container.getAdminPassword()
                + "@" + container.getHost() + ":" + container.getAmqpPort();

        try {
            this.testClient = new ModuleClient(
                new ModuleName("test"), PREFIX, AMQP_CONNECTION_URL
            );

            this.xmlClient = new ModuleClient(
                new ModuleName("xml"), PREFIX, AMQP_CONNECTION_URL
            );

            Condition.declare(
                    testClient.getChannel(),
                    new ModuleName(Arrays.asList( "xml", "status" )),
                    PREFIX
            );
            ColorDump.println(PREFIX);
        } catch (IOException | TimeoutException e) {
            throw new RuntimeException(e);
        }
        this.MESSAGE_ID_NEW = UUID.randomUUID();
    }

    @Test
    protected void testModulesClient() throws IOException, TimeoutException, InterruptedException {
        testClient.receiveAsync((consumerTag, incomingMessage) -> {
            testMID = incomingMessage.getId();
            Assertions.assertEquals(incomingMessage.getId(), MESSAGE_ID_NEW);
        });


        Message newMessage = new Message(testClient.getModuleName());

        newMessage.setId(MESSAGE_ID_NEW);

        newMessage.setTo(new ModuleName(Arrays.asList(
            "xml", "test"
        )));

        Condition.declare(testClient.getChannel(), newMessage.getTo(), PREFIX);

        newMessage.setBody("message body");
        ColorDump.println(newMessage.getTo().get().toString(), ColorDump.ANSI_BLUE);
        testClient.send(newMessage);
//        webClient.closeConnection();




        xmlClient.setPrefetchCount(0);

        xmlClient.receiveAsync((consumerTag, incomingMessage) -> {
            this.xmlMID = incomingMessage.getId();
            xmlClient.send(incomingMessage);
        });


        checkMessages();
    }

    protected void checkMessages() {
        try {
            TimeUnit.SECONDS.sleep(2);
            Assertions.assertEquals(MESSAGE_ID_NEW, xmlMID);
            Assertions.assertEquals(MESSAGE_ID_NEW, testMID);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

}