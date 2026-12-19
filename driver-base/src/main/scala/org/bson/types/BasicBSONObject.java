package org.bson.types;

import org.bson.BSONObject;
import org.bson.BsonDocument;
import org.bson.codecs.configuration.CodecRegistry;

import java.util.LinkedHashMap;
import java.util.Map;

public class BasicBSONObject extends LinkedHashMap<String, Object> implements BSONObject {

    public BasicBSONObject(){
    }

    public BasicBSONObject(int initialCapacity) {
        super(initialCapacity);
    }

    public BasicBSONObject(String field, Object val){
        put(field, val);
    }

    @Override
    public Object get(String key) {
        return get(key);
    }

    @Override
    public Object removeField(String aClass) {
        return remove(aClass);
    }

    @Override
    public <TDocument> BsonDocument toBsonDocument(Class<TDocument> tDocumentClass, CodecRegistry codecRegistry) {
        return new BsonDocument((Map)this);
    }
}
