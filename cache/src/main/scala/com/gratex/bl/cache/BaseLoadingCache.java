package com.gratex.bl.cache;

import com.gratex.bl.cache.filters.SearchFilter;
import com.gratex.bl.interfaces.cache.EnumSearchMode;
import com.gratex.bl.interfaces.cache.TaggedEntity;
import com.gratex.bl.interfaces.cache.TypedEnumCache;
import org.springframework.util.Assert;

import java.util.EnumSet;
import java.util.Set;

public interface BaseLoadingCache<T> extends TypedEnumCache<T>{

    T doGet(Object code);
    TaggedEntity<T> doGetTag(Object code);

    SearchFilter<T> searchFilter();

    void clear();
    
    void clear(Object code);

    default void checkCode(Object code){
        Assert.notNull(code, "code is null");
    }

    default void checkCode(Set<Object> codes){
        Assert.notNull(codes, "codes is null");
        for(Object k : codes) checkCode(k);
    }

    @Override
    default T get(Object code) {
        checkCode(code);
        T v = doGet(code);
        if(! searchFilter().get().test(v) ) return null;
        return v;
    }

    @Override
    default TaggedEntity<T> getWithTag(Object code) {
        checkCode(code);
        TaggedEntity<T> v = doGetTag(code);
        if(! searchFilter().get().test(v.getEntity()) ) return null;
        return v;
    }

    @Override
    default T get(EnumSet<EnumSearchMode> options, Object code) {
        checkCode(code);
        T v = doGet(code);
        if(! searchFilter().get(options).test(v) ) return null;
        return v;
    }

    @Override
    default TaggedEntity<T> getWithTag(EnumSet<EnumSearchMode> options, Object code) {
        checkCode(code);
        TaggedEntity<T> v = doGetTag(code);
        if(! searchFilter().get(options).test(v.getEntity()) ) return null;
        return v;
    }
}
