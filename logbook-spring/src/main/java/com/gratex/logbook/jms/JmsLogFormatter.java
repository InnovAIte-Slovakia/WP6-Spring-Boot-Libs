package com.gratex.logbook.jms;

import jakarta.jms.*;

import java.util.Optional;

public interface JmsLogFormatter {

    String format(JmsMessage message) throws Exception;


    record Dest(String type, String name) {
    }

    default Optional<Object> prepareBody(final JmsMessage message) throws Exception {
        final String body = message.getBodyAsString();
        return Optional.ofNullable(body.isEmpty() ? null : body);
    }

    default Optional<Dest> prepareDestination(final Destination destination) throws JMSException {
        if (destination == null) {
            return Optional.empty();
        }
        if (destination instanceof Queue queue) {
            return Optional.of(new Dest("queue", queue.getQueueName()));
        }
        return Optional.of(new Dest("topic", ((Topic) destination).getTopicName()));
    }

    default Optional<String> prepareDeliveryMode(int deliveryMode){
        return switch (deliveryMode) {
            case DeliveryMode.NON_PERSISTENT -> Optional.of("non-persistent");
            case DeliveryMode.PERSISTENT -> Optional.of("persistent");
            default -> Optional.empty();
        };
    }

}
