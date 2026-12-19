package com.gratex.bl.cache.filters;

import com.gratex.bl.interfaces.cache.EnumCacheProvider;
import com.gratex.bl.interfaces.cache.EnumSearchMode;

import java.util.EnumSet;
import java.util.function.Predicate;

public class SearchFilter<T> {

    final EnumCacheProvider<T> enumCacheProvider;

    public SearchFilter(EnumCacheProvider<T> enumCacheProvider) {
        this.enumCacheProvider = enumCacheProvider;

    }

    public Predicate<T> get(){
        return enumCacheProvider::isValid;
    }

    public Predicate<T> get(EnumSet<EnumSearchMode> options){
        return t1 -> {
            if(options.contains(EnumSearchMode.Past)){
                return true;
            }
            return enumCacheProvider.isValid(t1);
        };
    }

}
