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

public class LoggingMessageConsumer implements MessageConsumer {
    private final Logger log = LoggerFactory.getLogger(Logbook.class);
    private final JmsSink jmsSink;
    private final MessageConsumer tragetMessageConsumer;

    public LoggingMessageConsumer(@Nonnull MessageConsumer tragetMessageConsumer, JmsSink jmsSink) {
        this.tragetMessageConsumer = tragetMessageConsumer;
        this.jmsSink = jmsSink;
    }

    @Override
    public String getMessageSelector() throws JMSException {
        return tragetMessageConsumer.getMessageSelector();
    }

    @Override
    public MessageListener getMessageListener() throws JMSException {
        return tragetMessageConsumer.getMessageListener();
    }

    @Override
    public void setMessageListener(MessageListener listener) throws JMSException {
        tragetMessageConsumer.setMessageListener(listener);
    }

    private Message log(Message message) {
        if (message instanceof TextMessage textMessage) {
            try {
                jmsSink.write(new JmsTextMessage(Origin.INBOUND, Type.REQUEST, textMessage));
            } catch (Exception e) {
                log.error("Unable to write to jmsSink", e);
            }
        }
        return message;
    }

    @Override
    public Message receive() throws JMSException {
        return log(tragetMessageConsumer.receive());
    }

    @Override
    public Message receive(long timeout) throws JMSException {
        return log(tragetMessageConsumer.receive(timeout));
    }

    @Override
    public Message receiveNoWait() throws JMSException {
        return log(tragetMessageConsumer.receiveNoWait());
    }

    @Override
    public void close() throws JMSException {
        tragetMessageConsumer.close();
    }
}
