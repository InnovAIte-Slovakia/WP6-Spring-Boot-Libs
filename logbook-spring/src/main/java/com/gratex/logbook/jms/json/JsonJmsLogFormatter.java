package com.gratex.logbook.jms.json;

import com.fasterxml.jackson.annotation.JsonRawValue;
import com.fasterxml.jackson.annotation.JsonValue;
import tools.jackson.databind.ObjectMapper;
import com.gratex.logbook.jms.JmsMessage;
import com.gratex.logbook.jms.StructuredJmsLogFormatter;
import lombok.Generated;
import org.zalando.logbook.ContentType;

import java.util.Map;
import java.util.Optional;

public class JsonJmsLogFormatter implements StructuredJmsLogFormatter {

    private final ObjectMapper mapper;

    public JsonJmsLogFormatter() {
        this(new ObjectMapper());
    }

    public JsonJmsLogFormatter(final ObjectMapper mapper) {
        this.mapper = mapper;
    }

    public String format(final Map<String, Object> content) throws Exception {
        return this.mapper.writeValueAsString(content);
    }

    public Optional<Object> prepareBody(final JmsMessage message) throws Exception {
        String contentType = message.getContentType();
        String body = message.getBodyAsString();
        if (body.isEmpty()) {
            return Optional.empty();
        } else {
            return ContentType.isJsonMediaType(contentType) ? Optional.of(new JsonBody(body)) : Optional.of(body);
        }
    }

    private static final class JsonBody {
        String json;

        @JsonRawValue
        @JsonValue
        public String getJson() {
            return this.json;
        }

        @Generated
        public JsonBody(final String json) {
            this.json = json;
        }
    }
}
