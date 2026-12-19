package com.mongodb;

import org.bson.BSONObject;

import java.util.Map;

public interface DBObject extends BSONObject {
    Map<String, Object> toMap();
}
