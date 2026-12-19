package com.gratex.bl.mongo

import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.persistence.EnumFullCacheVersionedRepository
import com.gratex.bl.model.EntityModel
import com.gratex.bl.object.MapExt
import com.gratex.bl.repository.AbstractEnumFullCacheVersionedRepository
import groovy.transform.CompileStatic

@CompileStatic
class MongoEnumFullCacheVersionedRepository extends MongoEnumFullCacheRepository
        implements AbstractEnumFullCacheVersionedRepository, EnumFullCacheVersionedRepository {

    MongoEnumFullCacheVersionedRepository(EntityModel modelBean) {
        super(modelBean)
    }

    @Override
    void afterPropertiesSet() {
        super.afterPropertiesSet()
        initModel(model)
     }

    @Override
    void onDataChanged (PersistAction action, MapExt entity) {
        super.onDataChanged(action, entity)
    }

    @Override
    void beforePersist(EntityContext ctx) {
        super.beforePersist(ctx)
        validateOverlappingVersions(
                (MapExt) ctx.entity,
                ctx.transactionContext
        )
    }

    @Override
    boolean transactionContextLookup() {
        return true
    }

}
