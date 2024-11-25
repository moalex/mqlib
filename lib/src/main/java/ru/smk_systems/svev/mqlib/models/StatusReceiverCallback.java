package ru.smk_systems.svev.mqlib.models;
import java.io.IOException;

@FunctionalInterface
public interface StatusReceiverCallback {
    public void handle(String consumerTag, Status incomingStatus) throws IOException;
}
