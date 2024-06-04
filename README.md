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

### [README-FULLTEST.md](https://git.smk-systems.ru/smk-systems/rosreestr/svev/mqlib/-/blob/main/README-FULLTEST.md)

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
import smk.systems.svev.mqlib.WebClient;
import smk.systems.svev.mqlib.models.Message;

    public static void main(String[] args) throws IOException, InterruptedException {
        WebClient webClient = new WebClient("amqp://guest:guest@192.168.2.77:5672", "max");

        
        Message message = new Message();
        message.setUserId("user1");
        message.setBody("message1");
        webClient.sendToBroker(message);

        
        webClient.receiveAsync((consumerTag, delivery) -> {
            Message messageWeb = Message.fromString(new String(delivery.getBody(), "UTF-8"));

            System.out.println("web from: " + messageWeb.getFrom());
//            System.out.println("messageWeb: " + messageWeb.toString());
        });
    }
```


### StatusListener

```java
import smk.systems.svev.mqlib.StatusListener;
import smk.systems.svev.mqlib.models.Status;

    public static void main(String[] args) throws SQLException, IOException, InterruptedException {
        StatusListener statusListener = new StatusListener(
                "amqp://guest:guest@192.168.2.77:5672", "moalex",
                "jdbc:postgresql://192.168.2.164:5432/mqsql?user=mqsql&password=mqsql"
        );

        statusListener.receiveAsync((consumerTag, delivery) -> {
            Status statusLine = Status.fromString(new String(delivery.getBody(), "UTF-8"));

            System.out.println("statusListener: " + statusLine.toString());
        });
    }
```

* * *


### BrokerClient

```java
import smk.systems.svev.mqlib.BrokerClient;
import smk.systems.svev.mqlib.models.Message;

    public static void main(String[] args) throws IOException, InterruptedException {
        BrokerClient brokerClient = new BrokerClient("amqp://guest:guest@192.168.2.77:5672", "max");

        brokerClient.receiveAsync((consumerTag, delivery) -> {
            Message messageBroker = Message.fromString(new String(delivery.getBody(), "UTF-8"));

            System.out.println("broker from: " + messageBroker.getFrom());
//            System.out.println("messageBroker: " + messageBroker.toString());
            brokerClient.sendToWeb(messageBroker);
        });
    }
```



[@]: https://git.smk-systems.ru/smk-systems/rosreestr/svev/mqlib
