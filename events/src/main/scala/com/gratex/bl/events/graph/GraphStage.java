package com.gratex.bl.events.graph;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public interface GraphStage<T> extends IStage<T> {

    String name();

    Map<String, IStage<T>> stages();

    default void traverse(Consumer<IStage> closure){
        Map<String, IStage<T>> m = stages();
        if(m != null){
            for(IStage s : m.values()){
                if ( s instanceof GraphStage)
                    ((GraphStage)s).traverse(closure);
                else
                    closure.accept(s);
            }
        }
    }

    default CompletableFuture<Void> start(){
        return start(null);
    }

    void whenComplete(BiConsumer<Void, ? super Throwable> action);

}
