package com.gratex.bl.repository

import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.cache.TraversableTypedEnumCache
import com.gratex.bl.interfaces.persistence.EntityFinder
import com.gratex.bl.interfaces.persistence.EntityVersionedRepository
import com.gratex.bl.interfaces.persistence.EnumFullCacheRepository
import com.gratex.bl.object.MapExt
import com.gratex.bl.utils.Traversable
import groovy.transform.CompileStatic

import java.util.function.Consumer

/**
 * Base trait for all full enum cache repositories
 * @param <T>
 */
@CompileStatic
trait AbstractEnumFullCacheRepository implements AbstractEnumCacheRepository, EnumFullCacheRepository {

    boolean allowChanges

    boolean enableSchemaEnum

    @Override
    boolean getAllowChanges() {
        return this.allowChanges
    }

    @Override
    boolean getEnableSchemaEnum() {
        return this.enableSchemaEnum
    }

    @Override
    TraversableTypedEnumCache<MapExt> findCache() {
        return (TraversableTypedEnumCache<MapExt>) typedEnumCache
    }

    @Override
    void forEach(Consumer<? super MapExt> block) {
        find().forEach(block)
    }

    /**
     * Override default find to use memory enum cache
     * @return
     */
    @Override
    EntityFinder find() {
        TransactionContext tctx = tctx()
        return new CoreEntityFinder( tctx.getEntityManager().repositoryManager(this))
                .validityFilter(this instanceof EntityVersionedRepository)
    }

    abstract EntityFinder findDb()

    /**
     * Loads entities into cache using database find from base repository
     * @return
     */
    Traversable<MapExt> doLoad() {
        return findDb().cache(false).securityFilter(false)
    }

    @Override
    EntityFinder findByEntityIds (Iterable entityIds ) {
        return this.find().lookupEntityIds(entityIds).trackChanges(false).cacheAdd(false)
    }

    @Override
    String uniqueId(MapExt mapExt) {
        return entityId(mapExt)
    }
}