package com.gratex.logbook.opensearch.jms;

import com.gratex.logbook.jms.JmsMessage;
import com.gratex.logbook.jms.StructuredJmsLogFormatter;
import org.apache.hc.core5.http.ContentType;
import tools.jackson.core.io.JsonStringEncoder;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;

public class CustomJmsLogFormatter implements StructuredJmsLogFormatter {

    @Override
    public Optional<Object> prepareBody(final JmsMessage message) throws Exception {
        final String contentType = message.getContentType();
        final String body = message.getBodyAsString();
        if (body.isEmpty()) {
            return Optional.empty();
        }

        ContentType contentTypeParsed = ContentType.parse(contentType);
        if (contentType != null && contentTypeParsed.isSameMimeType(ContentType.APPLICATION_JSON)) {
            return Optional.of(String.valueOf(JsonStringEncoder.getInstance().quoteAsCharArray(body)));
        } else {
            return Optional.of(body);
        }
    }

    @Override
    public String format(final Map<String, Object> content) throws IOException {
        throw new UnsupportedOperationException();
    }
}
