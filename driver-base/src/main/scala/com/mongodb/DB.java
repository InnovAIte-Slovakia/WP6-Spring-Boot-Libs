package com.mongodb;

public class DB {

    public DBCollection getCollection(String collectionName) {
        return new DBCollection(collectionName);
    }
}
