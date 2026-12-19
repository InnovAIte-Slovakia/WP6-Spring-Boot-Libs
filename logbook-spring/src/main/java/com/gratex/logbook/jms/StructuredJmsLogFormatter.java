package com.gratex.logbook.jms;

import jakarta.jms.Message;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public interface StructuredJmsLogFormatter extends JmsLogFormatter {

    @Override
    default String format(JmsMessage message) throws Exception {
        return format(prepare(message));
    }

    String format(Map<String, Object> content) throws Exception;

    default Map<String, Object> prepare(JmsMessage message) throws Exception {
        final Map<String, Object> content = new LinkedHashMap<>();
        final Message m = message.getMessage();

        content.put("origin", message.getOrigin().name().toLowerCase(Locale.ROOT));
        content.put("type", message.getType().name().toLowerCase(Locale.ROOT));
        content.put("jmsType", message.getOrigin().getJmsTypeName().toLowerCase(Locale.ROOT));

        prepareDestination(message.getDestination()).ifPresent(dest -> {
            content.put("destination", dest.type());
            content.put("destinationName", dest.name());
        });

        prepareDestination(message.getReplyToDestination()).ifPresent(dest -> {
            content.put("replyToDestination", dest.type());
            content.put("replyToDestinationName", dest.name());
        });

        Optional.ofNullable(m.getJMSMessageID()).ifPresent(s -> content.put("jmsMessageId", s));
        Optional.ofNullable(m.getJMSCorrelationID()).ifPresent(s -> content.put("jmsCorrelationId", s));
        content.put("jmsTimestamp", m.getJMSTimestamp());
        content.put("jmsDeliveryTime", m.getJMSDeliveryTime());
        content.put("redelivered", m.getJMSRedelivered());

        prepareDeliveryMode(message.getDeliveryMode()).ifPresent(deliveryMode -> {
            content.put("deliveryMode", deliveryMode);
        });

        content.put("priority", message.getPriority());
        content.put("timeToLive", message.getTimeToLive());

        final Map<String, Object> properties = new LinkedHashMap<>();

        for (Object o : (Iterable) m.getPropertyNames()::asIterator) {
            String key = o.toString();
            Object value = m.getObjectProperty(key);
            properties.put(key, value);
        }
        if (!properties.isEmpty()) {
            content.put("properties", properties);
        }

        prepareBody(message).ifPresent(body -> content.put("body", body));
        return content;
    }


}
