package com.gratex.bl.cache;


import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

@Lazy
@Component
public class ExpireCache {

    private static class DurationValue{
        long created;
        long duration;

        Object value;

        boolean isExpired(){
            long t = System.currentTimeMillis();
            return t > created + duration;
        }
    }

    private final Map<String, DurationValue> cache = new HashMap<>(1);

    public <T> T get(String key, Duration duration, Supplier<T> supplier){
        DurationValue v;

        synchronized (cache){
            v = cache.get(key);
            if(v == null){
                v = new DurationValue();
                cache.put(key, v);
            }
        }

        T val;

        synchronized (v){
            if(v.value == null || v.isExpired()){
                v.created = System.currentTimeMillis();
                v.duration = duration.toMillis();
                v.value = supplier.get();
            }

            val = (T)v.value;
        }

        return val;
    }

}
