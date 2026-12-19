package com.gratex.logbook.jms;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.zalando.logbook.Logbook;

public class DefaultJmsLogWriter implements JmsLogWriter {
    private final Logger log = LoggerFactory.getLogger(Logbook.class);

    @Override
    public boolean isActive() {
        return log.isTraceEnabled();
    }

    @Override
    public void write(String message) throws Exception {
        log.trace(message);
    }
}
