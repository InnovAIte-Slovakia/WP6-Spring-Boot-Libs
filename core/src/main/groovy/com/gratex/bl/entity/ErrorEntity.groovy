package com.gratex.bl.entity

import com.gratex.bl.meta.MapObject
import com.gratex.bl.meta.compiler.MetaPrecompile
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic

@CompileStatic
@MetaPrecompile
class ErrorEntity extends MapObject {

    static final Class<? extends EntityModel> BEAN_CLASS = modelBeanClass("com.gratex.bl.model.ErrorModel")

    ErrorEntity(Map map = null) {
        super(BEAN_CLASS, null, map)
    }

    String code

    String caller

    List<String> messages

    List<String> params

    Map<String,Object> hints

    String stackTrace



}