package com.gratex.bl.database;

import java.util.List;
import java.util.Map;

public abstract class AggregateBson {

    /** lookup(userRef,eq(name,abc),sort(name)) */
    public static class BsonLookup {
        public final String name;
        public final Map<String, Object> query;
        public final Map<String, Object> sort;
        public final List<String> select;

        public BsonLookup(String name, Map<String, Object> query, Map<String, Object> sort, List<String> select) {
            this.name = name;
            this.query = query;
            this.sort = sort;
            this.select = select;
        }

    }

    public final Map<String, Object> query;
    public final Map<String, Object> sort;
    public final Map<String, Object> select;

    public final int skip;
    public final int limit;

    public final List<BsonLookup> lookups;

    public AggregateBson(Map<String, Object> query, Map<String, Object> sort, Map<String, Object> select, int skip, int limit, List<BsonLookup> lookups) {
        this.query = query;
        this.sort = sort;
        this.select = select;
        this.skip = skip;
        this.limit = limit;
        this.lookups = lookups;
    }


    public static class BsonOut{
        public final String collection;
        public final String foreignField;

        /** remote repo  */
        public final PathInfo pathInfo;

        public BsonOut(String collection, String foreignField, PathInfo pathInfo) {
            this.collection = collection;
            this.foreignField = foreignField;
            this.pathInfo = pathInfo;
        }
    }

    public abstract BsonOut info(String field);

}
