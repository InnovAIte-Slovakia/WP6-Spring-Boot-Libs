package com.gratex.bl.utils.filters;

import com.gratex.bl.boot.utils.filter.BsonFilter;
import com.gratex.bl.boot.utils.filter.BsonToRql;
import com.gratex.bl.boot.utils.filter.PredicateSupport;
import com.gratex.bl.interfaces.persistence.CoreClientFactory;
import com.gratex.bl.object.MapExt;
import com.gratex.rqlAntlr.xpath.XEq;
import com.gratex.rqlAntlr.xpath.XNode;
import com.mongodb.BasicDBObject;
import org.bson.*;
import org.bson.conversions.Bson;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

@Component
public class BsonPredicate implements InitializingBean, ApplicationContextAware {

//    @Autowired
    
    final static PredicateSupport predicateSupport = new PredicateSupport();

    static volatile BsonPredicate bsonPredicate;

    public static BsonPredicate getBsonPredicate() {
        return bsonPredicate;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        bsonPredicate = this;
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        predicateSupport.setApplicationContext(applicationContext);
    }

    private static Object unfold(Object o){
        if(o instanceof BsonBoolean){
            return ((BsonBoolean)o).getValue();
        }else if(o instanceof BsonInt32){
            return ((BsonInt32)o).getValue();
        }else if(o instanceof BsonInt64){
            return ((BsonInt64)o).getValue();
        }else if(o instanceof BsonDecimal128){
            return ((BsonDecimal128)o).getValue().bigDecimalValue();
        }else if(o instanceof BsonString){
            return ((BsonString)o).getValue();
        }else if(o instanceof BsonDateTime){
            long bt = ((BsonDateTime)o).getValue();
            return LocalDateTime.ofInstant(new java.util.Date(bt).toInstant(), ZoneId.of("UTC").normalized() );
        }else if(o instanceof List){
            List<Object> x = (List)o;
            List l = new ArrayList(x.size());
            for(Object t : x) l.add(unfold(t));
            return l;
        }else if(o instanceof Map){
            Map<String, Object> x = (Map)o;
            Map m = new LinkedHashMap(x.size());
            for(Map.Entry e : x.entrySet()){
                m.put(e.getKey(), unfold(e.getValue()) );
            }
            return m;
        }

        return o;
    }

    @Autowired(required = false)
    CoreClientFactory provider;

    public Object unEscape(Object bson){
        if(bson == null) return null;

        if(!(bson instanceof Map)){
            if(provider == null)
                throw new IllegalStateException("should not happen");
            bson = ((Bson)bson).toBsonDocument(BasicDBObject.class, provider.getCodecRegistry());
            return unfold(bson);
        }
        return bson;
    }

    public FilterCnd createFilter(Object bson){
        bson = unEscape(bson);

        String f = null;
        String v = null;
        XNode node = BsonFilter.apply((Map)bson);
        if(node instanceof XEq eq){
            if(eq.getValue() instanceof String) {
                f = eq.getField();
                v = (String) eq.getValue();
            }
        }

        Predicate<Object> p = o -> node.apply(o) != null;
        return new FilterCnd(f, v, p);
    }

    public Predicate<MapExt> create(Object bson){
        bson = unEscape(bson);

        XNode node = BsonFilter.apply((Map)bson);
        return (MapExt o )-> node.apply(o) != null;
    }

    public String createRql(Object bson){
        if(!(bson instanceof Map)){
            if(provider == null)
                throw new IllegalStateException("should not happen");
            bson = ((Bson)bson).toBsonDocument(BasicDBObject.class, provider.getCodecRegistry());
            bson = unfold(bson);
        }

        return BsonToRql.apply((Map)bson);
    }
}
