package com.gratex.logbook.jms;

public interface JmsSink {
    default boolean isActive() {
        return true;
    }

    void write(JmsMessage message) throws Exception;

}
