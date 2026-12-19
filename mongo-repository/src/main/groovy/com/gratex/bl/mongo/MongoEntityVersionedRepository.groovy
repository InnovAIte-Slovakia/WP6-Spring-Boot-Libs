package com.gratex.bl.mongo

import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.model.EntityModel
import com.gratex.bl.object.MapExt
import com.gratex.bl.repository.AbstractVersionedRepository
import groovy.transform.CompileStatic
import org.springframework.beans.factory.InitializingBean

@CompileStatic
class MongoEntityVersionedRepository extends MongoEntityRepository
        implements AbstractVersionedRepository, InitializingBean {

    MongoEntityVersionedRepository(EntityModel modelBean )  {
        super(modelBean)
    }

    @Override
    void afterPropertiesSet() {
        super.afterPropertiesSet()
        initModel(model)
    }

    @Override
    void beforePersist(EntityContext ctx) {
        super.beforePersist(ctx)
        validateOverlappingVersions(
                (MapExt) ctx.entity,
                ctx.transactionContext
        )
    }

}


