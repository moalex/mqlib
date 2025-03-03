package ru.smk_systems.svev.mqlib;

import com.rabbitmq.client.*;
import java.io.IOException;
import java.util.concurrent.TimeoutException;
import ru.smk_systems.svev.mqlib.common.Database;
import ru.smk_systems.svev.mqlib.models.ModuleName;
import ru.smk_systems.svev.mqlib.models.StatusReceiverCallback;


public class StatusClient extends Client  {
    private Database database = null;

    public StatusClient(String prefix, String url, String databaseUrl) throws IOException, TimeoutException {
        super(new ModuleName("status"), prefix, url);
        setSilent(true);
        setAutoAck(false);

        this.database = new Database(databaseUrl);
        database.createTable();
//            database.cleanTable();
    }



    protected void receiveThread(StatusReceiverCallback statusReceiverCallback) throws IOException, InterruptedException {
        Consumer consumer = clientConsumerFactory.newConsumer(statusReceiverCallback, database);

        Thread.sleep(1000);
        channel.basicConsume(conditionFactory.getQueueName(), isAutoAck(), consumer);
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
