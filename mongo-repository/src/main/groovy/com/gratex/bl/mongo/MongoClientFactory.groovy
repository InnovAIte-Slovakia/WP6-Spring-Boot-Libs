package com.gratex.bl.mongo

import com.gratex.bl.application.ApplicationEnvironment
import com.gratex.bl.database.DbNameResolver
import com.gratex.bl.database.IMapInfo
import com.gratex.bl.database.ModelCollection
import com.gratex.bl.database.PathInfo
import com.gratex.bl.database.TransactionSupport
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.cache.EnumCacheListener
import com.gratex.bl.interfaces.persistence.MapperTraverse
import com.gratex.bl.mongo.mapper.DbGenericReadMapper
import com.gratex.bl.repository.DriverSpecificClientFactory
import com.gratex.bl.rql.mongo.MapInfoFactory
import com.gratex.bl.util.ModelPathInfo
import com.gratex.bl.util.SqlQueryUtils
import com.mongodb.client.MongoClient
import com.mongodb.client.MongoCollection
import com.mongodb.client.MongoDatabase
import groovy.transform.CompileStatic
import org.bson.Document
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.core.NestedExceptionUtils
import org.springframework.stereotype.Component

@CompileStatic
@Component
class MongoClientFactory extends DriverSpecificClientFactory implements EnumCacheListener {

    @Autowired(required = false)
    MapInfoFactory modelMapInfo

    MongoClientFactory() {
        super()
    }

    /**
     *
     * @return default mongo connection
     */
    MongoClient getConnection() {
        getConnection(null)
    }

    @Override
    IMapInfo mapInfo(DslObject model) {
        if (modelMapInfo == null)
            return null

        return (IMapInfo) modelMapInfo.mapInfo(null, model)
    }
    /**
     *
     * @return default mongo database for default mongo connection
     */
    MongoDatabase getDatabase() {
        getDatabase(null)
    }

    @Autowired(required = false)
    DbNameResolver dbNameResolverBean

    @Override
    MongoCollection<Document> getCollection(String name, DslObject model) {
        return getCollection(null, name, model)
    }

    @Override
    MongoCollection<Document> getCollection(String connectionName, String collectionName, DslObject model) {
        MongoDatabase db = getDatabase(connectionName)

        final String name = SqlQueryUtils.tableName(collectionName)

        if (db instanceof ModelCollection) {
            ModelCollection<MongoCollection<Document>> mdc = (ModelCollection) db
            if (modelMapInfo == null)
                return mdc.getCollection(name, new IMapInfo() {

                    @Override
                    String getSchema() {
                        return mdc.getSchema()
                    }

                    @Override
                    PathInfo pathInfo() {
                        return new ModelPathInfo(model)
                    }
                })
            else
                return mdc.getCollection(name, modelMapInfo.mapInfo(mdc.getSchema(), model))
        }

        return db.getCollection(name)
    }

    boolean isDbRetryException(Throwable ex) {
        Throwable rootCause = NestedExceptionUtils.getMostSpecificCause(ex)
        //currently only for ms sql server
        return SqlQueryUtils.isDbRetryException(rootCause)
    }

    @Override
    void onReleaseAll(long time) {
        clearCache()
    }

    @Override
    void clearCache() {
        MongoDatabase db = getDatabase(null)
        if (db instanceof ModelCollection)
            db.clear()
    }

    boolean isTransactionSupported(String connectionName) {
        MongoDatabase db = getDatabase(connectionName)
        if (db instanceof TransactionSupport) {
            return db.isTransactionSupported()
        }
        return false
    }

    MapperTraverse getEntityMapper() {
        return new DbGenericReadMapper()
    }

    @Override
    TransactionContext tctx() {
        ApplicationEnvironment.applicationContext.getBean(TransactionContext.class)
    }

    @Override
    void afterPropertiesSet() throws Exception {
        super.afterPropertiesSet()
        ApplicationEnvironment.setDbNameResolver(dbNameResolverBean)
        ApplicationEnvironment.setClientFactory(this)
    }
}
