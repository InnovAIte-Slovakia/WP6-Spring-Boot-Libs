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
class HistoryEntityFinder extends MongoEntityFinder {
   HistoryEntityFinder(DbGenericReadMapper genericReadMapper, DbGenericLazyLoader genericLazyLoader, RepositoryManager repositoryManager) {
       super(genericReadMapper, genericLazyLoader, repositoryManager)
       this.model = repository.model().pathItems('_history').asObject()
    }

    MongoCollection<Document> getCollection() {
        if (mongoCollection == null)
            mongoCollection = ((MongoViewRepository)repository).subCollection ( this.model.subCollection.name, this.model)
        return mongoCollection
    }


}
