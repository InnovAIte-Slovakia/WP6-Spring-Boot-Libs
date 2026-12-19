package com.gratex.bl.mongo

import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.persistence.EntityFinder
import com.gratex.bl.interfaces.service.FindOptions
import com.gratex.bl.model.EntityModel
import com.gratex.bl.object.MapExt
import com.gratex.bl.repository.AbstractEnumFullCacheRepository
import com.gratex.bl.utils.Traversable
import groovy.transform.CompileStatic

import java.util.function.Consumer

@CompileStatic
class MongoEnumFullCacheRepository extends MongoEnumCacheRepository implements AbstractEnumFullCacheRepository {

    MongoEnumFullCacheRepository(EntityModel modelBean) {
        super(modelBean)
    }

    @Override
    EntityFinder findDb() {
        return super.find()
    }

    @Override
    <T> T entityId(MapExt entity) {
        return super.entityId(entity)
    }

    @Override
    Traversable<MapExt> load() {
        return new Traversable<MapExt>(){
            @Override
            void forEach(Consumer<? super MapExt> block) {
                TransactionContext tctx = tctx()
                doLoad().forEach(new Consumer<MapExt>() {
                    @Override
                    void accept(MapExt mapExt) {
                        applyReadRules(mapExt,new FindOptions(), tctx)
                        block.accept(mapExt)
                    }
                })
            }
        }
    }

    @Override
    boolean loadAfterRelease() {
        return false
    }

    @Override
    boolean transactionContextLookup() {
        return false
    }

}
