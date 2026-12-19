package com.mongodb;

import org.bson.conversions.Bson;
import org.bson.types.BasicBSONObject;

import java.util.Map;

public class BasicDBObject extends BasicBSONObject implements DBObject, Bson {

    public BasicDBObject(){}

    public BasicDBObject(final String key, final Object value) {
        put(key, value);
    }

    public BasicDBObject(int initialCapacity) {
        super(initialCapacity);
    }

    @Override
    public Map<String, Object> toMap() {
        return this;
    }
}
