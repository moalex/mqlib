package smk.systems.svev.mqlib;

import com.rabbitmq.client.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.concurrent.TimeoutException;
import smk.systems.svev.mqlib.common.Database;
import smk.systems.svev.mqlib.models.ModuleName;
import smk.systems.svev.mqlib.models.MessageReceiverCallback;
import smk.systems.svev.mqlib.models.Status;
import smk.systems.svev.mqlib.models.StatusReceiverCallback;


public class StatusClient extends Client  {
    private Database database;

    public StatusClient(String prefix, String url, String databaseUrl) throws IOException, TimeoutException, SQLException {
            super(new ModuleName("status"), prefix, url);
            this.database = new Database(databaseUrl);
            database.createTable();
//            database.cleanTable();
    }

    public void receive(StatusReceiverCallback statusReceiverCallback) throws IOException {
        Consumer consumer = new DefaultConsumer(channel) {
            @Override
            public void handleDelivery(String consumerTag, Envelope envelope,
                                       AMQP.BasicProperties properties, byte[] body) throws IOException {
                String statusLine = null;
                Status status = null;
                if (body.length > 0) {
                    statusLine = new String(body, StandardCharsets.UTF_8);
                    status = Status.fromString(statusLine);
                    try {
                        status.insertToDB(database.getConnection());
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                }
                statusReceiverCallback.handle(consumerTag, status);
            }
        };
        channel.basicConsume(conditionFactory.getQueueName(), true, consumer);
    }



    protected void receiveThread(StatusReceiverCallback statusReceiverCallback) throws IOException, InterruptedException {
            Consumer consumer = new DefaultConsumer(channel) {
                @Override
                public void handleDelivery(String consumerTag, Envelope envelope,
                                           AMQP.BasicProperties properties, byte[] body) throws IOException {
                    String statusLine = null;
                    Status status = null;
                    if (body.length > 0) {
                        statusLine = new String(body, StandardCharsets.UTF_8);
                        status = Status.fromString(statusLine);
                        try {
                            status.insertToDB(database.getConnection());
                        } catch (SQLException e) {
                            throw new RuntimeException(e);
                        }

                    }
                    statusReceiverCallback.handle(consumerTag, status);
                }
            };
//            while (true) {
                Thread.sleep(1000);
                channel.basicConsume(conditionFactory.getQueueName(), true, consumer);
//            }
    }

    public Thread receiveAndWriteToDbAsync(StatusReceiverCallback statusReceiverCallback) throws InterruptedException {
        this.receiveThread = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    receiveThread(statusReceiverCallback);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        });
        this.receiveThread.start();
        return this.receiveThread;
    }
}
