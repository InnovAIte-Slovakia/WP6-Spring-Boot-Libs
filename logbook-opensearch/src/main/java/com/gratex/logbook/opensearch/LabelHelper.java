package com.gratex.logbook.opensearch;

import lombok.experimental.UtilityClass;
import org.zalando.logbook.Origin;

import java.util.Map;

@UtilityClass
public class LabelHelper {

    @UtilityClass
    public class Level {
        public String INFO = "INFO";

        public String ERROR = "ERROR";
    }

    @UtilityClass
    public class LogType {
        public String AUDIT = "audit";
    }

    @UtilityClass
    public class Protocol {
        public String HTTP = "http";

        public String JMS = "jms";
    }

    public String responseOrigin(Origin origin) {
        return switch (origin) {
            case LOCAL -> "inbound";
            case REMOTE -> "outbound";
            default -> throw new IllegalArgumentException(origin.name() + " is not supported");
        };
    }

    public String requestOrigin(Origin origin) {
        return switch (origin) {
            case LOCAL -> "outbound";
            case REMOTE -> "inbound";
            default -> throw new IllegalArgumentException(origin.name() + " is not supported");
        };
    }

    public boolean removeEmptyEntry(Map.Entry<String, Object> entry) {
        String key = entry.getKey();
        Object value = entry.getValue();
        if (value instanceof String valueStr) {
            return valueStr.isBlank();
        }
        return key == null || key.isBlank() || value == null;
    }
}
