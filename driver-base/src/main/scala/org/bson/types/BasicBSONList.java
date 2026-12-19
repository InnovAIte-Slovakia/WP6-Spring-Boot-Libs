package org.bson.types;

import org.bson.BSONObject;
import org.bson.BsonDocument;
import org.bson.codecs.configuration.CodecRegistry;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

public class BasicBSONList extends ArrayList<Object> implements BSONObject {

    public BasicBSONList(int initialCapacity) {
        super(initialCapacity);
    }

    public BasicBSONList() {
    }

    public BasicBSONList(Collection<?> c) {
        super(c);
    }

    @Override
    public Object get(String key) {
        return get(Integer.parseInt(key));
    }

    @Override
    public Object put(String k, Object value) {
        int key = Integer.parseInt(k);
        while (key >= size()) {
            add(null);
        }
        set(key, value);
        return value;
    }

    @Override
    public Set<String> keySet() {
        Set<String> s = new HashSet<>();
        for(int i = 0; i < size(); i++) s.add(""+i);
        return s;
    }

    @Override
    public Object removeField(String aClass) {
        int i = Integer.parseInt(aClass);
        if (i < 0) {
            return null;
        }
        if (i >= size()) {
            return null;
        }
        return remove(i);
    }

    @Override
    public <TDocument> BsonDocument toBsonDocument(Class<TDocument> tDocumentClass, CodecRegistry codecRegistry) {
        throw new UnsupportedOperationException();
    }
}
