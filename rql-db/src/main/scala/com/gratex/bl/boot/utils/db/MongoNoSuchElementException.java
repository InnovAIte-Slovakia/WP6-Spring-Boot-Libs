package com.gratex.bl.boot.utils.db;

import java.util.NoSuchElementException;

public class MongoNoSuchElementException extends NoSuchElementException {

    public MongoNoSuchElementException() {
    }

    public MongoNoSuchElementException(String s, Throwable cause) {
        super(s, cause);
    }

    public MongoNoSuchElementException(Throwable cause) {
        super(cause);
    }

    public MongoNoSuchElementException(String s) {
        super(s);
    }
}
