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
    implementation 'org.postgresql:postgresql:42.7.3'
    implementation 'com.rabbitmq:amqp-client:5.20.0'
    implementation files("mqlib/libs/lib.jar")
}
```


Using
=====

### [_WebClientTest.java](https://git.smk-systems.ru/smk-systems/rosreestr/svev/mqlib/-/blob/main/lib/src/test/java/smk/systems/svev/mqlib/_WebClientTest.java)


Init Connection
---------------

### BrokerClient

```java
import smk.systems.svev.mqlib.BrokerClient;
import smk.systems.svev.mqlib.models.Message;

WebClient webClient = new WebClient("amqp://guest:guest@192.168.2.77:5672", "max");
```


### WebClient

```java
import smk.systems.svev.mqlib.WebClient;
import smk.systems.svev.mqlib.models.Message;

WebClient webClient = new WebClient("amqp://guest:guest@192.168.2.77:5672", "max");
```


### StatusListner

```java
import smk.systems.svev.mqlib.StatusListner;
import smk.systems.svev.mqlib.models.Status;

StatusListner statusListner = new StatusListner(
        "amqp://guest:guest@192.168.2.77:5672", "max",
        "jdbc:postgresql://localhost:5432/mqsql?user=mqsql&password=mqsql");

statusListner.receiveSubscribe((consumerTag, delivery) -> {
    String statusLine = new String(delivery.getBody(), "UTF-8");

    logger.info("statusListner: " + statusLine);
});
```


### XmlClient

```java
import smk.systems.svev.mqlib.XmlClient;
import smk.systems.svev.mqlib.models.Message;

XmlClient xmlClient = new XmlClient("amqp://guest:guest@192.168.2.77:5672", "max");
```


[@]: https://git.smk-systems.ru/smk-systems/rosreestr/svev/mqlib
