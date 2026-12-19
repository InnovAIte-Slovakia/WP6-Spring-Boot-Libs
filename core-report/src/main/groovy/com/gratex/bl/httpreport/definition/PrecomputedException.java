package com.gratex.bl.httpreport.definition;

public class PrecomputedException extends RuntimeException{

    public PrecomputedException() {
    }

    public PrecomputedException(String message) {
        super(message);
    }

    public PrecomputedException(String message, Throwable cause) {
        super(message, cause);
    }

    public PrecomputedException(Throwable cause) {
        super(cause);
    }

    public PrecomputedException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }

}
