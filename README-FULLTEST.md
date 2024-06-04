[mqlib][@]
==========

Full Test
---------

```bash
gradle jar
````

```groovy
dependencies {
    implementation 'org.postgresql:postgresql:42.7.3'
    implementation 'com.rabbitmq:amqp-client:5.20.0'
    implementation files("mqlib/libs/lib.jar")
}
```

```java
import smk.systems.svev.mqlib.BrokerClient;
import smk.systems.svev.mqlib.WebClient;
import smk.systems.svev.mqlib.StatusListener;
import smk.systems.svev.mqlib.models.Message;



    @PostMapping(value = "/test")
    public ResponseEntity<String> xmlCreate(@RequestBody String input) throws IOException, SQLException, TimeoutException, InterruptedException {
        String result = "";

        StatusListener statusListener = new StatusListener(
                "amqp://guest:guest@192.168.2.77:5672", "moalex",
                "jdbc:postgresql://192.168.2.164:5432/mqsql?user=mqsql&password=mqsql"
        );

        statusListener.receiveAsync((consumerTag, delivery) -> {
            Status statusLine = Status.fromString(new String(delivery.getBody(), "UTF-8"));

            System.out.println("statusListener: " + statusLine.toString());
        });


        WebClient webClient = new WebClient("amqp://guest:guest@192.168.2.77:5672", "fulltest");

        Message message = new Message();
        message.setUserId("user1");
        message.setBody("message1");
        webClient.sendToBroker(message);

        webClient.receiveAsync((consumerTag, delivery) -> {
            Message messageWeb = Message.fromString(new String(delivery.getBody(), "UTF-8"));

            System.out.println("web from: " + messageWeb.getFrom());
//            System.out.println("messageWeb: " + messageWeb.toString());
        });



        BrokerClient brokerClient = new BrokerClient("amqp://guest:guest@192.168.2.77:5672", "fulltest");

        brokerClient.receiveAsync((consumerTag, delivery) -> {
            Message messageBroker = Message.fromString(new String(delivery.getBody(), "UTF-8"));

            System.out.println("broker from: " + messageBroker.getFrom());
//            System.out.println("messageBroker: " + messageBroker.toString());
            brokerClient.sendToWeb(messageBroker);
        });



        System.out.println("Thread.sleep(300000)");
        Thread.sleep(300000);
        
        return ResponseEntity.ok(result);
    }

```

[@]: https://git.smk-systems.ru/smk-systems/rosreestr/svev/mqlib
