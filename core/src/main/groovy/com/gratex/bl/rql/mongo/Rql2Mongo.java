package com.gratex.bl.rql.mongo;

import com.gratex.bl.database.AggregateBson;
import com.gratex.bl.database.IsSql;
import com.gratex.bl.dsl.DslObject;
import com.gratex.bl.rql.Range;
import com.gratex.bl.rql.RqlRequest;
import com.gratex.bl.utils.Traversable;
import com.gratex.rqlAntlr.RqlException;
import com.gratex.rqlAntlr.model.ITraverse;
import com.gratex.rqlAntlr.mongo.FilterHandler;
import com.gratex.rqlAntlr.mongo.Lookup;
import com.gratex.rqlAntlr.mongo.MongoBuilder;
import com.mongodb.client.model.*;
import org.bson.BsonDocument;
import org.bson.BsonValue;
import org.bson.Document;
import org.bson.codecs.configuration.CodecRegistry;
import org.bson.conversions.Bson;
import org.springframework.util.Assert;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

//import com.mongodb.BasicDBObject;
//import com.mongodb.DBObject;

public class Rql2Mongo{

    private final Bson filter;
    private final Document projection;
 //   private List<String> lookupProjection = null;
    private final Bson sort;
    private Bson lookupSort = null;
    private List<Bson> lookupFilters = null;
    private final int skip;
    private final int limit;
    private final boolean range;
    private final List<Lookup> lookups;

    public Bson getFilter() {
        return filter;
    }

    public Document getProjection() {
        return projection;
    }

/*
    public List<String> getLookupProjection() {
        return lookupProjection;
    }
*/

    public Bson getSort() {
        return sort;
    }

    public Bson getLookupSort() {
        return lookupSort;
    }

    public List<Bson> getLookupFilters() {
        return lookupFilters;
    }

    public int getSkip() {
        return skip;
    }

    public int getLimit(int maxLimit) {
        if(limit <= 0 && range){
            return 0;
        }
        return limit <= 0 ? maxLimit : limit;
    }

    public List<Lookup> getLookups(){
        return lookups;
    }

    public Rql2Mongo(Document filter, Document projection, Document sort, int skip, int limit, boolean range, List<Lookup> lookups, boolean count, boolean one, boolean first, boolean distinct, boolean distinctSelect, boolean hasCount) {
        this.filter = filter;
        this.projection = projection;
        this.range = range;
        this.sort = sort;
        this.skip = skip;
        this.limit = limit;
        this.lookups = lookups;
        this.count = count;
        this.one = one;
        this.first = first;
        this.distinct = distinct;
        this.distinctSelect = distinctSelect;
        this.hasCount = hasCount;
    }

    public static Rql2Mongo call(RqlRequest req){
        return call(req.getTraverse(), req, null);
    }

    public static Rql2Mongo call(ITraverse rql){
        return call(rql, null, null);
    }

    public static Rql2Mongo call(ITraverse rql, RqlRequest req){
        return call(rql, req, null);
    }

    /** {@link FilterHandler unApply(com.gratex.rqlAntlr.mongo.conf.TypeInfo, String)} */
    public static Rql2Mongo call(ITraverse rql, RqlRequest req, FilterHandler fh){
        MongoBuilder b = new MongoBuilder(fh);
        Document query;
        try {
            query = rql == null ? null : (Document) b.traverse(rql);
        } catch (Exception ex ) {
            throw new RqlException("Error while parsing rql" , ex).httpStatus(400).errorCode("parseError");
        }

        Document select = b.getSelect();
        Document sort = b.getSort();

        List<Lookup> lkps = b.getLookup();
        if(lkps == null) lkps = Collections.emptyList();
        else lkps = Collections.unmodifiableList(lkps);

        if(query == null || query.isEmpty()) query = null;
        if(select == null || select.isEmpty()) select = null;
        if(sort == null || sort.isEmpty()) sort = null;

        Range r = req == null ? null : req.getRange();
        boolean range = req != null && req.request() != null && req.request().getHeader("Range") != null;

        int l = r == null ? -1 : r.lim(b.getLimit());
        int o = r == null ? -1 : r.off(b.getOffset());

        return new Rql2Mongo(
            query == null ? null : new Document(query),
            select == null ? null : new Document(select),
            sort == null ? null : new Document(sort),
            o, l, range, lkps, b.isCount(), b.isOne(), b.isFirst(), b.isDistinct(), b.isDistinctSelect(), req != null && req.hasCount()
        );
    }

    private final boolean hasCount;
    public boolean hasCount(){
        return hasCount;
    }

    private final boolean one;
    public boolean isOne() {
        return one;
    }

    private final boolean first;
    public boolean isFirst() {
        return first;
    }

    private final boolean distinct;
    public String distinct() {
        if(distinct){
            String field = null;
            for(String k : projection.keySet()){
                field = k;
                break;
            }
            return field;
        }
        return null;
    }

    private final boolean distinctSelect;
    public boolean isDistinctSelect() {
        return distinctSelect;
    }

    private final boolean count;
    public boolean isCount(){
        return count;
    }

    public Object firstOne(Traversable<?> i){
        if(first) {
            AtomicBoolean atomicBoolean = new AtomicBoolean(false);
            AtomicReference<Object> atomicReference = new AtomicReference<>(null);

            i.forEach(new Consumer<Object>() {
                @Override
                public void accept(Object o) {
                    boolean exists = atomicBoolean.get();
                    if (one && exists) throw new RqlException("One record is expected").errorCode("resultError");

                    atomicBoolean.set(true);
                    if(!exists){
                        atomicReference.set(o);
                    }
                }
            });

            if (one && !atomicBoolean.get()) throw new RqlException("One record is expected").errorCode("resultError");

            return atomicReference.get();

        }
        return i;
    }

    public boolean isAggregate() {
        return lookups != null && !lookups.isEmpty();
    }

    /** lookup(userRef,eq(userRef.name,abc),sort(name)) */
    public List<Bson> lookup(DslObject model, LookupSupport lookupFn, List<Bson> stages, CodecRegistry registry) {
        BsonDocument tst = new BsonDocument();
        if(tst instanceof IsSql){
            List<Bson> l = new ArrayList<>(1);
            IsSql is = tst;

            List<AggregateBson.BsonLookup> bsonLookups = new ArrayList<>(lookups.size());

            for(Lookup lookup : lookups){
                bsonLookups.add(new AggregateBson.BsonLookup(lookup.getName(),
                        lookup.getQuery(),
                        lookup.getSort(),
                                                             lookup.getSelect() ));
            }

            AggregateBson ab = new AggregateBson(
                    (Map)filter,
                    (Map)sort,
                    projection,
                    skip, limit,
                    bsonLookups ){

                @Override
                public BsonOut info(String field) {

                    LookupIn li = null;
                    for(Lookup l : Rql2Mongo.this.lookups){
                        if(l.getName().equals(field)){
                            li = new LookupIn(field, model, l.getQuery(), l.getSort(), l.getSelect());
                            break;
                        }
                    }

                    if(li == null){
                        throw new RqlException("lookup not found for "+field).errorCode("argumentError");
                    }

                    LookupOut out = lookupFn.lookup(li);
                    return new BsonOut(out.getCollectionName(), out.getEntityIdField(), out.getPathInfo());
                }
            };

            is.aggregateBson(ab);
            l.add(tst);
            return l;
        }

        ArrayList<Bson> aggregate = new ArrayList<>();
        List<BsonDocument> stagesToTest = null;

        List<String> currentProj = new ArrayList<>();
        if ( projection != null) {
            //prepare projections
            for (String field : projection.keySet()) {
                boolean isGlobal = true;
                for (Lookup lookup : lookups) {
                    if (field.startsWith(lookup.getName())) {
                        lookup.getSelect().add(field);
                        isGlobal = false;
                        break;
                    }
                }
                if (isGlobal) {
                    String adjustedField = lookupFn.modelPath(model, field);
                    currentProj.add(adjustedField);
                }
            }
            for (Lookup lookup : lookups) {
                currentProj.add(lookup.getName());
            }
        }

        for(Lookup lookup : lookups){
            LookupOut lookupOut = lookupFn.lookup(new LookupIn(lookup.getName(), model, lookup.getQuery(), lookup.getSort(), lookup.getSelect()));

            String localField = lookup.getName();
            if(lookupOut.getCollectionName() != null) {

                String collection = lookupOut.getCollectionName();
                String foreignField = lookupOut.getEntityIdField();

                boolean injectLookup = true;

                if (stages != null) {
                    if (stagesToTest == null) {
                        stagesToTest = new ArrayList<>();
                        for (Bson stage : stages) {
                            stagesToTest.add(stage.toBsonDocument(BsonDocument.class, registry));
                        }
                    }

                    for ( BsonDocument stageDoc : stagesToTest ) {
                        BsonValue lookupStage = stageDoc.get("$lookup");
                        if ( lookupStage != null ) {
                            BsonDocument lookupDoc = lookupStage.asDocument();
                            BsonValue localFieldVal = lookupDoc.get("localField");
                            if ( localFieldVal != null && localField.equals(localFieldVal.asString().getValue()) ) {
                                injectLookup = false;
                            }
                        }

                    }
                }

                Document sorted = lookup.getSort();
                if (sorted != null) {
                    Assert.isNull(this.sort, "Sort in lookup cannot be combined with main sort, lookup field :" + localField);
                    Assert.isNull(this.lookupSort, "Multiple sort in lookup is not supported, lookup field :" + localField);
                    Document objQuery = (Document) addName(localField, sorted);
                    lookupSort = new Document( objQuery );
                }

                if (injectLookup && (lookupOut.getEntityIds() == null || sorted != null )) {
                    aggregate.add(Aggregates.lookup(collection, localField, foreignField, localField));
                    if (projection != null) {
                        currentProj.remove(lookup.getName());
                        currentProj.addAll(lookup.getSelect());
                        Document projection = new Document();
                        projection.put( "$project" ,Projections.include(currentProj));
                        aggregate.add(projection);

                    }
                    UnwindOptions unwindOptions = new UnwindOptions();
                    unwindOptions.preserveNullAndEmptyArrays(true);
                    aggregate.add(Aggregates.unwind("$" + localField, unwindOptions));
                }

                if (lookupOut.getEntityIds() == null && lookup.getQuery() != null ) {
                    Document objQuery = (Document)addName(localField, lookup.getQuery() );
                    Bson innerQuery = new Document( objQuery );
                    aggregate.add(Aggregates.match( innerQuery));
                }

            }

            if ( lookupOut.getEntityIds() != null ){
                if ( lookupFilters == null )
                    lookupFilters = new ArrayList<>();

                lookupFilters.add( Filters.in( lookup.getName() , lookupOut.getEntityIds() ));

                if ( lookupOut.getSwitchExpression() != null)
                    aggregate.add ( Aggregates.addFields( new Field(localField , lookupOut.getSwitchExpression() )) );
            }
        }

        return aggregate;
    }

    private Object addName(String nm, Object o){
        if(o instanceof List ll){
            List l = new ArrayList();
            for(Object x : ll) l.add(addName(nm, x));
            return l;
        }else if(o instanceof Map){
            Map<Object, Object> m = (Map)o;
            Document hm = new Document();
            for(Map.Entry e : m.entrySet()){
                String k = e.getKey().toString();
                Object v = e.getValue();

                if(k.startsWith("$")) hm.put(k, addName(nm, v));
                else hm.put(nm+"."+k, addName(nm, v));
            }
            return hm;
        }
        return o;
    }

}
