package smk.systems.svev.mqlib;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.*;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.util.concurrent.TimeoutException;
import smk.systems.svev.mqlib.common.Database;
import smk.systems.svev.mqlib.models.Status;

import javax.sql.DataSource;

public class StatusListener extends Client {
    private Database database;

    /**
     * Deflare exchange, queuies, bind routes for RabbitMQ connection
     * and connect to database
     * @param url_ Url for RabbitMQ connection
     *             Example "amqp://guest:guest@192.168.2.77:5672"
     * @param prefix_ Prefix for queues and exchange
     * @param databaseUrl_ Url for RabbitMQ connection
     *                     Example "jdbc:postgresql://localhost:5432/mqsqldb?user=mqsqluser&password=password"
     * @throws IOException
     * @throws TimeoutException
     */
    public StatusListener(String url_, String prefix_, String databaseUrl_) throws IOException, TimeoutException, SQLException {
            super(url_, prefix_);
            this.database = new Database(databaseUrl_);
            database.createTable();
//            database.cleanTable();
    }

    @Override
    protected void declare() throws IOException {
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


    protected void receiveWhile() throws IOException, InterruptedException {
        DeliverCallback deliverCallback = this.deliverCallbackForSubscribe;
            Consumer consumer = new DefaultConsumer(channel) {
                @Override
                public void handleDelivery(String consumerTag, Envelope envelope,
                                           AMQP.BasicProperties properties, byte[] body) throws IOException {
    //                String data = new String(body, "UTF-8");
                    if (body.length > 0) {
                        String statusLine = new String(body, "UTF-8");
                        ObjectMapper objectMapper = new ObjectMapper();
                        Status status = objectMapper.readValue(statusLine, Status.class);
                        try {
                            database.pushLine(status);
                        } catch (SQLException e) {
                            throw new RuntimeException(e);
                        }

                    }
                    deliverCallback.handle(consumerTag, new Delivery(envelope, properties, body));
                }
            };
            while (true) {
                Thread.sleep(1000);
                channel.basicConsume(configuration.getStatusWebQueueName(), true, consumer);
            }
    }

    public Thread receiveAsync(DeliverCallback deliverCallback) throws InterruptedException {
        this.deliverCallbackForSubscribe = deliverCallback;
        this.receiveThread = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    receiveWhile();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        });
//        this.receiveThread.setDaemon(true);
        this.receiveThread.start();
        return this.receiveThread;
    }
}
