package com.gratex.bl.entity

import com.gratex.bl.meta.MapObject
import com.gratex.bl.meta.compiler.MetaPrecompile
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.bson.types.ObjectId

@CompileStatic
@MetaPrecompile
class WarningEntity extends MapObject {

    static final Class<? extends EntityModel> BEAN_CLASS = modelBeanClass("com.gratex.bl.model.WarningModel")

    WarningEntity(Map map = null) {
        super(BEAN_CLASS, null, map)
    }

    ObjectId id

    String message

    Map<String,Object> hints



}