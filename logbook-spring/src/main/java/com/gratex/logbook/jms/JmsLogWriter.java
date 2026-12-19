package com.gratex.logbook.jms;

public interface JmsLogWriter {
    default boolean isActive() {
        return true;
    }

    void write(String message) throws Exception;
}
