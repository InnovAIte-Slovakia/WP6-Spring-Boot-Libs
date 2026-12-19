package com.gratex.bl.mongo

import com.gratex.bl.dsl.DslFactory
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.http.TransactionCache
import com.gratex.bl.interfaces.http.TransactionCacheEntry
import com.mongodb.client.MongoCollection
import com.mongodb.client.model.Filters
import com.mongodb.client.model.IndexOptions
import com.mongodb.client.model.ReplaceOptions
import com.mongodb.client.model.UpdateOptions
import com.mongodb.client.result.UpdateResult
import groovy.transform.CompileStatic
import org.bson.Document
import org.springframework.beans.factory.InitializingBean
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component

import java.util.concurrent.TimeUnit

import static com.gratex.bl.dsl.DslFactory.object

@Component
@CompileStatic
class MongoTransactionCache implements TransactionCache, InitializingBean {

    @Value('${application.transaction.cache.ttl:86400}')
    int transactionTtl

    @Autowired
    MongoClientFactory clientFactory

    MongoCollection<Document> collection

    @Override
    void afterPropertiesSet() throws Exception {
        collection = collection()

        Document ttlIndex = new Document('ttl', 1)
        collection.createIndex(ttlIndex, new IndexOptions().expireAfter(transactionTtl,TimeUnit.SECONDS))
        collection.createIndex( new Document('cacheId', 1))
    }

    MongoCollection<Document> collection(){
        return clientFactory.getCollection('transaction.cache',
                object([
                        cacheId: DslFactory.string(),
                        error: DslFactory.bool(),
                        entityId: DslFactory.string()
                ]))
    }

    protected TransactionCacheEntry deserialize (Document doc ){
        if ( doc == null )
            return null

        return new TransactionCacheEntry(
                cacheId:doc.get('cacheId'),
                error: doc.getBoolean('error'),
                entityId : doc.getString('entityId')
        )
    }

    @Override
    TransactionCacheEntry get(TransactionContext ctx, Object entityId) {

        def id = ctx.clientCallId
        if ( ctx.httpContext == null || id == null) //test client provided his own client call id
            return null

        if(entityId != null) {
            id = id + '-' + entityId
        }

        def opt = new UpdateOptions()
        opt.upsert(true)

        Document doc = new Document()
        doc.cacheId = id
        doc.ttl = ctx.transactionTime
        doc.error = Boolean.FALSE

        Document update = new Document('$setOnInsert', doc)
        UpdateResult res = collection.updateOne(Filters.eq('cacheId', id), update, opt)

        if ( res.upsertedId == null ) {
            doc = collection.find(Filters.eq('cacheId', id)).first()
        } else
            return null

        if ( doc == null ) // for sure
            return null

        return deserialize(doc)
    }

    @Override
    void put(TransactionContext ctx, Object entityId, boolean error) {

        def id = ctx.clientCallId
        if ( ctx.httpContext == null || id == null) //test client provided his own client call id
            return

        def opt = new ReplaceOptions()
        opt.upsert(true)

        if(entityId != null) {
            id = id + '-' + entityId
        }

        def doc = new Document('cacheId', id)
        doc.put('entityId', entityId)
        doc.put('error', error)
        doc.put('ttl', ctx.transactionTime)

        collection().replaceOne(Filters.eq('cacheId', id), doc, opt)

    }


}
