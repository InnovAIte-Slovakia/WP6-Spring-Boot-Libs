package com.gratex.bl.cache;

import com.gratex.bl.interfaces.cache.EnumSearchMode;
import com.gratex.bl.interfaces.cache.TraversableTypedEnumCache;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

public interface BaseTraversableCache<T> extends TraversableTypedEnumCache<T>, BaseLoadingCache<T> {

    @Override
    default List<T> find(final Predicate<? super T> cond) {
        List<T> res = new ArrayList<>();
        Predicate<T> tst = searchFilter().get();
        forEach(v -> {
            if(tst.test(v) && cond.test(v) ) res.add(v);
        });
        return res;
    }

    @Override
    default List<T> find(EnumSet<EnumSearchMode> options, Predicate<? super T> cond) {
        List<T> res = new ArrayList<>();
        Predicate<T> tst = searchFilter().get(options);
        forEach(v -> {
            if(tst.test(v) && cond.test(v) ) res.add(v);
        });
        return res;
    }

    @Override
    default void find(Predicate<? super T> cond, Consumer<? super T> block) {
        Predicate<T> tst = searchFilter().get();
        forEach(v -> {
            if(tst.test(v) && cond.test(v) ) block.accept(v);
        });
    }

    @Override
    default void find(EnumSet<EnumSearchMode> options, Predicate<? super T> cond, Consumer<? super T> block) {
        Predicate<T> tst = searchFilter().get(options);
        forEach(v -> {
            if(tst.test(v) && cond.test(v) ) block.accept(v);
        });
    }
}
