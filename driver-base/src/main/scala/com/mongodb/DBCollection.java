package com.mongodb;

public class DBCollection {

    String collectionName;

    public DBCollection(String collectionName) {
        this.collectionName = collectionName;
    }

    public long count(final DBObject query) {
        throw new UnsupportedOperationException();
    }

    public DBCursor find(DBObject q, BasicDBObject select) {
        throw new UnsupportedOperationException();
    }

}
