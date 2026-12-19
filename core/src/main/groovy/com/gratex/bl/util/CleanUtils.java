package com.gratex.bl.util;

import groovy.lang.Closure;

import java.util.*;

public class CleanUtils {

    public static Object removeClosure(Object o){
        if(o instanceof Closure) return null;

        if(o instanceof Map){
            Map<Object, Object> m = (Map)o;
            Map n = new HashMap(m.size());
            for(Map.Entry<Object, Object> e : m.entrySet()){
                Object v = removeClosure(e.getValue());
                if(v != null) n.put(e.getKey(), v);
            }
            if(n.isEmpty()) return null;
            return n;
        }else if(o instanceof List l){
            List n = new ArrayList(l.size());
            for(Object i : l){
                Object v = removeClosure(i);
                if(v != null) n.add(v);
            }
            if(n.isEmpty()) return null;
            return n;
        }else if(o instanceof Set l){
            Set n = new HashSet(l.size());
            for(Object i : l){
                Object v = removeClosure(i);
                if(v != null) n.add(v);
            }
            if(n.isEmpty()) return null;
            return n;
        }else{
            return o;
        }
    }

}
