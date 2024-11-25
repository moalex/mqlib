package ru.smk_systems.svev.mqlib.models;

import java.io.IOException;

@FunctionalInterface
public interface MessageReceiverCallback {
    void handle(String consumerTag, Message incomingMessage) throws IOException;
}
