package ru.smk_systems.svev.mqlib.models;

import java.io.IOException;

@FunctionalInterface
public interface MessageReceiverCallback {
    void handle(Long deliveryTag, Message incomingMessage) throws IOException;
}
