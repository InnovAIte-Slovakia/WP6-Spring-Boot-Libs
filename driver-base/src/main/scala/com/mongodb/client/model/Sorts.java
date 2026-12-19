package com.mongodb.client.model;

import com.mongodb.BasicDBObject;
import org.bson.conversions.Bson;
import org.bson.types.BasicBSONList;

import java.util.List;

import static java.util.Arrays.asList;

public class Sorts {

    public static BasicBSONList ascending(final String... fieldNames) {
        return ascending(asList(fieldNames));
    }

    public static BasicBSONList ascending(final List<String> fieldNames) {
        // AssertnotNull("fieldNames", fieldNames);
        BasicBSONList order = new BasicBSONList(fieldNames.size());
        for(String s : fieldNames) order.add(new BasicDBObject(s, 1));
        return order;
    }

    public static BasicBSONList descending(final String... fieldNames) {
        return descending(asList(fieldNames));
    }

    public static BasicBSONList descending(final List<String> fieldNames) {
//        notNull("fieldNames", fieldNames);
        BasicBSONList order = new BasicBSONList(fieldNames.size());
        for(String s : fieldNames) order.add(new BasicDBObject(s, -1));
        return order;
    }

    public static BasicBSONList orderBy(final Bson... sorts) {
        return orderBy(asList(sorts));
    }

    private static void orderBy(BasicBSONList l, List<Bson> sorts) {
        for(Bson b : sorts){
            if(b instanceof List) orderBy(l, (List)b);
            else l.add(b);
        }
    }

    public static BasicBSONList orderBy(final List<Bson> sorts) {
        BasicBSONList order = new BasicBSONList(sorts.size());
        orderBy(order, sorts);
        return order;
    }

}
