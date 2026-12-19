package com.gratex.logbook.artemis;

import com.gratex.logbook.jms.JmsSink;
import jakarta.jms.Connection;
import jakarta.jms.JMSException;
import jakarta.jms.QueueConnection;
import jakarta.jms.TopicConnection;

import javax.annotation.Nonnull;

public class DelegatingConnectionFactory extends org.springframework.jms.connection.DelegatingConnectionFactory {
    protected final JmsSink jmsSink;

    public DelegatingConnectionFactory(JmsSink jmsSink) {
        super();
        this.jmsSink = jmsSink;
    }

    @Nonnull
    @Override
    public Connection createConnection() throws JMSException {
        return new DelegatingConnection(super.createConnection(), jmsSink);
    }

    @Nonnull
    @Override
    public Connection createConnection(@Nonnull String username, @Nonnull String password) throws JMSException {
        return new DelegatingConnection(super.createConnection(username, password), jmsSink);
    }

    @Nonnull
    @Override
    public QueueConnection createQueueConnection() throws JMSException {
        return new DelegatingConnection(super.createQueueConnection(), jmsSink);
    }

    @Nonnull
    @Override
    public QueueConnection createQueueConnection(@Nonnull String username, @Nonnull String password) throws JMSException {
        return new DelegatingConnection(super.createQueueConnection(username, password), jmsSink);
    }

    @Nonnull
    @Override
    public TopicConnection createTopicConnection() throws JMSException {
        return new DelegatingConnection(super.createTopicConnection(), jmsSink);
    }

    @Nonnull
    @Override
    public TopicConnection createTopicConnection(@Nonnull String username, @Nonnull String password) throws JMSException {
        return new DelegatingConnection(super.createTopicConnection(username, password), jmsSink);
    }
}
