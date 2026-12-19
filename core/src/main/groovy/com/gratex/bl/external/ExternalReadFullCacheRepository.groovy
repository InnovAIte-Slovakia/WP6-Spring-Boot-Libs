package com.gratex.bl.external

import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.cache.CacheIndex
import com.gratex.bl.interfaces.persistence.EntityFinder
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.service.FindOptions
import com.gratex.bl.model.EntityModel
import com.gratex.bl.object.MapExt
import com.gratex.bl.repository.AbstractEnumFullCacheRepository
import com.gratex.bl.utils.Traversable
import groovy.transform.CompileStatic

import java.util.function.Consumer

@CompileStatic
abstract class ExternalReadFullCacheRepository extends ExternalReadRepository implements AbstractEnumFullCacheRepository {

    ExternalReadFullCacheRepository(EntityModel modelBean) {
        super(modelBean)
    }

    @Override
    Traversable<MapExt> load() {
        return new Traversable<MapExt>(){

            @Override
            void forEach(Consumer<? super MapExt> block) {
                TransactionContext tctx = tctx()
                doLoad().forEach(row -> {
                    applyReadRules(row, new FindOptions(), tctx)
                    block.accept(row)
                })
            }
        }
    }

    @Override
    boolean loadAfterRelease() {
        return false
    }

    @Override
    boolean isValid(MapExt entity) {
        return true
    }

    @Override
    List<CacheIndex<MapExt,Object>> indexes() {
        return model().cacheIndexes()
    }

    @Override
    EntityFinder findDb() {
        TransactionContext tctx= tctx()
        EntityFinder finder = externalEntityFinder(tctx).filter( requiredFilter(tctx))
                .cloneCachedEntity((Boolean)tctx.cloneCachedEntity)
        finder
    }

}
