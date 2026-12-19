package com.gratex.bl.cache;

import com.gratex.bl.boot.cache.LoadingCache;
import com.gratex.bl.cache.filters.SearchFilter;
import com.gratex.bl.interfaces.cache.EnumCachePartialProvider;
import com.gratex.bl.utils.Pair;

import java.util.List;

public class LoadingEnumCache <T> extends BaseLoadingEnumCache<T>{

    final LoadingCache<T> cache;
    final EnumCachePartialProvider<T> provider;

    public LoadingEnumCache(LoadingCache<T> cache, EnumCache enumCache, String name, SearchFilter<T> filter, EnumCachePartialProvider<T> prov) {
        super(cache, enumCache, name, filter);
        this.cache = cache;
        this.provider = prov;
    }

    @Override
    public T lookupFirst(String index, Object value) {
        List l = cache.indexes().get(index, value);
        if(l != null && !l.isEmpty()){
            String code = (String) l.get(0);
            return get(code);
        }else{
            long start = System.currentTimeMillis();
            Pair<String, T> t = provider.load(index, value);
            cache.dataCacheStats().addLoadTime(System.currentTimeMillis() - start);
            if(t != null){
                cache.put(t.left(), t.right());
            }
            return t.right();
        }
    }

    @Override
    public Object stats() {
        return cache.dataCacheStats().stats();
    }
}
