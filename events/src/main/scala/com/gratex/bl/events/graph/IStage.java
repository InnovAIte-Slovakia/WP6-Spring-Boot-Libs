package com.gratex.bl.events.graph;

import com.gratex.bl.utils.Pair;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface IStage<T> {

    CompletableFuture<Void> start(T t);

/*    default T cloneParam(T param) {
        return (T) CloneUtils.clone(param);
    }*/

    default List<IStage<?>> flatten(){
        return Graph.flatten(this);
    }

    default List<Pair<String, IStage<?>>> flattenWithName(){
        return Graph.flattenWithName(this);
    }

}
