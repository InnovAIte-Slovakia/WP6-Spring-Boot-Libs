package com.gratex.bl.graph

import com.gratex.bl.events.graph.IStage
import com.gratex.bl.events.graph.ParametrizedStage
import groovy.transform.CompileStatic

@CompileStatic
class ParametrizedStageMap extends ParametrizedStage<Map> {

    ParametrizedStageMap(IStage<Map> stage, Map<?,?> parameter) {
        super ( stage , parameter)
    }

/*    @Override
    protected Map combine(Map arg, Map parameter){
        Map result = new LinkedHashMap(parameter)
         if ( arg != null)
             result<<arg
         return result
    }*/
}
