package ru.smk_systems.svev.mqlib;

import com.rabbitmq.client.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.concurrent.TimeoutException;
import ru.smk_systems.svev.mqlib.common.Database;
import ru.smk_systems.svev.mqlib.models.ModuleName;
import ru.smk_systems.svev.mqlib.models.StatusReceiverCallback;


public class StatusClient extends Client  {
    private final Database database;

    public StatusClient(String prefix, String url, String databaseUrl) throws IOException, TimeoutException, SQLException {
            super(new ModuleName("status"), prefix, url);
            this.database = new Database(databaseUrl);
            database.createTable();
//            database.cleanTable();
    }

    @Deprecated
    public void receive(StatusReceiverCallback statusReceiverCallback) throws IOException {
        Consumer consumer = clientConsumerFactory.newConsumer(statusReceiverCallback, database);
        channel.basicConsume(conditionFactory.getQueueName(), true, consumer);
    }



    protected void receiveThread(StatusReceiverCallback statusReceiverCallback) throws IOException, InterruptedException {
        Consumer consumer = clientConsumerFactory.newConsumer(statusReceiverCallback, database);

        Thread.sleep(1000);
        channel.basicConsume(conditionFactory.getQueueName(), true, consumer);
    }

    public Thread receiveAndWriteToDbAsync(StatusReceiverCallback statusReceiverCallback) throws InterruptedException {
        this.receiveThread = new Thread(() -> {
            try {
                receiveThread(statusReceiverCallback);
            } catch (IOException | InterruptedException e) {
                throw new RuntimeException(e);
            }
        });
        this.receiveThread.start();
        return this.receiveThread;
    }
}
