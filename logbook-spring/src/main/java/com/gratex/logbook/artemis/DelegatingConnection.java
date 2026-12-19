package com.gratex.logbook.artemis;

import com.gratex.logbook.jms.JmsSink;
import jakarta.annotation.Nonnull;
import jakarta.jms.*;

public class DelegatingConnection implements Connection, TopicConnection, QueueConnection {

    protected final Connection targetConnection;
    protected final JmsSink jmsSink;

    public DelegatingConnection(@Nonnull Connection targetConnection, JmsSink jmsSink) {
        this.targetConnection = targetConnection;
        this.jmsSink = jmsSink;
    }

    @Override
    public Session createSession(boolean transacted, int acknowledgeMode) throws JMSException {
        return new DelegatingSession(targetConnection.createSession(transacted, acknowledgeMode), jmsSink);
    }

    @Override
    public Session createSession(int sessionMode) throws JMSException {
        return new DelegatingSession(targetConnection.createSession(sessionMode), jmsSink);
    }

    @Override
    public Session createSession() throws JMSException {
        return new DelegatingSession(targetConnection.createSession(), jmsSink);
    }

    @Override
    public String getClientID() throws JMSException {
        return targetConnection.getClientID();
    }

    @Override
    public void setClientID(String clientID) throws JMSException {
        targetConnection.setClientID(clientID);
    }

    @Override
    public ConnectionMetaData getMetaData() throws JMSException {
        return targetConnection.getMetaData();
    }

    @Override
    public ExceptionListener getExceptionListener() throws JMSException {
        return targetConnection.getExceptionListener();
    }

    @Override
    public void setExceptionListener(ExceptionListener listener) throws JMSException {
        targetConnection.setExceptionListener(listener);
    }

    @Override
    public void start() throws JMSException {
        targetConnection.start();
    }

    @Override
    public void stop() throws JMSException {
        targetConnection.stop();
    }

    @Override
    public void close() throws JMSException {
        targetConnection.close();
    }

    @Override
    public ConnectionConsumer createConnectionConsumer(Destination destination, String messageSelector, ServerSessionPool sessionPool, int maxMessages) throws JMSException {
        return targetConnection.createConnectionConsumer(destination, messageSelector, sessionPool, maxMessages);
    }

    @Override
    public ConnectionConsumer createSharedConnectionConsumer(Topic topic, String subscriptionName, String messageSelector, ServerSessionPool sessionPool, int maxMessages) throws JMSException {
        return targetConnection.createSharedConnectionConsumer(topic, subscriptionName, messageSelector, sessionPool, maxMessages);
    }

    @Override
    public ConnectionConsumer createDurableConnectionConsumer(Topic topic, String subscriptionName, String messageSelector, ServerSessionPool sessionPool, int maxMessages) throws JMSException {
        return targetConnection.createDurableConnectionConsumer(topic, subscriptionName, messageSelector, sessionPool, maxMessages);
    }

    @Override
    public ConnectionConsumer createSharedDurableConnectionConsumer(Topic topic, String subscriptionName, String messageSelector, ServerSessionPool sessionPool, int maxMessages) throws JMSException {
        return targetConnection.createSharedDurableConnectionConsumer(topic, subscriptionName, messageSelector, sessionPool, maxMessages);
    }

    @Override
    public QueueSession createQueueSession(boolean transacted, int acknowledgeMode) throws JMSException {
        if (targetConnection instanceof QueueConnection queueConnection) {
            return queueConnection.createQueueSession(transacted, acknowledgeMode);
        } else {
            throw new jakarta.jms.IllegalStateException("'targetConnection' is not a QueueConnection");
        }

    }

    @Override
    public ConnectionConsumer createConnectionConsumer(Queue queue, String messageSelector, ServerSessionPool sessionPool, int maxMessages) throws JMSException {
        if (targetConnection instanceof QueueConnection queueConnection) {
            return queueConnection.createConnectionConsumer(queue, messageSelector, sessionPool, maxMessages);
        } else {
            throw new jakarta.jms.IllegalStateException("'targetConnection' is not a QueueConnection");
        }
    }

    @Override
    public TopicSession createTopicSession(boolean transacted, int acknowledgeMode) throws JMSException {
        if (targetConnection instanceof TopicConnection topicConnection) {
            return topicConnection.createTopicSession(transacted, acknowledgeMode);
        } else {
            throw new jakarta.jms.IllegalStateException("'targetConnection' is not a TopicConnection");
        }
    }

    @Override
    public ConnectionConsumer createConnectionConsumer(Topic topic, String messageSelector, ServerSessionPool sessionPool, int maxMessages) throws JMSException {
        if (targetConnection instanceof TopicConnection topicConnection) {
            return topicConnection.createConnectionConsumer(topic, messageSelector, sessionPool, maxMessages);
        } else {
            throw new jakarta.jms.IllegalStateException("'targetConnection' is not a TopicConnection");
        }
    }
}
