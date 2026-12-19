package com.gratex.bl.entity

import com.gratex.bl.meta.MapObject
import com.gratex.bl.meta.compiler.MetaPrecompile
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic

import java.time.LocalDate

@CompileStatic
@MetaPrecompile
class VersionIntervalDateRequiredEntity extends MapObject {

    static final Class<? extends EntityModel> BEAN_CLASS = modelBeanClass("com.gratex.bl.model.VersionIntervalDateRequired")

    VersionIntervalDateRequiredEntity(Map map = null) {
        super(BEAN_CLASS, null, map)
    }

    LocalDate from

    LocalDate to



}