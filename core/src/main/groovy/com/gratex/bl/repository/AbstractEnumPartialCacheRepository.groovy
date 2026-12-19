package com.gratex.bl.repository

import com.gratex.bl.context.ReadContext
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.dsl.DslRuleType
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.persistence.EntityFinder
import com.gratex.bl.interfaces.persistence.EntityVersionedRepository
import com.gratex.bl.interfaces.persistence.EnumPartialCacheRepository
import com.gratex.bl.object.MapExt
import com.gratex.bl.util.ApplyRulesTraverse
import com.mongodb.client.model.Filters
import groovy.transform.CompileStatic

/**
 * Base trait for all partial enum cache repositories
 * @param <T>
 */
@CompileStatic
trait AbstractEnumPartialCacheRepository implements AbstractEnumCacheRepository, EnumPartialCacheRepository {

    /**
     * load entity into cache using database find from base repository
     * @param entityId
     * @return
     */
    @Override
    MapExt load(Object entityId) {
     //   return find(Filters.eq(this.entityIdField(), entityId)).cache(false).first()
        MapExt rec = find().lookupEntityIds( [entityId]).cache(false).first()
      //  transform([rec])
        applyReadRules(rec, tctx())
        return rec
    }

    /**
     * load entity into cache using database find from base repository
     * @param codes
     * @return
     */
    @Override
    Map<Object, MapExt> load(Set<Object> codes) {
        Map<Object, MapExt> map = new HashMap<>()

        List<MapExt> result = find(Filters.in(entityIdField(), codes ))
                .securityFilter(false).cache(false)
                .validityFilter(this instanceof EntityVersionedRepository).toArray()

        TransactionContext tctx = tctx()
    //    transform(result)
        for( rec in result) {
            applyReadRules(rec, tctx)
            map.put(entityId(rec), rec)
        }

        return map
    }


    void applyReadRules( MapExt entity , TransactionContext tctx){
        ReadContext ctx = new ReadContext(
                transactionContext: tctx?:this.tctx(),
                model: this.model(),
                options: null,
                rootEntity: null,
                service : null,
                repository: this,
                entity: entity

        )

        DslObject contextModel = ctx.model
        ApplyRulesTraverse applyRules = new ApplyRulesTraverse(contextModel, ctx.repository, DslRuleType.readRule, false, null )
        applyRules.apply(ctx, (MapExt) ctx.entity)

    }

    @Override
    EntityFinder findByEntityIds (Iterable entityIds ) {
        TransactionContext tctx = tctx()
        EntityFinder finder = new CoreEntityFinder(tctx.getEntityManager().repositoryManager(this) )

        return finder.lookupEntityIds(entityIds).trackChanges(false).cache(false)
    }
}