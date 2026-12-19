package com.mongodb.client.model;

import org.bson.conversions.Bson;
import org.bson.types.BasicBSONObject;

import java.util.List;
import java.util.Map;

import static java.util.Arrays.asList;

public class Projections {

    public static BasicBSONObject computed(final String fieldNames, Object o) {
        return new BasicBSONObject(fieldNames, o);
    }

    public static BasicBSONObject computed(final String... fieldNames) {
        return include(asList(fieldNames));
    }

    public static BasicBSONObject computed(final List<String> fieldNames) {
        return include(fieldNames);
    }

    public static BasicBSONObject include(final String... fieldNames) {
        return include(asList(fieldNames));
    }

    public static BasicBSONObject include(final List<String> fieldNames) {
        BasicBSONObject o = new BasicBSONObject();
        for(String n : fieldNames) o.put(n, 1);
        return o;
    }

    public static BasicBSONObject exclude(final String... fieldNames) {
        return exclude(asList(fieldNames));
    }

    public static BasicBSONObject exclude(final List<String> fieldNames) {
        BasicBSONObject o = new BasicBSONObject();
        for(String n : fieldNames) o.put(n, 0);
        return o;
    }

    public static BasicBSONObject fields(final Bson... projections) {
        return fields(asList(projections));
    }

    public static BasicBSONObject fields(final List<? extends Bson> projections) {
        BasicBSONObject o = new BasicBSONObject();
        for(Bson b : projections) o.putAll((Map<String, Object>) b);
        return o;
    }

}
