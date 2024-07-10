package smk.systems.svev.mqlib;

import com.rabbitmq.client.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.concurrent.TimeoutException;
import smk.systems.svev.mqlib.common.Database;
import smk.systems.svev.mqlib.models.ModuleName;
import smk.systems.svev.mqlib.models.Status;


public class StatusClient extends Client  {
    private Database database;

    public StatusClient(String prefix, String url, String databaseUrl) throws IOException, TimeoutException, SQLException {
            super(new ModuleName("status"), prefix, url);
            this.database = new Database(databaseUrl);
            database.createTable();
//            database.cleanTable();
    }

    @Override
    public void receive(DeliverCallback deliverCallback) throws IOException {
        Consumer consumer = new DefaultConsumer(channel) {
            @Override
            public void handleDelivery(String consumerTag, Envelope envelope,
                                       AMQP.BasicProperties properties, byte[] body) throws IOException {
                if (body.length > 0) {
                    String statusLine = new String(body, StandardCharsets.UTF_8);
                    Status status = Status.fromString(statusLine);
                    try {
                        status.insertToDB(database.getConnection());
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                }
                deliverCallback.handle(consumerTag, new Delivery(envelope, properties, body));
            }
        };
        channel.basicConsume(conditionFactory.getQueueName(), true, consumer);
    }


    @Override
    protected void receiveThread(DeliverCallback deliverCallback) throws IOException, InterruptedException {
            Consumer consumer = new DefaultConsumer(channel) {
                @Override
                public void handleDelivery(String consumerTag, Envelope envelope,
                                           AMQP.BasicProperties properties, byte[] body) throws IOException {
                    if (body.length > 0) {
                        String statusLine = new String(body, StandardCharsets.UTF_8);
                        Status status = Status.fromString(statusLine);
                        try {
                            status.insertToDB(database.getConnection());
                        } catch (SQLException e) {
                            throw new RuntimeException(e);
                        }

                    }
                    deliverCallback.handle(consumerTag, new Delivery(envelope, properties, body));
                }
            };
//            while (true) {
                Thread.sleep(1000);
                channel.basicConsume(conditionFactory.getQueueName(), true, consumer);
//            }
    }
}
