package com.gratex.bl.repository

import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.persistence.EntityAggregateFinder
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.persistence.EntityRepositoryExtension
import com.gratex.bl.interfaces.persistence.PersistenceContext
import com.gratex.bl.object.MapExt
import com.gratex.bl.util.MapDiffUtils
import groovy.transform.CompileStatic
import org.bson.conversions.Bson

@CompileStatic
class CoreEntityRepositoryExtension implements EntityRepositoryExtension {

    @Override
    Bson securityFilter(TransactionContext tctx) {
        return null
    }

    @Override
    Bson requiredFilter(TransactionContext tctx) {
        return null
    }

    @Override
    boolean validateOverlappingVersions(TransactionContext tctx) {
        return true
    }

    @Override
    Bson overlappingVersionsFilter(TransactionContext tctx) {
        return null
    }

/*
    @Override
    DslModelItem model(MapExt entity, TransactionContext tctx) {
        return null
    }
*/

    @Override
    void onDataChanged(EntityRepository.PersistAction action, MapExt entity) {
    }

    @Override
    EntityAggregateFinder aggregateQuery(EntityAggregateFinder finder) {
        return finder
    }

    @Override
    List<MapExt> loadData() {
        return null
    }

//    @Override
//    void transform(List<MapExt> entities) {
//    }

    boolean isBusinessChange(Map diff) {
        if (!diff || (diff.size() == 2 && diff.containsKey('_events') &&
                diff.containsKey('_revision')))
            return false
        return true
    }

    @Override
    ApplyChangeEnum applyInsert(MapExt entity, List<PersistenceContext> sub) {
        return ApplyChangeEnum.ENTITY_CHANGED
    }

    @Override
    ApplyChangeEnum applyUpdate(MapExt entity, MapExt original, Map dbDiff, List<PersistenceContext> sub) {
        return ApplyChangeEnum.ENTITY_CHANGED
    }

    @Override
    ApplyChangeEnum applyDelete(MapExt entity) {
        return ApplyChangeEnum.ENTITY_CHANGED
    }

    @Override
    void handleDatabaseException(MapExt entity, Exception ex) {
        throw ex
    }

    Map historyDiff(MapExt entity, MapExt original, EntityRepository.PersistAction action) {
        //case delete when original is null, make full diff then
        return MapDiffUtils.diff(entity, original, MapDiffUtils.DiffMode.HISTORY)
    }
}
