package com.mongodb;

import com.mongodb.bulk.BulkWriteError;

import java.util.List;

public class MongoBulkWriteException extends RuntimeException {

    public MongoBulkWriteException() {
    }

    public MongoBulkWriteException(String message) {
        super(message);
    }

    public MongoBulkWriteException(String message, Throwable cause) {
        super(message, cause);
    }

    public MongoBulkWriteException(Throwable cause) {
        super(cause);
    }

    public MongoBulkWriteException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }

    public List<BulkWriteError> getWriteErrors() {
        return null;
    }

}
