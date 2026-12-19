package com.gratex.logbook.jms;

import jakarta.jms.Destination;
import jakarta.jms.Message;

import java.time.Instant;

public interface JmsMessage {

    Message getMessage();

    String getContentType();

    Destination getDestination();

    Destination getReplyToDestination();

    int getDeliveryMode();

    int getPriority();

    long getTimeToLive();

    Origin getOrigin();

    Type getType();

    Instant time() throws Exception;

    byte[] getBody() throws Exception;

    String getBodyAsString() throws Exception;
}
