[mqlib][@]
==========

Library for RabbitMQ Connection

```bash
git clone "ssh://git@git.smk-systems.ru:2224/smk-systems/rosreestr/svev/mqlib.git"
```

Links
=====

### [RabbitMQ Management](http://fisndv.smk-systems.ru:15672/) `guest:guest`

### [ClientTest.java](https://git.smk-systems.ru/smk-systems/rosreestr/svev/mqlib/-/blob/main/lib/src/test/java/smk/systems/svev/mqlib/ClientTest.java)


Build
=====

`mqlib`

```bash
gradle jar
mkdir -p $YOUR_PROJECT/mqlib/libs
cp -f ./libs/build/libs/lib.jar $YOUR_PROJECT/mqlib/libs/
```


`$YOUR_PROJECT/build.gradle`

```groovy
dependencies {
    implementation 'org.postgresql:postgresql:42.7.3' // Only for StatusListener
    implementation 'com.rabbitmq:amqp-client:5.20.0'
    implementation files("mqlib/libs/lib.jar")
}
```


Usage
=====

Connection
----------

__[MessageFile](https://git.smk-systems.ru/smk-systems/rosreestr/svev/mqlib/-/blob/main/lib/src/main/java/smk/systems/svev/mqlib/models/MessageFile.java)__

### WebClient

```java
import smk.systems.svev.mqlib.ModuleClient;
import smk.systems.svev.mqlib.models.ModuleName;
import smk.systems.svev.mqlib.models.Message;
import smk.systems.svev.mqlib.models.MessageFile;

    public static void main(String[] args) throws IOException, InterruptedException {
        ModuleClient webClient = new ModuleClient(
                new ModuleName("web"), "test-prefix-07",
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
    }
```


### StatusListener

[database-clean.sql](https://git.smk-systems.ru/smk-systems/rosreestr/svev/mqlib/-/blob/main/lib/src/main/resources/database-clean.sql)

```java
import smk.systems.svev.mqlib.StatusClient;
import smk.systems.svev.mqlib.models.Status;
import smk.systems.svev.mqlib.common.ColorDump;

    public static void main(String[] args) throws SQLException, IOException, InterruptedException {
        StatusClient statusClient = new StatusClient(
                "test-prefix-07",
                "amqp://guest:guest@fisndv.smk-systems.ru:5672",
                "jdbc:postgresql://hp-trofimov-ubuntu.smk-systems.ru:5432/mqsql?user=mqsql&password=mqsql"
        );

        statusClient.receiveAsync((consumerTag, delivery) -> {
            Status statusLine = Status.fromString(new String(delivery.getBody(), "UTF-8"));

            ColorDump.println("statusClient: " + statusLine.toString(), ColorDump.ANSI_YELLOW);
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
                new ModuleName("xml"), "test-prefix-07",
                "amqp://guest:guest@fisndv.smk-systems.ru:5672"
        );

        xmlClient.receiveAsync((consumerTag, delivery) -> {
            Message messageXml = Message.fromString(new String(delivery.getBody(), "UTF-8"));

            System.out.println(xmlClient.getModuleName() + " <-- " + messageXml.getFrom().getFirst());
            xmlClient.send(messageXml);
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
                new ModuleName("broker"), "test-prefix-07",
                "amqp://guest:guest@fisndv.smk-systems.ru:5672"
        );

        brokerClient.receiveAsync((consumerTag, delivery) -> {
            Message messageBroker = Message.fromString(new String(delivery.getBody(), "UTF-8"));
            System.out.println(brokerClient.getModuleName() + " <-- " + messageBroker.getFrom().getFirst() + " createdBy: " + messageBroker.getFrom().getLast());

            List<MessageFile> brokerFiles = messageBroker.getFiles();
            System.out.println("messageFile: " + brokerFiles.get(0).getName());
            System.out.println("messageFile: " + brokerFiles.get(1).getStorageFilename());
            brokerClient.sendCustomStatusError(messageBroker, "BROKER_TEST", "Broker test status message");

            brokerClient.send(messageBroker);
        });
        
        // brokerClient.closeConnection();
    }
```


[@]: https://git.smk-systems.ru/smk-systems/rosreestr/svev/mqlib
