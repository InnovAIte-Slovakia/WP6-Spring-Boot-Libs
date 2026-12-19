package com.gratex.logbook.jms.core;

import com.gratex.logbook.jms.JmsLogFormatter;
import com.gratex.logbook.jms.JmsMessage;
import jakarta.jms.Message;

import java.util.Locale;
import java.util.Optional;

public class DefaultJmsLogFormatter implements JmsLogFormatter {
    @Override
    public String format(JmsMessage message) throws Exception {
        final String body = message.getBodyAsString();
        final Message m = message.getMessage();
        final StringBuilder result = new StringBuilder(body.length() + 2048);

        prepareDestination(message.getDestination()).ifPresent(dest -> {
            result.append(" Destination: ");
            result.append(dest.type());
            result.append("\n Destination name: ");
            result.append(dest.name());
            result.append("\n");
        });

        prepareDestination(message.getReplyToDestination()).ifPresent(dest -> {
            result.append(" Reply to destination: ");
            result.append(dest.type());
            result.append("\n Destination name: ");
            result.append(dest.name());
            result.append("\n");
        });

        Optional.ofNullable(m.getJMSMessageID()).ifPresent(s -> {
            result.append(" JMS MessageID: ");
            result.append(s);
            result.append("\n");
        });

        Optional.ofNullable(m.getJMSCorrelationID()).ifPresent(s -> {
            result.append(" JMS CorrelationID: ");
            result.append(s);
            result.append("\n");
        });

        result.append(" Jms Timestamp: ");
        result.append(m.getJMSTimestamp());
        result.append("\n");

        result.append(" Jms Delivery Time: ");
        result.append(m.getJMSDeliveryTime());
        result.append("\n");

        result.append(" Redelivered: ");
        result.append(m.getJMSRedelivered());
        result.append("\n");

        prepareDeliveryMode(message.getDeliveryMode()).ifPresent(deliveryMode -> {
            result.append(" Delivery mode: ");
            result.append(deliveryMode);
            result.append("\n");
        });

        result.append(" Priority: ");
        result.append(message.getPriority());
        result.append("\n");

        result.append(" Time to live: ");
        result.append(message.getTimeToLive());
        result.append("\n");


        for (Object o : (Iterable) m.getPropertyNames()::asIterator) {
            String key = o.toString();
            Object value = m.getObjectProperty(key);
            result.append("Property `");
            result.append(key);
            result.append("`: ");
            result.append(value);
            result.append('\n');
        }

        result.append("Origin: ");
        result.append(origin(message));
        result.append('\n');

        result.append("Type: ");
        result.append(type(message));
        result.append('\n');

        result.append("Jms Type: ");
        result.append( message.getOrigin().getJmsTypeName());
        result.append('\n');
        writeBody(body, result);

        return result.toString();
    }

    private String origin(final JmsMessage message) {
        return message.getOrigin().name().toLowerCase(Locale.ROOT);
    }

    private String type(final JmsMessage message) {
        return message.getType().name().toLowerCase(Locale.ROOT);
    }

    private void writeBody(final String body, final StringBuilder output) {
        if (!body.isEmpty()) {
            output.append('\n');
            output.append(body);
        } else {
            output.setLength(output.length() - 1); // discard last newline
        }
    }
}
