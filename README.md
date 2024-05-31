[mqlib][@]
==========

Library for RabbitMQ Connection

```bash
git clone "ssh://git@git.smk-systems.ru:2224/smk-systems/rosreestr/svev/mqlib.git"
```

Links
=====

### [README-FULLTEST.md](https://git.smk-systems.ru/smk-systems/rosreestr/svev/mqlib/-/blob/main/README-FULLTEST.md)


### [ClientTest.java](https://git.smk-systems.ru/smk-systems/rosreestr/svev/mqlib/-/blob/main/lib/src/test/java/smk/systems/svev/mqlib/ClientTest.java)


### [RabbitMQ Management](http://192.168.2.77:15672/)

`guest:guest`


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
        message.setClientId("user1");
        message.setData("message1");
        
        webClient.sendToBroker(message);

        
        Thread webThread = webClient.receiveAsync((consumerTag, delivery) -> {
            Message messageWeb = webClient.jsonDecode(new String(delivery.getBody(), "UTF-8"));

            System.out.println("web from: " + messageWeb.getFrom());
        });
    }
```


### StatusListener

```java
import smk.systems.svev.mqlib.StatusListener;
import smk.systems.svev.mqlib.models.Status;

    public static void main(String[] args) throws SQLException, IOException, InterruptedException {
        StatusListener statusListener = new StatusListener(
                "amqp://guest:guest@192.168.2.77:5672", "max",
                "jdbc:postgresql://localhost:5432/mqsql?user=mqsql&password=mqsql"
        );
    
        
        Thread statusThread = statusListener.receiveAsync((consumerTag, delivery) -> {
            String statusLine = new String(delivery.getBody(), "UTF-8");

            System.out.println("statusListener: " + statusLine);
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
        
        
        Thread brokerThread = brokerClient.receiveAsync((consumerTag, delivery) -> {
            Message messageBroker = brokerClient.jsonDecode(new String(delivery.getBody(), "UTF-8"));

            System.out.println("broker from: " + messageBroker.getFrom());
            brokerClient.sendToWeb(messageBroker);
        });
    }
```



[@]: https://git.smk-systems.ru/smk-systems/rosreestr/svev/mqlib
