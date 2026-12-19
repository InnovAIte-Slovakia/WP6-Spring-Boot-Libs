package com.gratex.bl.cache;

import com.gratex.bl.boot.cache.TraversableCache;
import com.gratex.bl.cache.filters.SearchFilter;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class TraversableEnumCache<T> extends BaseLoadingEnumCache<T> implements BaseTraversableCache<T> {

    final TraversableCache<T> cache;

    public TraversableEnumCache(TraversableCache<T> cache, EnumCache enumCache, String name, SearchFilter<T> filter) {
        super(cache, enumCache, name, filter);
        this.cache = cache;
    }

    @Override
    public String tag() {
        return cache.tag();
    }

    @Override
    public void forEach(final Consumer<? super T> block) {
        cache.forEach(block);
    }

    @Override
    public T lookupFirst(String index, Object value) {
        List<T> l = lookup(index, value);
        if(l == null || l.isEmpty()) return null;
        return l.get(0);
    }

    @Override
    public List<T> lookup(String index, Object value) {
        cache.doLoadKeys();
        List l =  cache.indexes().get(index, value);
        if(l != null){
            ArrayList r = new ArrayList(l.size());
            for(Object k : l){
                r.add(doGet(k));
            }
            return r;
        }
        return null;
    }

    @Override
    public Object stats() {
        return cache.dataCacheStats().stats();
    }
}
