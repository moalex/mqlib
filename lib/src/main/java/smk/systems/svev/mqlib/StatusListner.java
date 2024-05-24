package smk.systems.svev.mqlib;

import com.rabbitmq.client.*;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.concurrent.TimeoutException;
import smk.systems.svev.mqlib.models.Status;

public class StatusListner extends Client {
    public StatusListner() throws IOException, TimeoutException {
        super();
    }

    public StatusListner(String url_, String prefix_) throws IOException, TimeoutException {
        super(url_, prefix_);
    }

    public StatusListner(String url_) throws IOException, TimeoutException {
        super(url_);
    }


    @Override
    public void declare() throws IOException {
        channel.exchangeDeclare(configuration.getExchangeName(), BuiltinExchangeType.TOPIC, true);
        channel.queueDeclare(configuration.getStatusWebQueueName(), true, false, false, null);
        channel.queueBind(configuration.getStatusWebQueueName(), configuration.getExchangeName(), configuration.getStatusWebRoutingKey());
    }

    public void receive(DeliverCallback deliverCallback) throws IOException {
        Consumer consumer = new DefaultConsumer(channel) {
            @Override
            public void handleDelivery(String consumerTag, Envelope envelope,
                                       AMQP.BasicProperties properties, byte[] body) throws IOException {
//                String data = new String(body, "UTF-8");
                if (body.length > 0) {
                    String statusLine = new String(body, "UTF-8");
                    String statusLogFileName = "mqlib-status.csv";
                    File file = new File(statusLogFileName);
                    if (!file.exists())
                        writeToCSV(statusLogFileName, Status.toStringGetHeaderLine());

                    writeToCSV(statusLogFileName, statusLine);
                }
                deliverCallback.handle(consumerTag, new Delivery(envelope, properties, body));
//                System.out.println(" [x] Received '" + envelope.getRoutingKey() + "':'" + message + "'");
            }
        };
        channel.basicConsume(configuration.getStatusWebQueueName(), true, consumer);
    }
}
