package com.mongodb.client;

public class SqlSateException extends RuntimeException{

    public SqlSateException() {
    }

    public SqlSateException(String message) {
        super(message);
    }

    public SqlSateException(String message, Throwable cause) {
        super(message, cause);
    }

    public SqlSateException(Throwable cause) {
        super(cause);
    }

    public SqlSateException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
