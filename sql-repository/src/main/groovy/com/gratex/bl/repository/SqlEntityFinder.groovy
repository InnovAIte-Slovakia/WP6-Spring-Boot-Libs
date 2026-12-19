package com.gratex.bl.repository


import com.gratex.bl.bson.Bson2Map
import com.gratex.bl.database.SqlQuery
import com.gratex.bl.database.SqlQueryCollection
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.persistence.EntityCursor
import com.gratex.bl.interfaces.persistence.EntitySqlFinder
import com.gratex.bl.interfaces.persistence.RepositoryManager
import com.gratex.bl.object.MapExt
import com.mongodb.client.FindIterable
import com.mongodb.client.MongoCollection
import groovy.transform.CompileStatic
import org.bson.Document

//import io.micrometer.core.instrument.Metrics

import org.slf4j.Logger
import org.slf4j.LoggerFactory

@CompileStatic
class SqlEntityFinder extends BaseEntityFinder implements EntitySqlFinder{
    static Logger log = LoggerFactory.getLogger(SqlEntityFinder)

    SqlReadRepository repository
    SqlQuery sqlQuery

    SqlEntityFinder sqlQuery(String query) {
        sqlQuery = SqlQuery.sqlQuery(query)
        return this
    }

    SqlEntityFinder sqlQuery(SqlQuery query) {
        sqlQuery = query
        return this
    }

    SqlEntityFinder(RepositoryManager repositoryManager) {
        super(repositoryManager)
        this.bsonPredicate = ((CoreEntityRepository) (repositoryManager.repository)).bsonPredicate
        this.repository = (SqlReadRepository)repositoryManager.repository
    }

    FindIterable query() {
        MongoCollection<Document> coll = repository.collection()
        FindIterable findIterable
        if ( sqlQuery != null ) {
            SqlQueryCollection sqlQueryCollection = (SqlQueryCollection)coll
            findIterable = (FindIterable)sqlQueryCollection.find(sqlQuery,filter)
        }
        else if ( repository.query ) {
            Map<String, Object> params = this.filter == null ? [:] : Bson2Map.apply(this.filter)

            SqlQuery qry = SqlQuery.sqlQuery(repository.query)
            qry.params(params)
            findIterable = coll.find(qry)
        } else {
            findIterable = this.filter != null ?coll.find(this.filter): coll.find()
        }

        if ( this.distinctField != null)
            findIterable.distinct()

        if (this.projection != null)
            findIterable.projection(this.projection)

        if(this.distinctSelect)
            findIterable.distinctSelect()

        if (this.sort != null)
            findIterable.sort(this.sort)

        if (this.limit != null)
            findIterable.limit(this.limit)

        if (this.skip != null)
            findIterable.skip(this.skip)

        return findIterable
    }

    Iterable prepare() {
         TransactionContext transactionContext = repository.tctx()

        if (securityFilterEnabled)
            filter(repository.securityFilter(transactionContext))
        Map<Object, MapExt> fromCache
        if (lookupEntityIds != null) {
            if (trackChangesEnabled) {
                fromCache = findInCacheByIds(!transactionContext.isTransactionScope(),projection)
                Collection<Object> missingIds

                for ( entry in fromCache)
                    if ( entry.value == null ) {
                        if ( missingIds == null )
                            missingIds = []
                        missingIds.add(entry.key)
                    }

                if ( missingIds != null ) {
                    //reset filters only for missing ids
                    filterByEntityIds(missingIds)
                    if (missingIds.size() == fromCache.size())
                        fromCache = null
                } else
                    return fromCache.values()
            } else {
                filterByEntityIds(lookupEntityIds)
            }
        } else {
            if (validityFilterEnabled)
                filter(repository.validityFilter())
        }

        FindIterable result = query()

        if (fromCache) {

            Collection<Map> cacheResult = []
            for ( item in fromCache.values())
                if (item != null )
                    cacheResult.add((Map)item)

            for ( item in result )
                cacheResult.add((Map)item)
            return cacheResult

        }

        return result
    }

    @Override
    EntityCursor entityCursor() {

        return new CoreEntityCursor(repositoryManager,sqlQuery?.sql,true,name)
                .readMapper ( sqlQuery?.readMapper ?: repository.sqlReadMapper ).iterator(prepare().iterator())

    }

    @Override
    long count() {
        TransactionContext transactionContext = repository.tctx()
        //manual logging here as mongo cursor is not called
        MongoCollection<Document> coll = repository.collection()
        if (securityFilterEnabled)
            filter(repository.securityFilter(transactionContext))
        if (validityFilterEnabled)
            filter(repository.validityFilter())
        long result = filter ? coll.countDocuments(filter) : coll.countDocuments()
        return result

    }
}
