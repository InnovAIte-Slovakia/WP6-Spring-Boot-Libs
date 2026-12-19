package com.gratex.bl.model

import com.gratex.bl.dsl.DslObject
import groovy.transform.CompileStatic

@CompileStatic
interface EntityModelExtension {
    void afterInit(DslObject model)
    default Iterable<Class<? extends EntityModel>> applyTo() { return null }
}