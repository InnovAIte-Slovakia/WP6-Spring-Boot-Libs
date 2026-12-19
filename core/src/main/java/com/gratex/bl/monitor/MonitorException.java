package com.gratex.bl.monitor;

import java.util.Objects;

public class MonitorException extends RuntimeException {

    private final String monitorId;

    public MonitorException(String monitorId, String message) {
        super(message);
        Objects.requireNonNull(monitorId);
        this.monitorId = monitorId;
    }

    public MonitorException(String monitorId, String message, Throwable cause) {
        super(message, cause);
        Objects.requireNonNull(monitorId);
        this.monitorId = monitorId;
    }

    public String getMonitorId() {
        return monitorId;
    }
}
