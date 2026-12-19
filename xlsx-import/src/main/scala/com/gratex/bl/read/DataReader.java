package com.gratex.bl.read;

import com.gratex.bl.utils.Traversable;

import java.io.Closeable;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;

public interface DataReader extends Traversable<Map<String, Object>>, Closeable {

    Map<String, Object> findFirst(Predicate<? super Map<String, Object>> p);

    @Override
    default void forEach(Consumer<? super Map<String, Object>> block) {
        findFirst(new Predicate<Map<String, Object>>() {
            @Override
            public boolean test(Map<String, Object> stringObjectMap) {
                block.accept(stringObjectMap);
                return false;
            }
        });
    }
}
