mqlib
=====

Library for RabbitMQ Connection

Links
=====

### [RabbitMQ Management](http://fisndv.smk-systems.ru:15672/)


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
    implementation 'com.rabbitmq:amqp-client:5.20.0'
    implementation 'org.postgresql:postgresql:42.7.3' // Only for StatusListener
    implementation 'io.minio:minio:8.5.11'        // Storage client
    implementation 'io.minio:minio-admin:8.5.11'  // Storage client
    implementation 'io.minio:minio:8.5.11'
    implementation 'io.minio:minio-admin:8.5.11'
    implementation 'io.micrometer:micrometer-core:1.13.0'
    implementation 'com.fasterxml.jackson.core:jackson-databind:2.17.1'
    
    implementation files("mqlib/libs/lib.jar")
}
```


Client Examples
---------------

### Storage

#### Links

-   [MinIO WebUI](http://hp-trofimov-ubuntu.smk-systems.ru:34607) `minioadmin:minioadmin`


#### build.gradle

```groovy
dependencies {
    implementation 'io.minio:minio:8.5.11'
    implementation 'io.minio:minio-admin:8.5.11'
}
```


```java
import smk.systems.svev.mqlib.common.StorageConnection;

    public static void main(String[] args) {
        StorageConnection storage = new StorageConnection("http://minioadmin:minioadmin@hp-trofimov-ubuntu.smk-systems.ru:9000");
    
        // Set current path
        storage.setPath(message.getId());
        //   or
        storage.setPath(UUID.fromString("63ffd87a-daf0-4571-b288-403063e581b5"));
    
        // Upload
        storage.upload("README_01.txt", new File("../README.md"));
        storage.upload("README_02.txt", new InputStream());
        storage.upload("README_03.txt", new Byte[]{});
        
        // Download
        List<String> filenames = storage.list();
        
        for(String name : filenames) {
            URL link = storage.getLink(name); // like that http://hp-trofimov-ubuntu.smk-systems.ru:9000/mqlib/63ffd...
            InputStream stream = storage.get(name);
            String content = storage.getAsText(name, Charsets.UTF_8.name());
        }
        
        // Delete
        storage.delete("README_03.txt");
        storage.deletePath();
        
        // For advanced usage
        MinioClient minioClient = storage.getClient();
    }
```

* * *

### Batch Declaring

Declare queues, exchange and bind routing keys

```java
import smk.systems.svev.mqlib.models.ModuleName;
import smk.systems.svev.mqlib.common.Condition;

    public static void main(String[] args) {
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

    public static void main(String[] args) {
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

#### build.gradle

```groovy
dependencies {
    implementation 'org.postgresql:postgresql:42.7.3'
}
```

#### Reset table

[database-clean.sql](https://git.smk-systems.ru/smk-systems/rosreestr/svev/mqlib/-/blob/main/lib/src/main/resources/database-clean.sql)


```java
import smk.systems.svev.mqlib.StatusClient;
import smk.systems.svev.mqlib.models.Status;
import smk.systems.svev.mqlib.utils.ColorDump;

    public static void main(String[] args) {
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

    public static void main(String[] args) {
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

    public static void main(String[] args) {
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
