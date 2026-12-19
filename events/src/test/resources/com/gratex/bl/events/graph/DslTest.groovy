package com.gratex.bl.events.graph

import java.util.concurrent.CompletableFuture

import static com.gratex.bl.events.graph.Graph.parallel
import static com.gratex.bl.events.graph.Graph.sequential

class Step implements IStage<Object>{

    @Override
    CompletableFuture<Void> start(Object a) {
        println(a)
        return null
    }
}

class DslTest {

    def test1(){
        def graph = sequential(
            s1 : 'someBean',
            s2 : Step,
            s3 : parallel(
                s3 : 'someBean',
                s4 : new ParametrizedStage<Object>(new Step(), "pokus")
            )
        )

        // potom
        graph.start(null)
    }

}
