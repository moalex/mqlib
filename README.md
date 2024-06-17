[mqlib][@]
==========

Library for RabbitMQ Connection

```bash
git clone "ssh://git@git.smk-systems.ru:2224/smk-systems/rosreestr/svev/mqlib.git"
```

Links
=====

### [RabbitMQ Management](http://192.168.2.77:15672/)

`guest:guest`

### [database-clean.sql](https://git.smk-systems.ru/smk-systems/rosreestr/svev/mqlib/-/blob/main/lib/src/main/resources/database-clean.sql)

### [fulltest.md](https://git.smk-systems.ru/smk-systems/rosreestr/svev/mqlib/-/blob/main/fulltest.md)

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

### WebClient

```java
import smk.systems.svev.mqlib.ModuleClient;
import smk.systems.svev.mqlib.models.Message;

    public static void main(String[] args) throws IOException, InterruptedException {
        ModuleClient webClient = new ModuleClient(
            "web", "max",
            "amqp://guest:guest@fisndv.smk-systems.ru:5672"
        );

        Message message = new Message();
        message.setUserId("user1");
        message.setBody("message1");
        message.setTo("broker");

        webClient.send(message);

        webClient.receiveAsync((consumerTag, delivery) -> {
            Message messageWeb = Message.fromString(new String(delivery.getBody(), "UTF-8"));

            System.out.println("web from: " + messageWeb.getFrom());
//            System.out.println("messageWeb: " + messageWeb.toString());
        });
    }
```


### StatusListener

```java
import smk.systems.svev.mqlib.StatusClient;
import smk.systems.svev.mqlib.models.Status;

    public static void main(String[] args) throws SQLException, IOException, InterruptedException {
        StatusClient statusClient = new StatusClient(
            "max", "amqp://guest:guest@fisndv.smk-systems.ru:5672",
            "jdbc:postgresql://192.168.2.239:5432/mqsql?user=mqsql&password=mqsql"
        );

        statusClient.receiveAsync((consumerTag, delivery) -> {
            Status statusLine = Status.fromString(new String(delivery.getBody(), "UTF-8"));

            System.out.println("statusClient: " + statusLine.toString());
        });
    }
```

* * *


### BrokerClient

```java
import smk.systems.svev.mqlib.ModuleClient;
import smk.systems.svev.mqlib.models.Message;

    public static void main(String[] args) throws IOException, InterruptedException {
        ModuleClient brokerClient = new ModuleClient(
                "broker", "max",
                "amqp://guest:guest@fisndv.smk-systems.ru:5672"
        );

        brokerClient.receiveAsync((consumerTag, delivery) -> {
            Message messageBroker = Message.fromString(new String(delivery.getBody(), "UTF-8"));
            System.out.println("broker from: " + messageBroker.getFrom());
//            System.out.println("messageBroker: " + messageBroker.toString());

            messageBroker.setTo("web");
            brokerClient.send(messageBroker);
        });
    }
```


### XmlClient

```java
import smk.systems.svev.mqlib.ModuleClient;
import smk.systems.svev.mqlib.models.Message;

    public static void main(String[] args) throws IOException, InterruptedException {
        ModuleClient xmlClient = new ModuleClient(
                "xml", "max",
                "amqp://guest:guest@fisndv.smk-systems.ru:5672"
        );

        xmlClient.receiveAsync((consumerTag, delivery) -> {
            Message messageXml = Message.fromString(new String(delivery.getBody(), "UTF-8"));
            System.out.println("xml from: " + messageXml.getFrom());
//            System.out.println("messageXml: " + messageXml.toString());

            messageXml.setTo("broker");
            xmlClient.send(messageXml);
        });
    }
```



[@]: https://git.smk-systems.ru/smk-systems/rosreestr/svev/mqlib
