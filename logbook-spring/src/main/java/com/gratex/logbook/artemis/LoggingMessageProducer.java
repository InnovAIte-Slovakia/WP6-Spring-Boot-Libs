package com.gratex.logbook.artemis;

import com.gratex.logbook.jms.JmsSink;
import com.gratex.logbook.jms.JmsTextMessage;
import com.gratex.logbook.jms.Origin;
import com.gratex.logbook.jms.Type;
import jakarta.annotation.Nonnull;
import jakarta.jms.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.zalando.logbook.Logbook;

public class LoggingMessageProducer implements MessageProducer {
    private final Logger log = LoggerFactory.getLogger(Logbook.class);
    private final JmsSink jmsSink;
    private final MessageProducer targetMessageProducer;

    public LoggingMessageProducer(@Nonnull MessageProducer targetMessageProducer, JmsSink jmsSink) {
        this.targetMessageProducer = targetMessageProducer;
        this.jmsSink = jmsSink;
    }

    @Override
    public void setDisableMessageID(boolean value) throws JMSException {
        targetMessageProducer.setDisableMessageID(value);
    }

    @Override
    public boolean getDisableMessageID() throws JMSException {
        return targetMessageProducer.getDisableMessageID();
    }

    @Override
    public void setDisableMessageTimestamp(boolean value) throws JMSException {
        targetMessageProducer.setDisableMessageTimestamp(value);
    }

    @Override
    public boolean getDisableMessageTimestamp() throws JMSException {
        return targetMessageProducer.getDisableMessageTimestamp();
    }

    @Override
    public void setDeliveryMode(int deliveryMode) throws JMSException {
        targetMessageProducer.setDeliveryMode(deliveryMode);
    }

    @Override
    public int getDeliveryMode() throws JMSException {
        return targetMessageProducer.getDeliveryMode();
    }

    @Override
    public void setPriority(int defaultPriority) throws JMSException {
        targetMessageProducer.setPriority(defaultPriority);
    }

    @Override
    public int getPriority() throws JMSException {
        return targetMessageProducer.getPriority();
    }

    @Override
    public void setTimeToLive(long timeToLive) throws JMSException {
        targetMessageProducer.setTimeToLive(timeToLive);
    }

    @Override
    public long getTimeToLive() throws JMSException {
        return targetMessageProducer.getTimeToLive();
    }

    @Override
    public void setDeliveryDelay(long deliveryDelay) throws JMSException {
        targetMessageProducer.setDeliveryDelay(deliveryDelay);
    }

    @Override
    public long getDeliveryDelay() throws JMSException {
        return targetMessageProducer.getDeliveryDelay();
    }

    @Override
    public Destination getDestination() throws JMSException {
        return targetMessageProducer.getDestination();
    }

    @Override
    public void close() throws JMSException {
        targetMessageProducer.close();
    }

    private void log(Message message) throws JMSException {
        log(message.getJMSDestination(), message, message.getJMSDeliveryMode(), message.getJMSPriority(), message.getJMSExpiration());
    }

    private void log(Destination destination, Message message) throws JMSException {
        log(destination, message, message.getJMSDeliveryMode(), message.getJMSPriority(), message.getJMSExpiration());
    }

    private void log(Message message, int deliveryMode, int priority, long timeToLive) throws JMSException {
        log(message.getJMSDestination(), message, deliveryMode, priority, timeToLive);
    }

    private void log(Destination destination, Message message, int deliveryMode, int priority, long timeToLive) {
        if (message instanceof TextMessage textMessage) {
            try {
                jmsSink.write(new JmsTextMessage(Origin.OUTBOUND, Type.REQUEST, destination, textMessage, deliveryMode, priority, timeToLive));
            } catch (Exception e) {
                log.error("Unable to write to jmsSink", e);
            }
        }
    }

    @Override
    public void send(Message message) throws JMSException {
        log(message);
        targetMessageProducer.send(message);
    }

    @Override
    public void send(Message message, int deliveryMode, int priority, long timeToLive) throws JMSException {
        log(message, deliveryMode, priority, timeToLive);
        targetMessageProducer.send(message, deliveryMode, priority, timeToLive);
    }

    @Override
    public void send(Destination destination, Message message) throws JMSException {
        log(destination, message);
        targetMessageProducer.send(destination, message);
    }

    @Override
    public void send(Destination destination, Message message, int deliveryMode, int priority, long timeToLive) throws JMSException {
        log(destination, message, deliveryMode, priority, timeToLive);
        targetMessageProducer.send(destination, message, deliveryMode, priority, timeToLive);
    }

    @Override
    public void send(Message message, CompletionListener completionListener) throws JMSException {
        log(message);
        targetMessageProducer.send(message, completionListener);
    }

    @Override
    public void send(Message message, int deliveryMode, int priority, long timeToLive, CompletionListener completionListener) throws JMSException {
        log(message, deliveryMode, priority, timeToLive);
        targetMessageProducer.send(message, deliveryMode, priority, timeToLive, completionListener);
    }

    @Override
    public void send(Destination destination, Message message, CompletionListener completionListener) throws JMSException {
        log(destination, message);
        targetMessageProducer.send(destination, message, completionListener);
    }

    @Override
    public void send(Destination destination, Message message, int deliveryMode, int priority, long timeToLive, CompletionListener completionListener) throws JMSException {
        log(destination, message, deliveryMode, priority, timeToLive);
        targetMessageProducer.send(destination, message, deliveryMode, priority, timeToLive, completionListener);
    }
}
