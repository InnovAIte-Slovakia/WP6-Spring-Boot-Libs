package com.gratex.bl.external

import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.persistence.EntityFinder
import com.gratex.bl.model.EntityModel
import com.gratex.bl.repository.AbstractEntityRepository
import groovy.transform.CompileStatic

@CompileStatic
abstract class ExternalReadRepository extends AbstractEntityRepository {

    ExternalReadRepository(EntityModel modelBean) {
        super(modelBean)
    }

    void afterPropertiesSet() {
        super.afterPropertiesSet()
        externalModel = true
    }

    abstract ExternalEntityFinder externalEntityFinder(TransactionContext tctx)

    @Override
    EntityFinder find() {
        TransactionContext tctx= tctx()
        EntityFinder finder = externalEntityFinder(tctx).filter( requiredFilter(tctx))
                .cloneCachedEntity((Boolean)tctx.cloneCachedEntity)
        finder
    }

    @Override
    String tempTableName(String baseName) {
        return null
    }

    @Override
    String getPkIndexName() {
        return null
    }

}
