[mqlib][@]
==========

Library for RabbitMQ Connection

```bash
git clone "ssh://git@git.smk-systems.ru:2224/smk-systems/rosreestr/svev/mqlib.git"
```


WebClient
---------

### Init Connection

```java
import smk.systems.svev.mqlib.models.WebClient;
import smk.systems.svev.mqlib.models.Message;

WebClient webClient = new WebClient("amqp://guest:guest@192.168.2.77:5672", "mqlib-test-prefix");
```

### Send Message

```java
webClient.send("user1", "message1");
```


### Receive Message

```java
webClient.receive((consumerTag, delivery) -> {
    String body = new String(delivery.getBody(), "UTF-8");
    Message receiveMessage = webClient.jsonDecode(body);
});
```


XmlClient
---------

### Init Connection

```java
import smk.systems.svev.mqlib.models.XmlClient;
import smk.systems.svev.mqlib.models.Message;

XmlClient xmlClient = new XmlClient("amqp://guest:guest@192.168.2.77:5672", "mqlib-test-prefix");
```


### Receive and send Message

```java
xmlClient.receive((consumerTag, delivery) -> {
    Message receiveMessage = xmlClient.jsonDecode(new String(delivery.getBody(), "UTF-8"));
    receiveMessage.setFrom("xml");

    xmlClient.sendToWeb(receiveMessage);
});
```


[@]: https://git.smk-systems.ru/smk-systems/rosreestr/svev/mqlib