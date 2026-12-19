package com.mongodb;

import com.gratex.bson.Convert;
import org.bson.BSONObject;
import org.bson.BsonDocument;
import org.bson.codecs.configuration.CodecRegistry;

import java.util.LinkedHashMap;

public class LazyDBObject extends LinkedHashMap<String, Object> implements BSONObject {

    @Override
    public Object get(String key) {
        return super.get(key);
    }

    @Override
    public Object removeField(String aClass) {
        return remove(aClass);
    }

    @Override
    public <TDocument> BsonDocument toBsonDocument(Class<TDocument> tDocumentClass, CodecRegistry codecRegistry) {
        return Convert.toBson(this);
    }
}
