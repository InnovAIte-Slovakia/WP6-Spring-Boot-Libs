package com.gratex.logbook;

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

    public boolean removeEmptyEntry(Map.Entry<String, String> entry){
        String key = entry.getKey();
        String value = entry.getValue();
        return key == null || key.isBlank() || value == null || value.isBlank();
    }

}
