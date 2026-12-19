package com.gratex.bl.repository

import com.gratex.bl.application.ApplicationEnvironment
import com.gratex.bl.boot.utils.Mode
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.dsl.DslProperty
import com.gratex.bl.interfaces.persistence.*
import com.gratex.bl.object.MapExt
import com.gratex.bl.util.BsonUtils
import com.gratex.bl.util.CloneUtils
import com.gratex.bl.util.RevisionUtils
import com.gratex.bl.utils.Pair
import com.gratex.bl.utils.filters.BsonPredicate
import com.mongodb.client.model.*
import groovy.transform.CompileStatic
import org.apache.logging.log4j.util.Strings
import org.bson.conversions.Bson

import java.util.function.Consumer
import java.util.function.Predicate

@CompileStatic
abstract class BaseEntityFinder implements EntityFinder {
    BsonPredicate bsonPredicate
    boolean securityFilterEnabled = true
    boolean validityFilterEnabled = true
    boolean loggingEnabled = true
    boolean trackChangesEnabled = false
    boolean cachingEnabled = false
    boolean cloneCachedEntity = false
    boolean searchEntityCacheEnabled = false

    RepositoryManager repositoryManager

    String name = Strings.EMPTY
    Bson filter
    Bson sort
    Bson projection
    //Bson modifiers
    DslObject model
    int skip
    int limit
    Collation collation
    String distinctField
    boolean distinctSelect
    String tmpTableIds

    boolean cacheLookup = true
    boolean historyEnabled = false
    Collection<String> loadLazySubcollectionsEnabled = null

    Collection<Object> lookupEntityIds

    BaseEntityFinder( RepositoryManager repositoryManager) {
        this.repositoryManager = repositoryManager
    }

    static Predicate truePredicate = new Predicate() {
        @Override
        boolean test(Object o) {
            true
        }
    }

    @Override
    EntityFinder comment(String comment) {
        // default is empty implementation for memory query
        // database implementations can send comment for later query analysis
        return this
    }

    @Override
    EntityFinder projection(Bson projection) {
        if (projection == null){
            this.projection = null
            return this
        }
        this.projection = this.projection != null ?
                Projections.fields(this.projection,projection):
                (repository.requiredProjection == null?projection:
                        Projections.fields (projection, Projections.include(repository.requiredProjection)))
        return this
    }

/*
    @Override
    EntityFinder<T> removeProjection(String path) {
        if ( projection instanceof Document )
            projection.remove(path)
        return this
    }
*/

    @Override
    EntityFinder sort(Bson sort) {
        this.sort = this.sort? Sorts.orderBy(this.sort,sort):sort
        return this
    }

    @Override
    EntityFinder lookupEntityIds(Iterable entityIds) {
        List<Object> l = new ArrayList<>() // remove potential null or empty values
        for( s in entityIds){
            if(s != null ){
                l.add(s)
            }
        }
        this.lookupEntityIds = l
        return this
    }

    void filterByEntityIds(Iterable entityIds) {
        if ( !entityIds)
            return
        EntityRepository repository = repositoryManager.repository
        if ( validityFilterEnabled)
            filter (repository.validityFilter())
        DslObject repoModel = repository.model()
        DslProperty idProp = repoModel.entityIdProperty
        DslProperty partitionProp = repoModel.partitionProperty
        Object first = entityIds.first()

        if ( entityIds.size() == 1 ) {
            if ( partitionProp != null && first instanceof Map ) {
                filter(Filters.and(
                        Filters.eq(idProp.propertyId, first.get(idProp.propertyId)),
                        Filters.eq(partitionProp.propertyId, first.get(partitionProp.propertyId))
                ))
            } else {
                filter(Filters.eq(idProp.propertyId, first))
            }
        } else {

            if (Mode.isSql && ApplicationEnvironment.clientFactory.isSessionScope() ) {
                if ( partitionProp != null && first instanceof Map ) {
                    Map cols = new LinkedHashMap()
                    cols.put( idProp.propertyId, idProp)
                    cols.put( partitionProp.propertyId, partitionProp)
                    tmpTableIds = repository.createTempTable(
                            'selectIn' + UUID.randomUUID().toString().replace('-', ''), cols, (Iterable)entityIds)

                    String idField = repository.objectNameLiteral(idProp.propertyId)
                    String partitionField = repository.objectNameLiteral(partitionProp.propertyId)

                    filter(exprJoin( tmpTableIds  + " ON " + tmpTableIds + "." + idField + " = {table}." + idField + " AND " +
                                    tmpTableIds + "." + partitionField + " = {table}." + partitionField))
                } else if ( entityIds.size() > 25 ) {
                    //TODO: connection name using repoitory
                    tmpTableIds = repository.createOneColumnTempTable(
                            'selectIn' + UUID.randomUUID().toString().replace('-', ''), idProp.propertyId,
                            idProp,
                            entityIds
                    )
                    if ( tmpTableIds != null ) {
                        //TODO: native expression can be different for other SQL engines
                        filter(Filters.expr(idProp.propertyId + " IN (SELECT * FROM " + tmpTableIds + ")"))

                        //clear temp table, for children temp table will be created with partition key
                        if (partitionProp != null)
                            tmpTableIds = null
                    } else {
                        filter(Filters.in(repository.entityIdField(), entityIds))
                    }
                } else
                    filter(Filters.in(repository.entityIdField(), entityIds))
            } else {
                filter(Filters.in(repository.entityIdField(), entityIds))
            }
        }
    }

    @Override
    EntityFinder filter(Bson filter) {
        if (!filter)
            return this

        this.filter = this.filter? Filters.and(this.filter,filter):filter
        return this

    }

    EntityFinder name(String name) {
        this.name = name
        return this
    }

    @Override
    EntityFinder query(AnyQuery query) {
        if ( query == null )
            return this

        sort(query.sort).limit(query.limit).name(query.name)

        if ( query.model != null )
            model(query.model)


        if ( query.sqlQuery != null  ) {
            if ( this instanceof  EntitySqlFinder)
                ((EntitySqlFinder)this).sqlQuery(query.sqlQuery)
            else
                filter(query.filter)

        } else if ( query.stages != null && this instanceof EntityAggregateFinder && repository instanceof EntityAggregateRepository) {

            if ( query.getFirstMatchFields() != null ) {
                Pair<Bson, Bson> split = repository.splitQueryByFields( query.filter, query.getFirstMatchFields())
                filter = null
                filter( split.left())
                query.stages.add(Aggregates.match(split.right()))
            }

            ((EntityAggregateFinder) this).aggregate(query.stages)
            ((EntityAggregateFinder) this).allowDiskUse(query.allowDiskUse)

        }

        return this
    }

    @Override
    EntityFinder distinct ( String distinctField) {
        this.distinctField = distinctField
        return this
    }

    @Override
    EntityFinder distinct(boolean enable) {
        distinctSelect = enable
        return this
    }

    @Override
    EntityFinder securityFilter(boolean enable) {
        securityFilterEnabled = enable
        return this
    }

    String getCollectionName() {
        if ( repositoryManager != null )
            return repositoryManager.repository.collectionName
        return Strings.EMPTY
    }

    @Override
    EntityFinder validityFilter(boolean enable) {
        validityFilterEnabled = enable
        return this
    }

    @Override
    EntityFinder searchEntityCache(boolean enable) {
        searchEntityCacheEnabled = enable
        return this
    }

    @Override
    EntityFinder logging(boolean enable) {
        loggingEnabled = enable
        return this
    }

    @Override
    EntityFinder cacheAdd(boolean enable) {
        cachingEnabled = enable
        return this
    }

    @Override
    EntityFinder model(DslObject model) {
        this.model = model
        cachingEnabled = false
        cacheLookup = false
        return this
    }

    @Override
    EntityFinder cache(boolean enable) {
        cacheLookup (enable)
        cacheAdd(enable)
        return this
    }

    @Override
    EntityFinder cacheLookup(boolean enable) {
        cacheLookup = enable
        return this
    }

    @Override
    EntityFinder history(boolean enable) {
        historyEnabled = enable
        return this
    }

    @Override
    EntityFinder loadLazySubcollections(Collection<String> subcollections) {
        loadLazySubcollectionsEnabled = subcollections
        return this
    }

    @Override
    EntityFinder trackChanges(boolean enable) {
        trackChangesEnabled = enable
        cache(true)
        return this
    }

    @Override
    EntityFinder cloneCachedEntity(boolean enable) {
        cloneCachedEntity = enable
        return this
    }

    @Override
    EntityFinder limit(int limit) {
        this.limit = limit
        return this
    }

    @Override
    EntityFinder skip(int skip) {
        this.skip = skip
        return this
    }
/**
 * Sets the query modifiers to apply to this operation.
 *
 * @param modifiers the query modifiers to apply, which may be null.
 * @return this
 * @mongodb.driver.manual reference/operator/query-modifier/ Query Modifiers
 */
/*
    EntityFinder modifiers(Bson modifiers) {
        this.modifiers = modifiers
        return this
    }
*/

    @Override
    EntityFinder collation(Collation collation) {
        this.collation = collation
        return this
    }

    @Override
    MapExt first() {
        if (searchEntityCacheEnabled) {
            Predicate<MapExt> predicate = filter != null ? BsonPredicate.getBsonPredicate().create(filter) : truePredicate

            MapExt result
            //merge list from db with list from cache
            repositoryManager.forEach(cached -> {
                if (predicate.test(cached)) {
                    result = cached
                    return
                }
            })
            if ( result != null)
                return result
        }

        limit(1)
        try (EntityCursor cursor = entityCursor()) {
            return cursor.hasNext() ? cursor.next() : null
        }


    }

    void forEachScoped(Consumer<? super MapExt> block) {
        try (EntityCursor cursor = entityCursor()) {
            while (cursor.hasNext()) {
                MapExt item = cursor.next()
                block.accept(item)
            }
        }
    }

    @Override
    void forEach(Consumer<? super MapExt> block) {
        if (Mode.isSql && !ApplicationEnvironment.clientFactory.isSessionScope() ) {
            ApplicationEnvironment.clientFactory.withScope( null, -1,
                    (session) ->  forEachScoped(block))

        } else
            forEachScoped(block)
    }

    MapExt findFirstScoped(Predicate<? super MapExt> block) {
        try (EntityCursor cursor = entityCursor()) {
            while (cursor.hasNext()) {
                MapExt item = cursor.next()
                if (block.test(item))
                    return item
            }
            return null
        }
    }

    @Override
    MapExt findFirst(Predicate<? super MapExt> block) {
        if (Mode.isSql && !ApplicationEnvironment.clientFactory.isSessionScope() ) {
            ApplicationEnvironment.clientFactory.withScope( null, -1,
                    (session) ->  findFirstScoped(block))

        } else
            findFirstScoped (block)
    }

    Collection<MapExt> findAllScoped(Predicate<? super MapExt> block) {
        try (EntityCursor cursor = entityCursor()) {
            Collection<MapExt> found = cursor.findAll((MapExt item) ->
                    block.test(item)
            )
            return found
        }
    }


    @Override
    Collection<MapExt> findAll(Predicate<? super MapExt> block) {
        if (Mode.isSql && !ApplicationEnvironment.clientFactory.isSessionScope() ) {
            ApplicationEnvironment.clientFactory.withScope( null, -1,
                    (session) ->  findAllScoped(block))

        } else
            findAllScoped (block)
    }

    @Override
    List<MapExt> toArray() {
        List<MapExt> result = []
        forEach(map -> result.add(map))

        if (searchEntityCacheEnabled) {
            Map<Object, MapExt> ids = [:]
            Predicate<MapExt> predicate = filter != null ? BsonPredicate.getBsonPredicate().create(filter) : truePredicate
            for (MapExt rec in result) {
                ids.put(repository.entityId(rec), rec)
            }
            //extend list from db with list from cache
            repositoryManager.forEach(cached -> {
                Object cachedId = repository.entityId(cached)
                if ( !ids.containsKey(cachedId) && predicate.test(cached)) {
                    result.add(cached)
                }
            })
        }

        result
    }


    Map<Object,MapExt> findInCacheByIds (boolean isRead, Bson projection) {
        Map <Object , MapExt> result = [:]
        boolean isInclude = projection!=null?BsonUtils.isInclude(projection):true
        Set<String> projectionProps = isInclude && projection != null?BsonUtils.projectionToMap( projection ).keySet():null

        for ( entityId in lookupEntityIds ) {
             MapExt entity = isInclude?repositoryManager.get(entityId, projectionProps):null

        //    MapExt entity = repositoryManager.get(entityId)
            if (entity != null) {
                if ( validityFilterEnabled && !RevisionUtils.isValid(entity))
                    continue

                if (filter != null) {
                    Predicate<MapExt> predicate = bsonPredicate.create(filter)

                    if (!predicate.test(entity))
                        continue
                }
                repositoryManager.trackChanges(entity)
                result.put(entityId,  cloneCachedEntity? CloneUtils.clone(entity):entity)
 /*               else
                    result.put(entityId,null)*/
            } else
                result.put(entityId,null)
        }
        return result
    }

    @Override
    EntityRepository getRepository() {
        repositoryManager.getRepository()
    }

    EntityFinder skipTypeConversion() {
        return this
    }

    Bson exprJoin(String query) {
        return Filters.expr(query)
    }
}
