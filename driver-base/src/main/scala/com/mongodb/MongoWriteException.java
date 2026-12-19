package com.mongodb;

public class MongoWriteException extends RuntimeException{

    public MongoWriteException() {
    }

    public MongoWriteException(String message) {
        super(message);
    }

    public MongoWriteException(String message, Throwable cause) {
        super(message, cause);
    }

    public MongoWriteException(Throwable cause) {
        super(cause);
    }

    public MongoWriteException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }

}
