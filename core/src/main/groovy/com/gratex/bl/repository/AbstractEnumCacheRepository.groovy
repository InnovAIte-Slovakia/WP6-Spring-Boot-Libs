package com.gratex.bl.repository


import com.gratex.bl.interfaces.cache.TypedEnumCache
import com.gratex.bl.interfaces.persistence.EnumCacheRepository
import com.gratex.bl.object.MapExt
import com.gratex.bl.util.RevisionUtils
import com.gratex.bl.utils.filters.BsonPredicate
import groovy.transform.CompileStatic

/**
 * Base trait for all enum cache repositories
 * @param <T>
 */
@CompileStatic
trait AbstractEnumCacheRepository implements EnumCacheRepository {

    TypedEnumCache<MapExt> typedEnumCache

    abstract BsonPredicate getBsonPredicate()

    @Override
    TypedEnumCache<MapExt> cache() {
        return typedEnumCache
    }

    @Override
    String getTag(MapExt entity) {
        return revisionId(entity)?:''
    }

    @Override
    boolean isValid(MapExt entity) {
        RevisionUtils.isValid(entity)
    }

    String displayNameField() {
        return 'name'
    }
    /**
     * By convention return property name.
     * If name property does not exists then this method must be overriden
     * @param entity
     * @return
     */
    @Override
    String displayName(MapExt entity) {
        return entity[displayNameField()]
    }

    /**
     * Override database getByEntityId to optimize search by entity Id using indexed enum cache
     * @param entityId
     * @param filter
     * @param projection
     * @return
     */
/*
    @Override
    T getByEntityId(String entityId, Bson filter, Bson projection ) {

        if ( !entityId ) //compatible behaviour with DB getByEntityId
            return null

        TransactionContext ctx = tctx()
        T result
        RepositoryManager repositoryManager
        //if inside transaction init repo manager and try to find changed entity in it
        //do the same as standard database find
        repositoryManager = ctx.getEntityManager().repositoryManager(this)
        result = (T)repositoryManager.get(entityId)

        if ( result == null ) {
            //find entity by Id in enum cache. Super fast find.
            result = cache().find(entityId)

            //if inside transaction then put copy of entity into repository manager to avoid changes directly in global cache
            //do the same as standard database find
            if ( result != null && ctx.isTransactionScope()) {
                result = (T) CloneUtils.clone(result)
                repositoryManager.put(result, null)
                repositoryManager.trackChanges(result, null)
            }
        }

        //apply optional in memory filter on result entity
        if ( result != null && filter ) {
            Predicate predicate = bsonPredicate.create(filter)

            if ( !predicate.test(result))
                return null
        }
        return result
    }
*/

}