package com.mongodb.client.model;

import com.mongodb.BasicDBObject;
import org.bson.conversions.Bson;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Updates {

    public static Bson combine(Bson... ops){
        ArrayList<Bson> l = new ArrayList<>(ops.length);
        Collections.addAll(l, ops);
        return new BasicDBObject("$combine", l);
    }

    public static Bson combine(List<Bson> ops){
        ArrayList<Bson> l = new ArrayList<>(ops.size());
        for(Bson x : ops) l.add(x);
        return new BasicDBObject("$combine", l);
    }

    public static Bson inc(final String fieldName, final Number number){
        return new BasicDBObject("$inc", new BasicDBObject(fieldName, number));
    }

    public static <TItem> Bson addToSet(final String fieldName, final TItem value) {
        return new BasicDBObject("$addToSet", new BasicDBObject(fieldName, value));
    }

    public static <TItem> Bson set(final String fieldName, final TItem value) {
        return new BasicDBObject("$set", new BasicDBObject(fieldName, value));
    }

    public static <TItem> Bson unset(final String fieldName) {
        return new BasicDBObject("$unset", fieldName);
    }

    public static Bson pull(final String fieldName) {
        return new BasicDBObject("$pull", fieldName);
    }

    public static <TItem> Bson pull(final String fieldName, final TItem value) {
        return new BasicDBObject("$pull", new BasicDBObject(fieldName, value));
    }

}
