package com.gratex.logbook.jms;

import lombok.AllArgsConstructor;
import org.zalando.fauxpas.ThrowingConsumer;

import java.util.Collection;

@AllArgsConstructor
public class CompositeSink implements JmsSink {

    private final Collection<JmsSink> sinks;

    @Override
    public boolean isActive() {
        return sinks.stream().anyMatch(JmsSink::isActive);
    }

    @Override
    public void write(JmsMessage message) throws Exception {
        each(sink -> sink.write(message));
    }

    private void each(final ThrowingConsumer<JmsSink, Exception> consumer) {
        sinks.stream().filter(JmsSink::isActive).forEach(consumer);
    }
}
