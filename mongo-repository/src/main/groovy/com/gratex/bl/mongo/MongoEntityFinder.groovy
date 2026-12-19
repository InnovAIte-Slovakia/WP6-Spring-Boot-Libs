package com.gratex.bl.mongo

import com.gratex.bl.boot.utils.Mode
import com.gratex.bl.database.EscapedBson
import com.gratex.bl.database.SqlCursor
import com.gratex.bl.database.SqlFindIterable
import com.gratex.bl.database.SqlQuery
import com.gratex.bl.dsl.DslModelItem
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.dsl.DslProperty
import com.gratex.bl.dsl.DslType
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.persistence.*
import com.gratex.bl.mongo.mapper.DbGenericLazyLoader
import com.gratex.bl.mongo.mapper.DbGenericReadMapper
import com.gratex.bl.object.MapExt
import com.gratex.bl.repository.BaseEntityFinder
import com.gratex.bl.repository.CoreEntityCursor
import com.gratex.bl.repository.CoreEntityRepository
import com.gratex.bl.repository.DriverSpecificRepository
import com.gratex.bl.util.BsonUtils
import com.gratex.bl.util.SqlQueryUtils
import com.gratex.bl.utils.Pair
import com.mongodb.client.*
import com.mongodb.client.model.Aggregates
import com.mongodb.client.model.Filters
import groovy.transform.CompileStatic
import groovy.transform.TypeCheckingMode
import org.bson.BsonDocument

//import io.micrometer.core.instrument.Metrics

import org.bson.Document
import org.bson.codecs.configuration.CodecRegistry
import org.bson.conversions.Bson
import org.bson.json.JsonMode
import org.bson.json.JsonWriterSettings
import org.slf4j.Logger
import org.slf4j.LoggerFactory

import java.util.Collection

import static com.gratex.bl.dsl.DslFactory.int64
import static com.gratex.bl.dsl.DslFactory.object

@CompileStatic
class MongoEntityFinder  extends BaseEntityFinder
        implements EntityAggregateFinder, EntitySqlFinder {
    static Logger log = LoggerFactory.getLogger(EntityFinder)

    List<Bson> stages
    boolean allowDiskUse
    boolean asCount
    String comment
    MongoCollection mongoCollection

    DbGenericReadMapper genericReadMapper
    DbGenericLazyLoader genericLazyLoader

    String queryStr
    SqlQuery sqlQuery
    String sqlFilter

    MongoEntityFinder(DbGenericReadMapper genericReadMapper, DbGenericLazyLoader genericLazyLoader, RepositoryManager repositoryManager) {
        super(repositoryManager)
        this.bsonPredicate = ((CoreEntityRepository) (repositoryManager.repository)).bsonPredicate

        this.genericReadMapper = genericReadMapper
        this.genericLazyLoader = genericLazyLoader

    }

    MongoCollection<Document> getCollection() {
        if (mongoCollection == null)
            mongoCollection = ((MongoViewRepository) repository).collection(model ?: repository.model())
        return mongoCollection
    }

    @Override
    CodecRegistry getCodecRegistry() {
        collection.getCodecRegistry()
    }

    @Override
    EntityAggregateFinder aggregate(List<Bson> stages) {
        if (!stages)
            return this

        cacheLookup = false

        if (!this.stages)
            this.stages = stages
        else
            this.stages.addAll(stages)
        return this
    }

    @Override
    EntityAggregateFinder comment(String comment) {
        this.comment = comment
        return this
    }

    @Override
    EntityAggregateFinder allowDiskUse(boolean enable) {
        this.allowDiskUse = enable
        return this
    }

    EntityFinder skipTypeConversion() {
        genericReadMapper = null
        return this
    }

    EntitySqlFinder sqlFilter(String sqlFilter) {
        this.sqlFilter = sqlFilter
        return this
    }


    EntitySqlFinder sqlQuery(String query) {
        sqlQuery = SqlQuery.sqlQuery(query)
        return this
    }

    EntitySqlFinder sqlQuery(SqlQuery query) {
        sqlQuery = query
        return this
    }

    @CompileStatic(TypeCheckingMode.SKIP)
    protected Pair<String, Bson> getBsonKeyValue(Bson stage) {

        return stage instanceof Aggregates.SimplePipelineStage ?
                new Pair<String, Bson>(stage.name, stage.value) : null
    }

    protected String composeComment(TransactionContext transactionContext) {

        String srvComment = "GDF3 caller:" + transactionContext.callerName + "serverCallId:" + transactionContext.serverCallId
        if (comment)
            return srvComment + " custom:" + comment
        return srvComment
    }

    Iterable prepare() {
        DriverSpecificRepository repository = (DriverSpecificRepository) repositoryManager.repository
        TransactionContext transactionContext = repository.tctx()

        if (securityFilterEnabled)
            filter(repository.securityFilter(transactionContext))

        if (this.stages) {

            if (validityFilterEnabled)
                filter(repository.validityFilter())

            if (filter != null) {
                BsonDocument stage0 = stages.get(0).toBsonDocument(BsonDocument, getCodecRegistry())
                Bson stageMatch = (Bson) EscapedBson.unescape(stage0.get('$match'))
                if (stageMatch != null) {
                    stages[0] = Aggregates.match(Filters.and(filter, stageMatch))
                } else {
                    stages.add(0, Aggregates.match(filter))
                }
            }

            if (projection != null)
                stages.add(Aggregates.project(projection))

            if (sort != null)
                stages.add(Aggregates.sort(sort))

            if (skip > 0)
                stages.add(Aggregates.skip(skip))

            if (limit > 0)
                stages.add(Aggregates.limit(limit))

            if (asCount)
                stages.add(Aggregates.count())

            if (log.isInfoEnabled()) {
                List<String> stagesToPrint = stages.collect(item -> {
                    item.toBsonDocument(BsonDocument, getCodecRegistry())
                            .toJson(JsonWriterSettings.builder().outputMode(JsonMode.SHELL).build())
                })
                queryStr = "aggregate query: ${collection.namespace}, stages: $stagesToPrint"
                log.info(queryStr)
            }
            AggregateIterable<Document> result = collection.aggregate(stages).allowDiskUse(allowDiskUse)
            if (collation)
                result.collation(collation)
            result.comment(composeComment(transactionContext))
            return result

        } else {
            Map<Object, MapExt> fromCache
            if (!asCount && lookupEntityIds != null) {
                if (cachingEnabled) {
                    fromCache = findInCacheByIds(!transactionContext.isTransactionScope(), projection)
                    Collection<Object> missingIds

                    for (entry in fromCache)
                        if (entry.value == null) {
                            if (missingIds == null)
                                missingIds = []
                            missingIds.add(entry.key)
                        }

                    if (missingIds != null) {
                        //reset filters only for missing ids
                        filterByEntityIds(missingIds)
                        if (missingIds.size() == fromCache.size())
                            fromCache = null
                    } else {
                        return fromCache.values()
                    }

                } else {
                    filterByEntityIds(lookupEntityIds)
                }
            } else {
                if (validityFilterEnabled)
                    filter(repository.validityFilter())
            }
            boolean bLogQuery = log.isInfoEnabled() && !Mode.isSql
            String filterBson = bLogQuery ? (filter?.toBsonDocument(BsonDocument, getCodecRegistry())
                    ?.toJson(JsonWriterSettings.builder().outputMode(JsonMode.SHELL).build())) : null

            if (asCount) {//just filter is prepared
                if (bLogQuery) {
                    queryStr = "count query: ${collection.namespace}, filter: $filterBson, skip: $skip, limit: $limit"
                    log.info(queryStr)
                }
                return null

            }

            if (distinctField != null) {
                Class tpe = Document.class

                DslProperty meta = (model ?: repository.model()).path(distinctField).asProperty()
                switch (meta.type) {
                    case DslType.String:
                        tpe = String.class
                        break
                    case DslType.Int:
                        tpe = Integer.class
                        break
                    case DslType.Long:
                        tpe = Long.class
                        break
                }

                DistinctIterable result = filter ? collection.distinct(distinctField, filter, tpe) : collection.distinct(distinctField, tpe)

                //distinct does not support comment
                //result.comment(MdcLog.serverCallId())

                if (collation)
                    result.collation(collation)

                if (bLogQuery) {
                    queryStr = "distinct query: ${collection.namespace}, filter: $filterBson, collation: $collation"
                    log.info(queryStr)
                }

                return (MongoIterable<Map>) result
            } else {
                FindIterable<Map> result = repository.findIterable(collection, filter, sqlQuery)
                result.comment(composeComment(transactionContext))

                if (projection != null) {
                    if (cachingEnabled) { // add entityId field explicitly as cache needs key
                        if (BsonUtils.isInclude(projection))
                            projection(BsonUtils.defaultIncludeProjection(repository.model()))
                    }
                    result.projection(projection)
                } else if (!historyEnabled)
                    result.projection(BsonUtils.defaultProjection(repository.model(),
                            transactionContext.isTransactionScope()))

                if (fromCache) {
                    Collection<MapExt> cacheResult = []
                    for (item in fromCache.values())
                        if (item != null)
                            cacheResult.add(item)

                    try (EntityCursor cursor = databaseCursor(result)) {
                        while (cursor.hasNext()) {
                            MapExt item = (MapExt) cursor.next()
                            cacheResult.add(item)
                        }

                    }
                    return cacheResult
                }

                if (collation)
                    result.collation(collation)

/*                if (modifiers != null)
                    result.modifiers(modifiers)*/

                if (sort != null)
                    result.sort(sort)

                if (skip > 0)
                    result.skip(skip)

                if (limit > 0)
                    result.limit(limit)

                if(distinctSelect){
                    if(result instanceof SqlFindIterable) {
                        ((SqlFindIterable)result).distinctSelect()
                    }
                }

                if (bLogQuery) {
                    if (sqlQuery == null)
                        queryStr = "find query: ${collection.namespace.collectionName}, filter: $filterBson, sort: $sort, projection: $projection, skip: $skip, limit: $limit, collation: $collation"
                    log.info(queryStr)
                }
                return result
            }
        }

    }

    EntityCursor databaseCursor(MongoIterable iterable) {
        //cleanup for reissuing the cursor again
        securityFilterEnabled = false
        validityFilterEnabled = false

        DbGenericReadMapper mapper = genericReadMapper
        DbGenericLazyLoader lazyLoader = genericLazyLoader

        if (model != null && !repository.model().is(model)) {
            mapper = new DbGenericReadMapper()
        }
        MongoCursor cursor = iterable.iterator()

        if (Mode.isSql) {
            if (cursor instanceof SqlCursor)
                queryStr = ((SqlCursor) cursor).getQueryString()
        }

        return new DatabaseEntityCursor(repositoryManager, this.model)
                .distinctField(distinctField)
                .name(name)
                .queryStr(queryStr)
                .mapper(mapper)
                .lazyLoader(lazyLoader)
                .settings(trackChangesEnabled,
                        cachingEnabled,
                        cacheLookup,
                        cloneCachedEntity,
                        loadLazySubcollectionsEnabled,
                        sqlQuery == null ? null : sqlQuery.getWith()
                )
                .projection(projection)
                .tmpTableIds(tmpTableIds)
                .cursor(cursor)
    }

    @Override
    EntityCursor entityCursor() {
        asCount = false
        Iterable iterable = prepare()

        if (iterable instanceof MongoIterable) {
            return databaseCursor(iterable)
        } else
            return new CoreEntityCursor(repositoryManager, queryStr, true, name).iterator(iterable.iterator())
    }

    long countSqlQuery(String countColName) {
        DslObject backupModel = this.model
        Map<String, ? extends DslModelItem> mapModel = [:]
        ((Map)mapModel).put(countColName, int64())
        model(object(mapModel))
        long result
        forEach(rec -> { result = (Long) rec.get(countColName) })
        this.model = backupModel
        return result
    }

    @Override
    long count() {
        asCount = true
        for (int i = 1; i < Integer.MAX_VALUE; i++) {
            try {
                if (stages != null) {
                    prepare()
                    countSqlQuery('count')
                } else {
                    long result
                    if (sqlQuery != null)
                        result = countSqlQuery('')
                    else {
                        prepare()
                        result = filter ? collection.countDocuments(filter) : collection.countDocuments()
                    }
                    return result
                }
            } catch (Exception ex) {
                if (SqlQueryUtils.isDbRetryException(ex)) { //the last time is error
                    getLog().warn("Query read retry #: $i , inner ex: ${ex.getMessage()}", ex)
                    sleep(500 * i)
                } else {
                    throw ex
                }
            }
        }
    }

    @Override
    Bson exprJoin(String query) {
        return SqlQueryUtils.exprJoin(query)
    }

}
