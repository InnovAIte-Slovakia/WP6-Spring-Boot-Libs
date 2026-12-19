package com.gratex.logbook.jms;

import jakarta.jms.Destination;
import jakarta.jms.JMSException;
import jakarta.jms.Message;
import jakarta.jms.TextMessage;

import java.time.Instant;

public class JmsTextMessage implements JmsMessage {

    private final Type type;
    private final Destination destination;
    private final TextMessage textMessage;
    private final int deliveryMode;
    private final int priority;
    private final long timeToLive;
    private final Destination jmsReplyTo;
    private final Origin origin;
    private final String contentType;

    public JmsTextMessage(Origin origin, Type type, TextMessage textMessage) throws JMSException {
        this(origin, type, textMessage.getJMSDestination(), textMessage,  textMessage.getJMSDeliveryMode(), textMessage.getJMSPriority(), textMessage.getJMSExpiration());
    }

    public JmsTextMessage(Origin origin, Type type, Destination destination, TextMessage textMessage, int deliveryMode, int priority, long timeToLive) throws JMSException {
        this.origin = origin;
        this.type = type;
        this.destination = destination;
        this.textMessage = textMessage;
        this.deliveryMode = deliveryMode;
        this.priority = priority;
        this.timeToLive = timeToLive;
        this.jmsReplyTo = textMessage.getJMSReplyTo();
        this.contentType = textMessage.propertyExists("_type") ? "application/json" : "text/plain";
    }

    @Override
    public String getContentType() {
        return contentType;
    }

    @Override
    public Message getMessage() {
        return textMessage;
    }

    @Override
    public Destination getDestination() {
        return destination;
    }

    @Override
    public Destination getReplyToDestination() {
        return jmsReplyTo;
    }

    @Override
    public int getDeliveryMode() {
        return deliveryMode;
    }

    @Override
    public int getPriority() {
        return priority;
    }

    @Override
    public long getTimeToLive() {
        return timeToLive;
    }

    @Override
    public Origin getOrigin() {
        return origin;
    }


    @Override
    public Type getType() {
        return type;
    }

    @Override
    public Instant time() throws JMSException {
        return Instant.ofEpochMilli(textMessage.getJMSTimestamp());
    }

    @Override
    public byte[] getBody() throws Exception {
        return textMessage.getText().getBytes();
    }

    @Override
    public String getBodyAsString() throws JMSException {
        return textMessage.getText();
    }
}
