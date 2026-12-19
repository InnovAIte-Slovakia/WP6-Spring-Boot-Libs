package com.gratex.bl.workflow.entity

import com.gratex.bl.meta.MapObject
import com.gratex.bl.meta.compiler.MetaPrecompile
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic

@CompileStatic
@MetaPrecompile
class WorkflowEntity extends MapObject {

    static final Class<? extends EntityModel> BEAN_CLASS = modelBeanClass("com.gratex.bl.workflow.model.WorkflowModel")

    WorkflowEntity(Map map = null) {
        super(BEAN_CLASS, null, map)
    }

    String workflowId

    String state

}