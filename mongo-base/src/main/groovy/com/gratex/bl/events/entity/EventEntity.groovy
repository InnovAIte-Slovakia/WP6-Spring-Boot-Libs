package com.gratex.bl.events.entity

import com.gratex.bl.meta.MapObject
import com.gratex.bl.meta.compiler.MetaPrecompile
import com.gratex.bl.model.EntityModel
import com.gratex.bl.object.ListExt
import groovy.transform.CompileStatic
import org.bson.types.ObjectId

import java.time.Duration
import java.time.LocalDateTime

@MetaPrecompile
@CompileStatic
class EventEntity extends MapObject {

    private static final Class<? extends EntityModel> getBeanClass() { return modelBeanClass("com.gratex.bl.events.model.EventModel") }

    EventEntity(Map map = null) {
        super(getBeanClass(), null, map)
    }

    


    ObjectId eventId

    Integer priority

    String runAs

    LocalDateTime executionTime

    Boolean disabled

    Boolean blocked

    Integer maxRetryCount

    Integer retryCount

    LocalDateTime nextRetryTime

    Duration nextRetryDelay

    String beanName

    String repository

    ObjectId transactionId

    Map<String,Object> spanContext

    Map<String,Object> parameters

    String server

    String lastErrorStack

    ListExt<Error> errors

    String entityId


    @MetaPrecompile
    static class Error extends MapObject {
        
        Error(Map map = null){
            super(getBeanClass() ,'errors.#', map)
        }
    
        ObjectId transactionId
    
        String message
    
        String payload
    
        String traceId
    
        String spanId
    
        LocalDateTime created
    
    }

}