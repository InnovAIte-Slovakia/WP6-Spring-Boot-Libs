package org.bson;

import org.bson.conversions.Bson;

import java.util.Set;

public interface BSONObject extends Bson {

    Object get(String key);

    Object put(String key, Object v);

    Set<String> keySet();

    Object removeField(String aClass);
}
