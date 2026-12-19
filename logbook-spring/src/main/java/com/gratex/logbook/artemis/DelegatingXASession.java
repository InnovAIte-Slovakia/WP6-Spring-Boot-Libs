package com.gratex.logbook.artemis;

import com.gratex.logbook.jms.JmsSink;
import jakarta.annotation.Nonnull;
import jakarta.jms.*;

import javax.transaction.xa.XAResource;

public class DelegatingXASession extends DelegatingSession implements XASession, XAQueueSession, XATopicSession {

    public DelegatingXASession(@Nonnull Session targetSession, JmsSink jmsSink) {
        super(targetSession, jmsSink);
    }

    @Override
    public QueueSession getQueueSession() throws JMSException {
        if (targetSession instanceof XAQueueSession xaQueueSession) {
            return xaQueueSession.getQueueSession();
        } else {
            throw new jakarta.jms.IllegalStateException("'targetSession' is not a XAQueueSession");
        }
    }

    @Override
    public TopicSession getTopicSession() throws JMSException {
        if (targetSession instanceof XATopicSession xaTopicSession) {
            return xaTopicSession.getTopicSession();
        } else {
            throw new jakarta.jms.IllegalStateException("'targetSession' is not a XATopicSession");
        }
    }

    @Override
    public Session getSession() throws JMSException {
        if (targetSession instanceof XASession xaSession) {
            return xaSession.getSession();
        } else {
            throw new jakarta.jms.IllegalStateException("'targetSession' is not a XASession");
        }
    }

    @Override
    public XAResource getXAResource() {
        if (targetSession instanceof XASession xaSession) {
            return xaSession.getXAResource();
        } else {
            throw new RuntimeException("'targetSession' is not a XASession");
        }
    }
}
