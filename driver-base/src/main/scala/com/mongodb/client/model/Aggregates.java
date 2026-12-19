package com.mongodb.client.model;

import org.bson.*;
import org.bson.codecs.configuration.CodecRegistry;
import org.bson.conversions.Bson;

import java.util.List;

import static java.util.Arrays.asList;

public class Aggregates {

    public static Bson lookup(String collection, String localField, String foreignField, String asField) {
        BsonDocument u = new BsonDocument(4);
        u.put("collection", new BsonString(collection));
        u.put("localField", new BsonString(localField));
        u.put("foreignField", new BsonString(foreignField));
        u.put("asField", new BsonString(asField));

        return new BsonDocument("$lookup", u);
    }

    public static Bson unwind(String s) {
        BsonDocument u = new BsonDocument();
        u.put("$unwind", new BsonString(s));
        return u;
    }

    public static Bson unwind(String s, UnwindOptions opts) {
        BsonDocument u = new BsonDocument(2);
        u.put("unwind", new BsonString(s));
        u.put("options", new AnyBson(opts));

        return new BsonDocument("$unwind", u);
    }

    public static Bson group(Object id, final BsonField... fieldAccumulators) {
        return group(id, asList(fieldAccumulators));
    }

    public static Bson group(Object id, final List<BsonField> fieldAccumulators) {
        BsonDocument o = new BsonDocument(1+fieldAccumulators.size());
        o.put("_id", new AnyBson(id));
        for(BsonField f : fieldAccumulators){
            o.put(f.getName(), new AnyBson( f.getValue()) );
        }
        return new BsonDocument("$group", o);
    }

    public static Bson replaceRoot(String path) {
        return new BsonDocument("$replaceRoot", new BsonString(path));
    }

    public static Bson match(Bson innerQuery) {
        return new BsonDocument("$match",  innerQuery instanceof BsonValue ? (BsonValue)innerQuery :  new AnyBson(innerQuery));
    }

    public static Bson addFields(Field field) {
        return new BsonDocument("$addFields",  new AnyBson(field));
    }

    public static Bson sort(Bson p) {
        return new BsonDocument("$sort", p instanceof BsonValue ? (BsonValue)p : new AnyBson(p));
    }

    public static Bson project(Bson p) {
        return new BsonDocument("$project",  p instanceof BsonValue ? (BsonValue)p :  new AnyBson(p));
    }

    public static Bson skip(int p) {
        return new BsonDocument("$skip", new BsonInt32(p));
    }

    public static Bson limit(int p) {
        return new BsonDocument("$limit", new BsonInt32(p));
    }

    public static Bson count() {
        return new BsonDocument("$count", new BsonBoolean(true));
    }

    public static class SimplePipelineStage implements Bson {

        @Override
        public <TDocument> BsonDocument toBsonDocument(Class<TDocument> tDocumentClass, CodecRegistry codecRegistry) {
            return new BsonDocument();
        }
    }
}
