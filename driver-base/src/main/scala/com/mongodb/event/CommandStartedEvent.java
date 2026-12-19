package com.mongodb.event;

import java.util.Collections;
import java.util.Map;

public class CommandStartedEvent extends CommandEvent{
    public int getRequestId() {
        return 0;
    }

    public Map<Object, Object> getCommand() {
        return Collections.emptyMap();
    }

    public String getCommandName() {
        return "null";
    }
}
