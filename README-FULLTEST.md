[mqlib][@]
==========

Full Test
---------

```bash
gradle jar
````

```groovy
dependencies {
    implementation 'org.postgresql:postgresql:42.7.3' // Only for StatusListener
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
                "amqp://guest:guest@192.168.2.77:5672", "max",
                "jdbc:postgresql://192.168.2.164:5432/mqsql?user=mqsql&password=mqsql"
        );


        Thread statusThread = statusListener.receiveAsync((consumerTag, delivery) -> {
            String statusLine = new String(delivery.getBody(), "UTF-8");

            System.out.println("statusListener: " + statusLine);
        });

        BrokerClient brokerClient = new BrokerClient("amqp://guest:guest@192.168.2.77:5672", "max");


        Thread brokerThread = brokerClient.receiveAsync((consumerTag, delivery) -> {
            Message messageBroker = brokerClient.jsonDecode(new String(delivery.getBody(), "UTF-8"));

            System.out.println("broker from: " + messageBroker.getFrom());
            brokerClient.sendToWeb(messageBroker);
        });


        WebClient webClient = new WebClient("amqp://guest:guest@192.168.2.77:5672", "max");

        Message message = new Message();
        message.setUserId("user1");
        message.setData("message1");

        webClient.sendToBroker(message);


        Thread webThread = webClient.receiveAsync((consumerTag, delivery) -> {
            Message messageWeb = webClient.jsonDecode(new String(delivery.getBody(), "UTF-8"));

            System.out.println("web from: " + messageWeb.getFrom());
        });
        
        
        return ResponseEntity.ok(result);
    }

```

[@]: https://git.smk-systems.ru/smk-systems/rosreestr/svev/mqlib
