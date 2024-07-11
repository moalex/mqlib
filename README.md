mqlib
=====

Library for RabbitMQ Connection

Links
=====

### [RabbitMQ Management](http://fisndv.smk-systems.ru:15672/)

### [mqlib-storage](https://git.smk-systems.ru/smk-systems/rosreestr/svev/mqlib-storage)

MinIO realisation with S3 object storage service


Build
=====

```bash
gradle jar
mkdir -p "$YOUR_PROJECT/mqlib/libs"; cp -f "./libs/build/libs/lib.jar" "$YOUR_PROJECT/mqlib/libs/"
```


Usage
=====

### build.gradle

```groovy
dependencies {
    implementation 'org.postgresql:postgresql:42.7.3' // Only for StatusListener
    implementation 'com.rabbitmq:amqp-client:5.20.0'
    implementation files("mqlib/libs/lib.jar")
}
```


Client Examples
---------------

### Batch Declaring

Declare queues, exchange and bind routing keys

```java
import smk.systems.svev.mqlib.models.ModuleName;
import smk.systems.svev.mqlib.common.Condition;

    public static void main(String[] args) throws IOException, InterruptedException {
        Condition.declare(
                webClient.getChannel(),
                new ModuleName(Arrays.asList( "xml", "broker", "web" )),
                "test07"
        );
    }
```

* * *

### WebClient

```java
import smk.systems.svev.mqlib.ModuleClient;
import smk.systems.svev.mqlib.models.ModuleName;
import smk.systems.svev.mqlib.models.Message;
import smk.systems.svev.mqlib.models.MessageFile;

    public static void main(String[] args) throws IOException, InterruptedException {
        ModuleClient webClient = new ModuleClient(
            new ModuleName("web"), "test07",
            "amqp://guest:guest@fisndv.smk-systems.ru:5672"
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
    }
```


### StatusListener

[database-clean.sql](https://git.smk-systems.ru/smk-systems/rosreestr/svev/mqlib/-/blob/main/lib/src/main/resources/database-clean.sql)

```java
import smk.systems.svev.mqlib.StatusClient;
import smk.systems.svev.mqlib.models.Status;
import smk.systems.svev.mqlib.utils.ColorDump;

    public static void main(String[] args) throws SQLException, IOException, InterruptedException {
        StatusClient statusClient = new StatusClient(
                "test07",
                "amqp://guest:guest@fisndv.smk-systems.ru:5672",
                "jdbc:postgresql://hp-trofimov-ubuntu.smk-systems.ru:5432/mqsql?user=mqsql&password=mqsql"
        );

        statusClient.receiveAndWriteToDbAsync((consumerTag, incomingStatus) -> {
            ColorDump.println(
                incomingStatus.toString(),
                ColorDump.ANSI_YELLOW
            );
        });
    }
```

* * *


### XmlClient

```java
import smk.systems.svev.mqlib.ModuleClient;
import smk.systems.svev.mqlib.models.ModuleName;
import smk.systems.svev.mqlib.models.Message;

    public static void main(String[] args) throws IOException, InterruptedException {
        ModuleClient xmlClient = new ModuleClient(
            new ModuleName("xml"), "test07",
            "amqp://guest:guest@fisndv.smk-systems.ru:5672"
        );
        

        xmlClient.receiveAsync((consumerTag, incomingMessage) -> {
            System.out.println(xmlClient.getModuleName() +
                " <-- " + incomingMessage.getFrom().getFirst()
            );

            xmlClient.send(incomingMessage);
        });
    }
```

* * *

### BrokerClient

```java
import smk.systems.svev.mqlib.ModuleClient;
import smk.systems.svev.mqlib.models.ModuleName;
import smk.systems.svev.mqlib.models.Message;
import smk.systems.svev.mqlib.models.MessageFile;

    public static void main(String[] args) throws IOException, InterruptedException {
        ModuleClient brokerClient = new ModuleClient(
            new ModuleName("broker"), "test07",
            "amqp://guest:guest@fisndv.smk-systems.ru:5672"
        );

        brokerClient.receiveAsync((consumerTag, incomingMessage) -> {
            System.out.println(brokerClient.getModuleName() +
                " <-- " + incomingMessage.getFrom().getFirst() +
                "\tcreatedBy: " + incomingMessage.getAuthor()
            );

            List<MessageFile> brokerFiles = incomingMessage.getFiles();
            System.out.println("messageFile: " + brokerFiles.get(0).getName());
            System.out.println("messageFile: " + brokerFiles.get(1).getStorageFilename());

            brokerClient.sendCustomStatusError(incomingMessage, "BROKER_TEST", "Broker test status message");

            brokerClient.send(incomingMessage);
        });
        
        // brokerClient.closeConnection();
    }
```
