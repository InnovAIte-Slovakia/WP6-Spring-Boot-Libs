package org.bson;

import com.gratex.bson.Convert;
import groovy.json.JsonSlurper;
import org.bson.codecs.configuration.CodecRegistry;
import org.bson.conversions.Bson;

import java.util.LinkedHashMap;
import java.util.Map;

public class Document extends LinkedHashMap<String, Object> implements Bson {

    public Document(){}

    public Document(String key, Object value) {
        put(key, value);
    }

    public Document(Map<String, Object> map) {
        putAll(map);
    }

    @Override
    public <TDocument> BsonDocument toBsonDocument(Class<TDocument> tDocumentClass, CodecRegistry codecRegistry) {
        return Convert.toBson(this);
    }

    public static Document parse(final String json) {
        JsonSlurper sl = new JsonSlurper();
        Map m = (Map)sl.parseText(json);
        return new Document(m);
    }

    public Boolean getBoolean(final Object key) {
        return (Boolean) get(key);
    }

    public String getString(final Object key) {
        return (String) get(key);
    }

    public Document append(final String key, final Object value) {
        put(key, value);
        return this;
    }

}
