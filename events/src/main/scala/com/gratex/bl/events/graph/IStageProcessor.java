package com.gratex.bl.events.graph;

import java.util.Map;

public interface IStageProcessor {

    String getBeanName();
    
    IStage graph();

    IStage graph(Map ctx);

}
