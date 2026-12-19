package com.gratex.bl.model

import com.gratex.bl.dsl.DslWorkflow
import groovy.transform.CompileStatic

@CompileStatic
interface WorkflowModelExtension {
    void afterInit(DslWorkflow model)
    default Iterable<Class<? extends WorkflowModel>> applyTo() { return null }
}