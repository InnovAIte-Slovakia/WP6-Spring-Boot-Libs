package com.mongodb.event;

public interface CommandListener {

    void commandStarted(CommandStartedEvent event);
    void commandSucceeded(CommandSucceededEvent event);
    void commandFailed(CommandFailedEvent event);
}
