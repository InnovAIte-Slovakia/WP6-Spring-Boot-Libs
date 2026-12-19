package com.gratex.logbook.artemis;

import com.gratex.logbook.jms.JmsSink;
import jakarta.jms.*;

public class DelegatingXAConnectionFactory extends DelegatingConnectionFactory implements XATopicConnectionFactory, XAQueueConnectionFactory {

    public DelegatingXAConnectionFactory(JmsSink jmsSink) {
        super(jmsSink);
    }

    @Override
    public XAQueueConnection createXAQueueConnection() throws JMSException {
        ConnectionFactory target = getTargetConnectionFactory();
        if (target instanceof XAQueueConnectionFactory connectionFactory) {
            return new DelegatingXAConnection(connectionFactory.createQueueConnection(), jmsSink);
        } else {
            throw new jakarta.jms.IllegalStateException("'targetConnectionFactory' is not a XAQueueConnectionFactory");
        }
    }

    @Override
    public XAQueueConnection createXAQueueConnection(String userName, String password) throws JMSException {
        ConnectionFactory target = getTargetConnectionFactory();
        if (target instanceof XAQueueConnectionFactory connectionFactory) {
            return new DelegatingXAConnection(connectionFactory.createQueueConnection(userName, password), jmsSink);
        } else {
            throw new jakarta.jms.IllegalStateException("'targetConnectionFactory' is not a XAQueueConnectionFactory");
        }
    }

    @Override
    public XATopicConnection createXATopicConnection() throws JMSException {
        ConnectionFactory target = getTargetConnectionFactory();
        if (target instanceof XATopicConnectionFactory connectionFactory) {
            return new DelegatingXAConnection(connectionFactory.createXATopicConnection(), jmsSink);
        } else {
            throw new jakarta.jms.IllegalStateException("'targetConnectionFactory' is not a XATopicConnectionFactory");
        }
    }

    @Override
    public XATopicConnection createXATopicConnection(String userName, String password) throws JMSException {
        ConnectionFactory target = getTargetConnectionFactory();
        if (target instanceof XATopicConnectionFactory connectionFactory) {
            return new DelegatingXAConnection(connectionFactory.createXATopicConnection(userName, password), jmsSink);
        } else {
            throw new jakarta.jms.IllegalStateException("'targetConnectionFactory' is not a XATopicConnectionFactory");
        }
    }

    @Override
    public XAConnection createXAConnection() throws JMSException {
        ConnectionFactory target = getTargetConnectionFactory();
        if (target instanceof XAConnectionFactory connectionFactory) {
            return new DelegatingXAConnection(connectionFactory.createXAConnection(), jmsSink);
        } else {
            throw new jakarta.jms.IllegalStateException("'targetConnectionFactory' is not a XAConnectionFactory");
        }
    }

    @Override
    public XAConnection createXAConnection(String userName, String password) throws JMSException {
        ConnectionFactory target = getTargetConnectionFactory();
        if (target instanceof XAConnectionFactory connectionFactory) {
            return new DelegatingXAConnection(connectionFactory.createXAConnection(userName, password), jmsSink);
        } else {
            throw new jakarta.jms.IllegalStateException("'targetConnectionFactory' is not a XAConnectionFactory");
        }
    }

    @Override
    public XAJMSContext createXAContext() {
        ConnectionFactory target = getTargetConnectionFactory();
        if (target instanceof XAConnectionFactory connectionFactory) {
            return connectionFactory.createXAContext();
        } else {
            throw new RuntimeException("'targetConnectionFactory' is not a XAConnectionFactory");
        }
    }

    @Override
    public XAJMSContext createXAContext(String userName, String password) {
        ConnectionFactory target = getTargetConnectionFactory();
        if (target instanceof XAConnectionFactory connectionFactory) {
            return connectionFactory.createXAContext(userName, password);
        } else {
            throw new RuntimeException("'targetConnectionFactory' is not a XAConnectionFactory");
        }
    }
}
