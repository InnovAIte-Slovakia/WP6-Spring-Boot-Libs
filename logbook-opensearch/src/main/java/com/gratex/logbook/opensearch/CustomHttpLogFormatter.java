package com.gratex.logbook.opensearch;

import org.apache.hc.core5.http.ContentType;
import org.zalando.logbook.HttpMessage;
import org.zalando.logbook.StructuredHttpLogFormatter;
import tools.jackson.core.io.JsonStringEncoder;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;

public class CustomHttpLogFormatter implements StructuredHttpLogFormatter {

    @Override
    public Optional<Object> prepareBody(final HttpMessage message) throws IOException {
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
