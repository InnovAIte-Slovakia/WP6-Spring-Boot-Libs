package com.gratex.bl.events.graph;

import java.util.concurrent.CompletableFuture;

public class ParametrizedStage<T> implements IStage<T> {

    private final T parameter;
    private final IStage<T> stage;

    public ParametrizedStage(IStage<T> stage, T parameter) {
        this.parameter = parameter;
        this.stage = stage;
    }

/*    protected T combine(T arg, T parameter){
        return parameter;
    }*/

    @Override
    public CompletableFuture<Void> start(T t) {
 //       T p = combine(cloneParam(t), cloneParam(parameter));
        return stage.start(parameter);
    }

    public CompletableFuture<Void> start() {
        return start(null);
    }
}
