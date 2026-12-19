package com.mongodb.client.model;

import org.bson.Document;
import org.bson.conversions.Bson;

public class Indexes {

    public static Bson ascending(String... fieldNames) {
        Document d = new Document();
        for (String f : fieldNames)
            d.put(f, 1);
        return d;
    }

}
