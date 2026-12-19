package com.gratex.bl.service

import com.gratex.bl.dsl.DslObject
import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.EntityServiceExtension
import com.gratex.rqlAntlr.model.ITraverse
import groovy.transform.CompileStatic

@CompileStatic
class CoreJsonEntityServiceExtension implements EntityServiceExtension{
    @Override
    Map transformGet(EntityContext ctx) {
        return null
    }

    @Override
    ITraverse transformRql ( ITraverse rql) {
        return rql
    }
/*    @Override
    def transformCreate(EntityContext ctx) {
        return ctx.entity
    }*/

    @Override
    void beforeCreate(EntityContext ctx) {
    }

    @Override
    void beforeUpdate(EntityContext ctx) {
    }

    @Override
    void beforePersistCreate(EntityContext ctx) {
    }

    @Override
    void beforePersistUpdate(EntityContext ctx) {
    }

    @Override
    void beforePersistDelete(EntityContext ctx) {
    }

    @Override
    void beforeDelete(EntityContext ctx) {
    }

    @Override
    Map transformUpdate(Map patch) {
        return patch
    }

    @Override
    Map transformCreate(Map entity) {
        return entity
    }

    DslObject contextModelCreate(EntityContext ctx) {
        return null
    }

    DslObject contextModelUpdate(EntityContext ctx) {
        return null
    }
}
