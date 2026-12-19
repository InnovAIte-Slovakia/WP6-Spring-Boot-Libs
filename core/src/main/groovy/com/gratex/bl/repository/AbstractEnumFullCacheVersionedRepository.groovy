package com.gratex.bl.repository

import com.gratex.bl.dsl.DslReference
import com.gratex.bl.interfaces.cache.TraversableTypedEnumCache
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic
import org.bson.conversions.Bson

import java.time.temporal.Temporal

/**
 * Base trait for all enum cache repositories
 * @param <T>
 */
@CompileStatic
trait AbstractEnumFullCacheVersionedRepository extends AbstractEnumCacheVersionedRepository {

    abstract TraversableTypedEnumCache<MapExt> findCache()

    @Override
    Map<Object,MapExt> findEntityByGroupId (Collection<Object> versionGroupIds, Temporal validOn, DslReference ref, Bson projection = null){
        Map<Object,MapExt> result = [:]
        for ( versionGroupId in versionGroupIds) {
            List<MapExt> values = findCache().lookup(versionGroupIdField, versionGroupId)
            if (values == null)
                return null

            MapExt entity = ref== null || ref.filterByValidOn == null?searchByDate(values, validOn):searchByRef(values, validOn, ref)
            if ( entity != null )
                result.put ( versionGroupId, entity)
        }
        return result
    }

}