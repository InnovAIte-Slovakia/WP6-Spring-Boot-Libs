package com.gratex.bl.entity

import com.gratex.bl.meta.MapObject
import com.gratex.bl.meta.compiler.MetaPrecompile
import com.gratex.bl.model.EntityModel
import com.gratex.bl.object.ListExt
import groovy.transform.CompileStatic

@CompileStatic
@MetaPrecompile
abstract class SubEntity extends MapObject {

    SubEntity(Class<? extends EntityModel> modelBeanClass, String path, Map value ) {
        super(modelBeanClass, path, value)
    }

    Map<String,Object> _meta

    ListExt<WarningEntity> _warnings

    RevisionEntity _revision

}