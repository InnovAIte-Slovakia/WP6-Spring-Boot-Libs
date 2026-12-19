package com.gratex.bl.entity


import com.fasterxml.jackson.databind.annotation.JsonDeserialize
import com.gratex.bl.mapper.serializers.read.RootEntityDeserializer
import com.gratex.bl.meta.MapObject
import com.gratex.bl.meta.compiler.MetaPrecompile
import com.gratex.bl.model.EntityModel
import com.gratex.bl.object.ListExt
import groovy.transform.CompileStatic

@CompileStatic
@MetaPrecompile
@JsonDeserialize(using = RootEntityDeserializer.class)
abstract class RootEntity extends MapObject {

    RootEntity(Class<? extends EntityModel> modelBeanClass, String path, Map value ) {
        super(modelBeanClass, path, value)
    }

    Object _id

    Map<String,Object> _meta

    ListExt<WarningEntity> _warnings

    RevisionEntity _revision

//    JsonNode _deserializedFrom

}