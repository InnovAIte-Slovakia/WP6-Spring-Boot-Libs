package com.gratex.logbook.artemis;

import com.gratex.logbook.jms.JmsSink;
import jakarta.annotation.Nonnull;
import jakarta.jms.*;

public class DelegatingXAConnection extends DelegatingConnection implements XAConnection, XATopicConnection, XAQueueConnection {

    public DelegatingXAConnection(@Nonnull Connection targetConnection, JmsSink jmsSink) {
        super(targetConnection, jmsSink);
    }

    @Override
    public XAQueueSession createXAQueueSession() throws JMSException {
        if (targetConnection instanceof XAQueueConnection xaQueueConnection) {
            return xaQueueConnection.createXAQueueSession();
        } else {
            throw new jakarta.jms.IllegalStateException("'targetConnection' is not a XAQueueConnection");
        }
    }

    @Override
    public XATopicSession createXATopicSession() throws JMSException {
        if (targetConnection instanceof XATopicConnection xaTopicConnection) {
            return xaTopicConnection.createXATopicSession();
        } else {
            throw new jakarta.jms.IllegalStateException("'targetConnection' is not a XATopicConnection");
        }
    }

    @Override
    public XASession createXASession() throws JMSException {
        if (targetConnection instanceof XAConnection xaConnection) {
            return xaConnection.createXASession();
        } else {
            throw new jakarta.jms.IllegalStateException("'targetConnection' is not a XAConnection");
        }
    }
}
