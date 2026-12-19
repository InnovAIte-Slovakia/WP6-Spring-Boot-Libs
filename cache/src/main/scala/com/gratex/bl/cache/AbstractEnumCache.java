package com.gratex.bl.cache;

import com.gratex.bl.cache.filters.SearchFilter;

public abstract class AbstractEnumCache<T> implements BaseLoadingCache<T> {

    protected final SearchFilter<T> filter;

    protected final EnumCache enumCache;
    protected final String name;

    public AbstractEnumCache(EnumCache enumCache, String name, SearchFilter<T> filter) {
        this.enumCache = enumCache;
        this.name = name;
        this.filter = filter;
    }

    @Override
    public SearchFilter<T> searchFilter() {
        return filter;
    }

    @Override
    public void release(){
        enumCache.release(name);
    }

    @Override
    public void release(Object code) {
        enumCache.release(name, code);
    }

    public abstract Object stats();

}
