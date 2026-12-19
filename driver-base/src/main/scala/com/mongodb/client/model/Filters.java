package com.mongodb.client.model;

import com.mongodb.BasicDBObject;
import groovy.lang.GString;
import org.bson.conversions.Bson;

import java.util.ArrayList;

import static java.util.Arrays.asList;

public class Filters {

    /** com.mongodb.client.Collection#emptyFilter(org.bson.conversions.Bson) */
    public static BasicDBObject empty() { return new BasicDBObject(); }

    public static BasicDBObject eq(String fieldName, Object value) {
        return new BasicDBObject(fieldName, value);
    }

    public static BasicDBObject neSql(String fieldName, Object value) {
        return new BasicDBObject(fieldName, new BasicDBObject("$ne", value));
    }

    public static BasicDBObject ne(String fieldName, Object value) {
        return not(eq(fieldName, value) );
    }

    public static BasicDBObject lt(String fieldName, Object value) {
        return new BasicDBObject(fieldName, new BasicDBObject("$lt", value));
    }

    public static BasicDBObject lte(String fieldName, Object value) {
        return new BasicDBObject(fieldName, new BasicDBObject("$lte", value));
    }

    public static BasicDBObject elemMatch(String fieldName, Object value) {
        return new BasicDBObject(fieldName, new BasicDBObject("$elemMatch", value));
    }

    public static BasicDBObject gt(String fieldName, Object value) {
        return new BasicDBObject(fieldName, new BasicDBObject("$gt", value));
    }

    public static BasicDBObject gte(String fieldName, Object value) {
        return new BasicDBObject(fieldName, new BasicDBObject("$gte", value));
    }

    public static BasicDBObject exists(String fieldName) {
        return exists(fieldName, true);
    }

    public static BasicDBObject exists(String fieldName, Object value) {
        return new BasicDBObject(fieldName, new BasicDBObject("$exists", value));
    }

    public static BasicDBObject size(String fieldName, Object value) {
        return new BasicDBObject(fieldName, new BasicDBObject("$size", value));
    }

    public static BasicDBObject not(final Bson filter) {
        return new BasicDBObject("$not", filter);
    }

    public static Bson in(String fieldName, Object... values) {
        return in(fieldName, asList(values));
    }

    public static BasicDBObject in(final String fieldName, Iterable<? extends Object> values) {
        ArrayList<Object> l = new ArrayList<>();
        for(Object x : values) l.add(x);
        if(l.isEmpty()){
            throw new IllegalArgumentException(fieldName+" in values are empty");
        }
        return new BasicDBObject(fieldName, new BasicDBObject("$in", values));
    }

    public static BasicDBObject nin(String fieldName, Object... values) {
        return nin(fieldName, asList(values));
    }

    public static BasicDBObject ninSql(final String fieldName, Iterable<? extends Object> values) {
        ArrayList<Object> l = new ArrayList<>();
        for(Object x : values) l.add(x);
        if(l.isEmpty()){
            throw new IllegalArgumentException(fieldName+" nin values are empty");
        }
        return new BasicDBObject(fieldName, new BasicDBObject("$nin", values));
    }

    public static BasicDBObject nin(final String fieldName, Iterable<? extends Object> values) {
        return not ( in ( fieldName, values));
    }

    public static BasicDBObject or(final Iterable<Bson> filters) {
        ArrayList<Bson> l = new ArrayList<>();
        for(Bson x : filters) if(x != null) l.add(x);
        return new BasicDBObject("$or", l);
    }

    public static BasicDBObject and(final Iterable<Bson> filters) {
        ArrayList<Bson> l = new ArrayList<>();
        for(Bson x : filters) if(x != null) l.add(x);
        return new BasicDBObject("$and", l);
    }

    public static BasicDBObject and(final Bson... filters) {
        return and(asList(filters));
    }

    public static BasicDBObject or(final Bson... filters) {
        return or(asList(filters));
    }

    public static BasicDBObject regex(String fieldName, String pattern) {
        return regex(fieldName, pattern, null);
    }

    public static BasicDBObject regex(String fieldName, String pattern, String options) {
        BasicDBObject r = new BasicDBObject("$regex", pattern);
        if(options != null){
            r.put("$options", options);
        }
        return new BasicDBObject(fieldName, r);
    }

    public static Bson expr(Object expression) {
        if(expression instanceof String) {
            return expr((String) expression, null);
        }
        if(expression instanceof GString) {
            return expr(expression.toString(), null);
        }
        return new BasicDBObject("$expr", expression);
    }

    /** @param value @see {@link com.gratex.bl.sql.JoinMode} */
    public static BasicDBObject expr(String expr, Object value) {
        return new BasicDBObject("$expr", new BasicDBObject(expr, value));
    }

}
