[mqlib][@]
==========

Library for RabbitMQ Connection

```bash
git clone "ssh://git@git.smk-systems.ru:2224/smk-systems/rosreestr/svev/mqlib.git"
```

Links
=====

### [http://192.168.2.77:15672](http://192.168.2.77:15672/)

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
    implementation 'com.rabbitmq:amqp-client:5.20.0'
    implementation files("mqlib/libs/lib.jar")
}
```


Using
=====

WebClient
---------

### Init Connection

```java
import smk.systems.svev.mqlib.models.WebClient;
import smk.systems.svev.mqlib.Message;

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
    Message message = webClient.jsonDecode(body);
});
```


XmlClient
---------

### Init Connection

```java
import smk.systems.svev.mqlib.models.XmlClient;
import smk.systems.svev.mqlib.Message;

XmlClient xmlClient = new XmlClient("amqp://guest:guest@192.168.2.77:5672", "mqlib-test-prefix");
```


### Receive and send Message

```java
xmlClient.receive((consumerTag, delivery) -> {
    Message message = xmlClient.jsonDecode(new String(delivery.getBody(), "UTF-8"));
    message.setFrom("xml");

    xmlClient.sendToWeb(message);
});
```


[@]: https://git.smk-systems.ru/smk-systems/rosreestr/svev/mqlib
