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
import smk.systems.svev.mqlib.ModuleClient;
import smk.systems.svev.mqlib.StatusClient;
import smk.systems.svev.mqlib.models.Message;
import smk.systems.svev.mqlib.models.Status;


    @PostMapping(value = "/test")
    public ResponseEntity<String> xmlCreate(@RequestBody String input) throws IOException, SQLException, TimeoutException, InterruptedException {
        String result = "";

        StatusClient statusClient = new StatusClient(
            "fulltest", "amqp://guest:guest@fisndv.smk-systems.ru:5672",
            "jdbc:postgresql://192.168.2.239:5432/mqsql?user=mqsql&password=mqsql"
        );

        statusClient.receiveAsync((consumerTag, delivery) -> {
            Status statusLine = Status.fromString(new String(delivery.getBody(), "UTF-8"));

            System.out.println("statusClient: " + statusLine.toString());
        });


        ModuleClient brokerClient = new ModuleClient(
                "broker", "fulltest",
                "amqp://guest:guest@fisndv.smk-systems.ru:5672"
        );

        brokerClient.receiveAsync((consumerTag, delivery) -> {
            Message messageBroker = Message.fromString(new String(delivery.getBody(), "UTF-8"));
            System.out.println("broker from: " + messageBroker.getFrom());
//            System.out.println("messageBroker: " + messageBroker.toString());

            messageBroker.setTo("web");
            brokerClient.send(messageBroker);
        });


        ModuleClient webClient = new ModuleClient(
            "web", "fulltest",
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


        System.out.println("Thread.sleep(300000)");
        Thread.sleep(300000);
        
        return ResponseEntity.ok(result);
    }
```

[@]: https://git.smk-systems.ru/smk-systems/rosreestr/svev/mqlib
