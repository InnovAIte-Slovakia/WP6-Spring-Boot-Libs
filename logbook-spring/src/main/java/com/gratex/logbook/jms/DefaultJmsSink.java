package com.gratex.logbook.jms;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public class DefaultJmsSink implements JmsSink {

    private final JmsLogFormatter formatter;
    private final JmsLogWriter writer;

    @Override
    public boolean isActive() {
        return writer.isActive();
    }

    @Override
    public void write(JmsMessage message) throws Exception {
        writer.write(formatter.format(message));
    }
}
