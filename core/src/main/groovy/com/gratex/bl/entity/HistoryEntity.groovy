package com.gratex.bl.entity

import com.gratex.bl.meta.MapObject
import com.gratex.bl.meta.compiler.MetaPrecompile
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.bson.types.ObjectId

import java.time.LocalDateTime

@CompileStatic
@MetaPrecompile
class HistoryEntity extends MapObject {

    static final Class<? extends EntityModel> BEAN_CLASS = modelBeanClass("com.gratex.bl.model.HistoryModel")

    HistoryEntity(Map map = null) {
        super(BEAN_CLASS, null, map)
    }

    LocalDateTime dateFrom

    LocalDateTime dateTo

    String user

    ObjectId transactionId

    ObjectId revisionId

    ObjectId eventId

    ObjectId clientCallId

    String caller

    Map<String,Object> diff

    String entityId



}