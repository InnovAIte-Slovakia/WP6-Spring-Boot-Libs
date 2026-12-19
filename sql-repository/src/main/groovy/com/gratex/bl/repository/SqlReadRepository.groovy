package com.gratex.bl.repository

import com.gratex.bl.dsl.DslModelItem
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.dsl.DslProperty
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.persistence.CoreClientFactory
import com.gratex.bl.interfaces.persistence.EntityFinder
import com.gratex.bl.model.EntityModel
import com.gratex.bl.util.SqlQueryUtils
import com.mongodb.client.MongoCollection
import groovy.sql.Sql
import groovy.transform.CompileStatic
import org.bson.Document
import org.springframework.beans.factory.annotation.Autowired

import java.sql.Connection
import java.sql.PreparedStatement
import java.util.function.Function

@CompileStatic
class SqlReadRepository extends AbstractEntityRepository {

    @Autowired
    CoreClientFactory coreClientFactory

    String connectionName
    String collection
    String query
    String pkIndexName

    SqlReadMapper sqlReadMapper

    SqlReadRepository(EntityModel modelBean) {
        super(modelBean)
        sqlReadMapper = new SqlReadMapper( model())
    }

    MongoCollection<Document> collection() {
        coreClientFactory.getCollection(this.connectionName,this.collection, model())
    }

    void afterPropertiesSet() {
        super.afterPropertiesSet()
    }

    SqlEntityFinder externalEntityFinder(TransactionContext tctx) {
        new SqlEntityFinder(tctx.getEntityManager().repositoryManager(this))
    }

    @Override
    EntityFinder find() {
        TransactionContext tctx= tctx()
        SqlEntityFinder finder = (SqlEntityFinder)externalEntityFinder(tctx).filter( requiredFilter(tctx))
                .cloneCachedEntity((Boolean)tctx.cloneCachedEntity)
        finder
    }


    SqlEntityFinder find(String sqlQuery ) {
        return ((SqlEntityFinder)find()).sqlQuery(sqlQuery)
    }

    def <T> T session(TransactionContext tctx, Function<Connection, T> closure){
        session(true,tctx,closure)
    }

    def <T> T session(boolean transaction, TransactionContext tctx, Function<Connection, T> closure){
        if ( tctx == null)
            tctx = this.tctx()
        collection().session(transaction,(Connection connection)->
            tctx.clearCloseables(PreparedStatement)
        ,closure)
    }

    def <T> T groovySql(TransactionContext tctx, Function<Sql, T> closure){
        groovySql(true,tctx,closure)
    }

    def <T> T groovySql(boolean transaction, TransactionContext tctx, Function<Sql, T> closure){
        if ( tctx == null)
            tctx = this.tctx()
        collection().groovySql(transaction,( Connection connection)->
            tctx.clearCloseables(PreparedStatement)
        ,closure)
    }

    Map<String, DslProperty> entityIds(){
        DslObject model = model()
        Map<String, DslModelItem> props = model.objectProperties
        Map<String,DslProperty> entityIds = [:]
        if ( props == null )
            return entityIds

        for ( entry in props ){
            DslModelItem item = entry.value
            if ( item instanceof DslProperty && item.entityId )
                entityIds.put(entry.key,item)
        }
        return entityIds
    }

    List<String> columns(){
        DslObject model = model()
        Map<String, DslModelItem> props = model.objectProperties
        List<String> result = []
        if ( props == null )
            return result

        for ( entry in props) {
            if ( !entry.value.persistent ) // || entry.value.json
                continue
            result << entry.key
        }
        return result
    }

    String getTableName() {
        return '[' +collection.replace('#','].[')+']'
    }

    @Override
    String getCollectionName() {
        return collection
    }

    @Override
    String tempTableName( String baseName) {
        SqlQueryUtils.tempTableName(baseName)
    }

}
