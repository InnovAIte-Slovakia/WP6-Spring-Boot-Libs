package com.mongodb;

public class MongoTimeoutException extends RuntimeException {

    public MongoTimeoutException() {
    }

    public MongoTimeoutException(String message) {
        super(message);
    }

    public MongoTimeoutException(String message, Throwable cause) {
        super(message, cause);
    }

    public MongoTimeoutException(Throwable cause) {
        super(cause);
    }

    public MongoTimeoutException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
