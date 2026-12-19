package com.gratex.logbook.artemis;

import com.gratex.logbook.jms.JmsSink;
import jakarta.annotation.Nonnull;
import jakarta.jms.*;

import java.io.Serializable;

public class DelegatingSession implements Session {
    protected final Session targetSession;
    protected final JmsSink jmsSink;

    public DelegatingSession(@Nonnull Session targetSession, JmsSink jmsSink) {
        this.targetSession = targetSession;
        this.jmsSink = jmsSink;
    }

    @Override
    public BytesMessage createBytesMessage() throws JMSException {
        return targetSession.createBytesMessage();
    }

    @Override
    public MapMessage createMapMessage() throws JMSException {
        return targetSession.createMapMessage();
    }

    @Override
    public Message createMessage() throws JMSException {
        return targetSession.createMessage();
    }

    @Override
    public ObjectMessage createObjectMessage() throws JMSException {
        return targetSession.createObjectMessage();
    }

    @Override
    public ObjectMessage createObjectMessage(Serializable object) throws JMSException {
        return targetSession.createObjectMessage(object);
    }

    @Override
    public StreamMessage createStreamMessage() throws JMSException {
        return targetSession.createStreamMessage();
    }

    @Override
    public TextMessage createTextMessage() throws JMSException {
        return targetSession.createTextMessage();
    }

    @Override
    public TextMessage createTextMessage(String text) throws JMSException {
        return targetSession.createTextMessage(text);
    }

    @Override
    public boolean getTransacted() throws JMSException {
        return targetSession.getTransacted();
    }

    @Override
    public int getAcknowledgeMode() throws JMSException {
        return targetSession.getAcknowledgeMode();
    }

    @Override
    public void commit() throws JMSException {
        targetSession.commit();
    }

    @Override
    public void rollback() throws JMSException {
        targetSession.rollback();
    }

    @Override
    public void close() throws JMSException {
        targetSession.close();
    }

    @Override
    public void recover() throws JMSException {
        targetSession.recover();
    }

    @Override
    public MessageListener getMessageListener() throws JMSException {
        return targetSession.getMessageListener();
    }

    @Override
    public void setMessageListener(MessageListener listener) throws JMSException {
        targetSession.setMessageListener(listener);
    }

    @Override
    public void run() {
        targetSession.run();
    }

    @Override
    public MessageProducer createProducer(Destination destination) throws JMSException {
        return new LoggingMessageProducer(targetSession.createProducer(destination), jmsSink);
    }

    @Override
    public MessageConsumer createConsumer(Destination destination) throws JMSException {
        return new LoggingMessageConsumer(targetSession.createConsumer(destination), jmsSink);
    }

    @Override
    public MessageConsumer createConsumer(Destination destination, String messageSelector) throws JMSException {
        return new LoggingMessageConsumer(targetSession.createConsumer(destination, messageSelector), jmsSink);
    }

    @Override
    public MessageConsumer createConsumer(Destination destination, String messageSelector, boolean noLocal) throws JMSException {
        return new LoggingMessageConsumer(targetSession.createConsumer(destination, messageSelector, noLocal), jmsSink);
    }

    @Override
    public MessageConsumer createSharedConsumer(Topic topic, String sharedSubscriptionName) throws JMSException {
        return targetSession.createSharedConsumer(topic, sharedSubscriptionName);
    }

    @Override
    public MessageConsumer createSharedConsumer(Topic topic, String sharedSubscriptionName, String messageSelector) throws JMSException {
        return targetSession.createSharedConsumer(topic, sharedSubscriptionName, messageSelector);
    }

    @Override
    public Queue createQueue(String queueName) throws JMSException {
        return targetSession.createQueue(queueName);
    }

    @Override
    public Topic createTopic(String topicName) throws JMSException {
        return targetSession.createTopic(topicName);
    }

    @Override
    public TopicSubscriber createDurableSubscriber(Topic topic, String name) throws JMSException {
        return targetSession.createDurableSubscriber(topic, name);
    }

    @Override
    public TopicSubscriber createDurableSubscriber(Topic topic, String name, String messageSelector, boolean noLocal) throws JMSException {
        return targetSession.createDurableSubscriber(topic, name, messageSelector, noLocal);
    }

    @Override
    public MessageConsumer createDurableConsumer(Topic topic, String name) throws JMSException {
        return targetSession.createDurableConsumer(topic, name);
    }

    @Override
    public MessageConsumer createDurableConsumer(Topic topic, String name, String messageSelector, boolean noLocal) throws JMSException {
        return targetSession.createDurableConsumer(topic, name, messageSelector, noLocal);
    }

    @Override
    public MessageConsumer createSharedDurableConsumer(Topic topic, String name) throws JMSException {
        return targetSession.createSharedDurableConsumer(topic, name);
    }

    @Override
    public MessageConsumer createSharedDurableConsumer(Topic topic, String name, String messageSelector) throws JMSException {
        return targetSession.createSharedDurableConsumer(topic, name, messageSelector);
    }

    @Override
    public QueueBrowser createBrowser(Queue queue) throws JMSException {
        return targetSession.createBrowser(queue);
    }

    @Override
    public QueueBrowser createBrowser(Queue queue, String messageSelector) throws JMSException {
        return targetSession.createBrowser(queue, messageSelector);
    }

    @Override
    public TemporaryQueue createTemporaryQueue() throws JMSException {
        return targetSession.createTemporaryQueue();
    }

    @Override
    public TemporaryTopic createTemporaryTopic() throws JMSException {
        return targetSession.createTemporaryTopic();
    }

    @Override
    public void unsubscribe(String name) throws JMSException {
        targetSession.unsubscribe(name);
    }
}
