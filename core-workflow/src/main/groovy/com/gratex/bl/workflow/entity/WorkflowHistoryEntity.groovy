package com.gratex.bl.workflow.entity

import com.gratex.bl.meta.MapObject
import com.gratex.bl.meta.compiler.MetaPrecompile
import com.gratex.bl.model.EntityModel
import com.gratex.bl.object.ListExt
import groovy.transform.CompileStatic

import java.time.LocalDateTime

@CompileStatic
@MetaPrecompile
class WorkflowHistoryEntity extends MapObject {

    static final Class<? extends EntityModel> BEAN_CLASS = modelBeanClass("com.gratex.bl.workflow.model.WorkflowHistoryModel")

    WorkflowHistoryEntity(Map map = null) {
        super(BEAN_CLASS, null, map)
    }

    String workflowId

    String state

    String action

    ListExt<History> history


    @MetaPrecompile
    static class Executed extends MapObject {
        
        Executed(Map map = null){
            super((Class)BEAN_CLASS ,'history.#.executed', map)
        }

        LocalDateTime date
    
        String user
    
    }

    @MetaPrecompile
    static class History extends MapObject {
        
        History(Map map = null){
            super((Class)BEAN_CLASS ,'history.#', map)
        }
    
        Integer rowId
    
        Executed executed
    
        String action
    
        String state
    
        String target
    
        Map<String,Object> data
    
    }

}