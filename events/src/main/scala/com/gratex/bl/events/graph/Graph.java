package com.gratex.bl.events.graph;

import com.gratex.bl.utils.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class Graph implements InitializingBean {
    public static final Logger LOGGER = LoggerFactory.getLogger(Graph.class);

    static volatile Graph INSTANCE;

    public Graph() {
        INSTANCE = this;
    }

    @Autowired(required = false)
    Map<String, IStage> stages;

    @Value("${application.debug.events.graph:false}")
    private boolean trace;

    @Override
    public void afterPropertiesSet() throws Exception {
        doTrace = trace;
        impl = new Stages();
    }

    Stages impl;

    static <T> IStage<T> convert(Object v){
        IStage x = null;
        if(v instanceof String){
            x = INSTANCE.stages.get(v.toString());
            if(x == null){
                throw new IllegalArgumentException("not found "+v);
            }
        }else if(v instanceof Class<?> t){
            for(IStage s : INSTANCE.stages.values()){
                if(s.getClass().equals(t)){
                    x = s;
                }
            }
            if(x == null){
                throw new IllegalArgumentException("not found "+v);
            }
        }else if(v instanceof IStage){
            x = (IStage)v;
        }else{
            throw new IllegalArgumentException("unhandled "+v);
        }
        return x;
    }

    static <T> Map<String, IStage<T>> remap(Map<String, ?> m){
        Map<String, IStage<T>> n = new LinkedHashMap<>(m.size());
        for(Map.Entry<String, Object> e : ((Map<String, Object>)m).entrySet()){
            n.put(e.getKey(), convert(e.getValue()));
        }
        return n;
    }

    static <T> Map<String, IStage<T>> remap(List<?> m){
        Map<String, IStage<T>> n = new LinkedHashMap<>(m.size());
        int i = 0;
        for(Object v : m){
            n.put(Integer.toString(i), convert(v));
            i++;
        }
        return n;
    }

    public static <T> GraphStage<T> sequential(Map<String, ?> args){
        Assert.notNull(args, "argument can't be null");
        GraphStage<T> g = INSTANCE.impl.sequential(remap(args));
        track(g);
        return g;
    }

    public static  <T> GraphStage<T> parallel(Map<String, ?> args){
        Assert.notNull(args, "argument can't be null");
        GraphStage<T> g = INSTANCE.impl.parallel(remap(args));
        track(g);
        return g;
    }

    public static <T> GraphStage<T> sequential(List<?> args){
        Assert.notNull(args, "argument can't be null");
        GraphStage<T> g = INSTANCE.impl.sequential(remap(args));
        track(g);
        return g;
    }

    public static <T> GraphStage<T> parallel(List<?> args){
        Assert.notNull(args, "argument can't be null");
        GraphStage<T> g = INSTANCE.impl.parallel(remap(args));
        track(g);
        return g;
    }

    private static volatile boolean doTrace;

    private static final List<GraphStage<?>> running = new ArrayList<>(0);

    public static List<GraphStage<?>> running(){
        synchronized (running) {
            return new ArrayList<>(running);
        }
    }

    private static void track(GraphStage<?> g){
        if(doTrace) {
            synchronized (running) {
                running.add(g);
                g.whenComplete((unused, throwable) -> {
                    synchronized (running) {
                        running.remove(g);
                    }
                });
            }
        }
    }

    static void flatten(IStage<?> args, List<IStage<?>> l){
        l.add(args);
        if(args instanceof GraphStage g){
            Map<String, IStage> x = g.stages();
            for(IStage s : x.values()) flatten(s, l);
        }
    }

    public static List<IStage<?>> flatten(IStage<?> args){
        Assert.notNull(args, "argument can't be null");
        List<IStage<?>> l = new ArrayList<>();
        flatten(args, l);
        return l;
    }

    static void flattenWithName(IStage<?> args, List<Pair<String, IStage<?>>> l){
        if(args instanceof GraphStage){
            GraphStage<?> g = (GraphStage)args;
            Map<String, IStage> st = (Map)g.stages();

            for(IStage s : st.values()){
                if(!(s instanceof GraphStage)) {
                    for(Map.Entry<String, IStage> e : INSTANCE.stages.entrySet()){
                        if(e.getValue() == s) {
                            l.add(new Pair(e.getKey(), s));
                            break;
                        }
                    }
                }
                flattenWithName(s, l);
            }
        }
    }

    public static List<Pair<String, IStage<?>>> flattenWithName(IStage<?> args){
        Assert.notNull(args, "argument can't be null");
        List<Pair<String, IStage<?>>> l = new ArrayList<>();
        flattenWithName(args, l);
        return l;
    }

}
