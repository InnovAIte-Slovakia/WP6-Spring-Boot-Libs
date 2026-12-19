package com.gratex.bl.external

import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.persistence.EntityCursor
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.persistence.RepositoryManager
import com.gratex.bl.object.MapExt
import com.gratex.bl.repository.BaseEntityFinder
import com.gratex.bl.repository.CoreEntityCursor
import com.gratex.bl.repository.CoreEntityRepository
import groovy.transform.CompileStatic
import org.slf4j.Logger

//import io.micrometer.core.instrument.Metrics

import org.slf4j.LoggerFactory

@CompileStatic
abstract class ExternalEntityFinder extends BaseEntityFinder {
    static Logger log = LoggerFactory.getLogger(ExternalEntityFinder)

    EntityRepository repository

    ExternalEntityFinder(RepositoryManager repositoryManager) {
        super(repositoryManager)
        this.bsonPredicate = ((CoreEntityRepository) (repositoryManager.repository)).bsonPredicate
        this.repository = repositoryManager.repository

    }

    abstract Iterable<MapExt> query()

    abstract Iterable<MapExt> getByEntityIds( Collection<Object> ids)

    Iterable<MapExt> prepare() {
        TransactionContext transactionContext = repository.tctx()

        Iterable<MapExt> result

        if (securityFilterEnabled)
            filter(repository.securityFilter(transactionContext))
        Map<Object, MapExt> fromCache
        if (lookupEntityIds != null) {
            if (trackChangesEnabled) {
                fromCache = findInCacheByIds(!transactionContext.isTransactionScope(), projection)
                Collection<Object> missingIds = fromCache.findResults ( entry  -> entry.value == null ? entry.key : null )

                if (missingIds) {
                    //reset filters only for missing ids
                    result = getByEntityIds(missingIds)
                    if (missingIds.size() == fromCache.size())
                        fromCache = null
                } else
                    return fromCache.values()
            } else {
                result = getByEntityIds(lookupEntityIds)
            }
        } else {
            if (validityFilterEnabled)
                filter(repository.validityFilter())
            result = query()
        }

        if (fromCache) {
            Collection<MapExt> cacheResult = fromCache.values().findAll ( item -> item != null )
            cacheResult.addAll(result)
            return cacheResult
        }

        return result
    }

    @Override
    EntityCursor entityCursor() {
        return new CoreEntityCursor(repositoryManager, null, true, name).iterator(prepare().iterator())
    }

    @Override
    long count() {
        prepare().size()
    }

    long externalCount = -1

    long externalCount(long count){
        if(externalCount != -1 && count < 0){
            return externalCount
        }
        return count
    }
}
