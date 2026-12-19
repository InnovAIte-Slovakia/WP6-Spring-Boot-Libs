package com.gratex.bl.cache;

import com.gratex.bl.boot.cache.ItemCache;
import com.gratex.bl.cache.filters.SearchFilter;
import com.gratex.bl.interfaces.cache.EnumSearchMode;
import com.gratex.bl.interfaces.cache.TaggedEntity;
import scala.Option;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

abstract class BaseLoadingEnumCache <T> extends AbstractEnumCache<T> implements BaseLoadingCache<T> {

    protected final ItemCache<T> cache;

    public BaseLoadingEnumCache(ItemCache<T> cache, EnumCache enumCache, String name, SearchFilter<T> filter) {
        super(enumCache, name, filter);
        this.cache = cache;
    }

    @Override
    public T find(Object code) {
        checkCode(code);

        Option<T> o = cache.get(code);
        if(o.isDefined()) return o.get();
        else return null;
    }

    @Override
    public T find(EnumSet<EnumSearchMode> options, Object code) {
        checkCode(code);

        Option<T> o = cache.get(code);
        if(o.isDefined()){
            T v = o.get();
            return searchFilter().get(options).test(v) ? v : null;
        }
        else return null;
    }

    @Override
    public TaggedEntity<T> findWithTag(Object code) {
        checkCode(code);

        Option<TaggedEntity<T>> o = cache.getWithTag(code);
        if(o.isDefined()) return o.get();
        else return null;
    }

    @Override
    public T doGet(Object code) {
        return cache.apply(code);
    }

    @Override
    public TaggedEntity<T> doGetTag(Object code) {
        return cache.tagged(code);
    }

    @Override
    public Map<Object, T> get(Set<Object> codes) {
        checkCode(codes);
        return cache.apply(codes);
    }

    @Override
    public Map<Object, T> get(EnumSet<EnumSearchMode> options, Set<Object> codes) {
        Map<Object, T> m = get(codes);
        Predicate<T> tst = searchFilter().get(options);
        Map<Object, T> r = new HashMap<>(m.size());
        for (Map.Entry<Object, T> e : m.entrySet()){
            T t = e.getValue();
            if(t != null && tst.test(t)) r.put(e.getKey(), t);
        }
        return r;
    }

    @Override
    public void clear(Object code) {
        cache.clear(code);
    }

    public void clear() {
        cache.clear();
    }

}
