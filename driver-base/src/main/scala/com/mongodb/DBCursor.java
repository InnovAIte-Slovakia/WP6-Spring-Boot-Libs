package com.mongodb;

import java.util.Iterator;

public class DBCursor implements Iterator<DBObject> {

    public void limit(int lim) {
    }

    public void skip(int skip) {
    }

    public void sort(BasicDBObject sort) {
    }

    @Override
    public boolean hasNext() {
        return false;
    }

    @Override
    public DBObject next() {
        return null;
    }
}
