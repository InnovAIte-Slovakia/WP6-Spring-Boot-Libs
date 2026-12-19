package com.gratex.bl.repository

import com.gratex.bl.boot.utils.filter.BsonProjection
import com.gratex.bl.interfaces.cache.EnumSearchMode
import com.gratex.bl.interfaces.cache.TraversableTypedEnumCache
import com.gratex.bl.interfaces.cache.TypedEnumCache
import com.gratex.bl.interfaces.persistence.*
import com.gratex.bl.object.MapExt
import com.gratex.bl.utils.filters.BsonPredicate
import com.gratex.bl.utils.filters.FilterCnd
import com.gratex.rqlAntlr.xpath.XSort
import groovy.transform.CompileStatic
import org.bson.Document

import java.util.function.Predicate

@CompileStatic
class CoreEntityFinder extends BaseEntityFinder {

    Collection<MapExt> collection

    CoreEntityFinder ( RepositoryManager repositoryManager) {
        super(repositoryManager)
        this.bsonPredicate = ((CoreEntityRepository)(repositoryManager.repository)).bsonPredicate

    }

    CoreEntityFinder (BsonPredicate bsonPredicate, Collection<MapExt> collection) {
        super(null)
        this.bsonPredicate = bsonPredicate
        this.collection = collection
    }

    Collection<MapExt> prepare() {
        EntityRepository repository = repositoryManager?.repository

        if (securityFilterEnabled && repository)
            filter(repository.securityFilter(repository.tctx()))

        if (validityFilterEnabled && repository)
            filter(repository.validityFilter())

        //Collection<T> result = collection?:[]

        Predicate predicate = truePredicate
        int i = 0
        if ( filter != null ) {
            FilterCnd filterCnd = bsonPredicate.createFilter(filter)
            predicate = filterCnd.getPredicate()
        }
        Collection<MapExt> result
        if (repository instanceof EnumCacheRepository) {
            if (lookupEntityIds != null) {
                Map<Object, MapExt> fromCache
                fromCache = findInCacheByIds(!trackChangesEnabled,projection)
                TypedEnumCache<MapExt> findCache = repository.cache()
                result = fromCache.findResults(entry -> {
                    if (entry.value != null)
                        return entry.value
                    MapExt entity = findCache.find(
                            EnumSet.of(EnumSearchMode.Current, EnumSearchMode.Past, EnumSearchMode.Future),
                            entry.key)
                    if (entity == null || !predicate.test(entity))
                        return null

                    if (cachingEnabled && trackChangesEnabled) {
                        //do not clone, in update we have to change exactly the entity in cache.
                        repositoryManager.put(entity, null)
                        repositoryManager.trackChanges(entity, null)

                    }
                    return entity

                })
            } else {
                TraversableTypedEnumCache<MapExt> findCache = ((EnumFullCacheRepository) repository).findCache()

                /*              if(findById != null && findById.valid(repository.entityIdField())){
                     // mozme getnut podla id
                     MapExt ent = findCache.get(EnumSet.of(EnumSearchMode.Current, EnumSearchMode.Past, EnumSearchMode.Future),
                             findById.getValue())
                     if(predicate.test(ent)){
                         result = new ArrayList<MapExt>(1);
                         result.add(ent)
                     }else{
                         result = new ArrayList<>(0);
                     }
                 }else {*/

                result = findCache.find(EnumSet.of(EnumSearchMode.Current, EnumSearchMode.Past, EnumSearchMode.Future),
                        new Predicate() {
                            @Override
                            boolean test(Object o) {
                                if (!predicate.test(o))
                                    return false

                                if (skip > 0 || limit > 0) {
                                    boolean valid = true

                                    if (i < skip || i >= skip + limit)
                                        valid = false
                                    i++
                                    return valid
                                }

                                return true
                            }
                        })

                if(projection != null){
                    def select = BsonProjection.apply(projection)
                    if(select != null){
                        def projectedResult = new ArrayList(result.size())
                        for(Object o in result) projectedResult.add(select.apply(o))
                        result = projectedResult
                    }
                }

            }
        } else {
            result = collection.findAll(o -> {
                if (!predicate.test(o))
                    return false

                if (skip > 0 || limit > 0) {
                    boolean valid = true

                    if (i < skip || i >= skip + limit)
                        valid = false
                    i++
                    return valid
                }

                return true
            })
        }

        if(sort instanceof Document){
            List<String> s = new ArrayList<>()
            for(def k : sort.entrySet()){
                if( (Number) k.getValue() > 0){
                    s.add('+'+k.getKey())
                }else{
                    s.add('-'+k.getKey())
                }
            }
            result = (List)new XSort(s).apply(result)
        }

/*   TODO:
        if (sort)
            result.sort(sort)

        if (projection)
            result.projection(projection)

        if (modifiers)
            result.modifiers(modifiers)


        if (collation)
            result.collation(collation)*/

        return result
    }

    @Override
    EntityCursor entityCursor() {
        return new CoreEntityCursor(repositoryManager, null,false,name)
                .iterator(prepare().iterator())
    }

    @Override
    long count() {
        prepare().size()
    }

}
