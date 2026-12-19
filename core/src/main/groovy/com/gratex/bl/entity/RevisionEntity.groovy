package com.gratex.bl.entity

import com.gratex.bl.meta.MapObject
import com.gratex.bl.meta.compiler.MetaPrecompile
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.bson.types.ObjectId

import java.time.LocalDateTime

@CompileStatic
@MetaPrecompile
class RevisionEntity extends MapObject {

    static final Class<? extends EntityModel> BEAN_CLASS = modelBeanClass("com.gratex.bl.model.RevisionModel")

    RevisionEntity(Map map = null) {
        super(BEAN_CLASS, null, map)
    }

    Created created

    Modified modified

    ObjectId transactionId

    ObjectId revisionId

    ObjectId wsRevisionId

    String caller

    Boolean valid


    @MetaPrecompile
    static class Created extends MapObject {
        
        Created(Map map = null){
            super( (Class) BEAN_CLASS ,'created', map)
        }
    
        LocalDateTime date
    
        String user
    
    }

    @MetaPrecompile
    static class Modified extends MapObject {
        
        Modified(Map map = null){
            super( (Class) BEAN_CLASS ,'modified', map)
        }
    
        LocalDateTime date
    
        String user
    
    }

}