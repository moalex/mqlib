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


## [Usage](./-/blob/main/lib/src/test/java/smk/systems/svev/mqlib/_WebClientTest.java)


[@]: https://git.smk-systems.ru/smk-systems/rosreestr/svev/mqlib
