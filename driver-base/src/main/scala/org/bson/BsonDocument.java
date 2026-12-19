package org.bson;

import com.gratex.bl.database.AggregateBson;
import com.gratex.bl.database.IsSql;
import groovy.json.JsonOutput;
import org.bson.codecs.configuration.CodecRegistry;
import org.bson.conversions.Bson;
import org.bson.json.JsonWriterSettings;

import java.util.*;

public class BsonDocument extends LinkedHashMap<String, BsonValue> implements BsonValue, Bson, IsSql {

    public BsonDocument(int initialCapacity, float loadFactor) {
        super(initialCapacity, loadFactor);
    }

    public BsonDocument(int initialCapacity) {
        super(initialCapacity);
    }

    public BsonDocument(String k, BsonValue v ){
        super(1);
        put(k, v);
    }

    public BsonDocument() {
    }

    public BsonDocument(Map<? extends String, BsonValue> m) {
        super(m);
    }

    public BsonDocument(int initialCapacity, float loadFactor, boolean accessOrder) {
        super(initialCapacity, loadFactor, accessOrder);
    }

    private static Object process(Object x){
        if(x instanceof Collection c){
            List l = new ArrayList(c.size());
            for(Object z : c) l.add(process(z));
            return l;
        }else if(x instanceof Map){
            Map<String, Object> m = (Map)x;
            LinkedHashMap n = new LinkedHashMap(m.size());
            for(Map.Entry<String, Object> e : m.entrySet()) n.put(e.getKey(), process(e.getValue()));
            return n;
        }
        return x.toString();
    }

    public String toJson(){
        //return this.toString();
        //StackOverflow
        return JsonOutput.toJson(process(this));
    }

    public String toJson(JsonWriterSettings w){
        return toJson();
    }

    @Override
    public BsonDocument asDocument() {
        return this;
    }

    @Override
    public <TDocument> BsonDocument toBsonDocument(Class<TDocument> tDocumentClass, CodecRegistry codecRegistry) {
        return this;
    }

    AggregateBson aggregateBson;

    @Override
    public AggregateBson aggregateBson() {
        return aggregateBson;
    }

    @Override
    public void aggregateBson(AggregateBson b) {
        aggregateBson = b;
    }

}
