package com.gratex.bl.mongo

import com.gratex.bl.dsl.*
import com.gratex.bl.model.EntityModel
import com.gratex.bl.util.Assert
import com.mongodb.client.ListIndexesIterable
import com.mongodb.client.MongoCollection
import com.mongodb.client.model.IndexOptions
import groovy.transform.CompileStatic
import org.bson.BsonDocument
import org.bson.Document
import org.bson.conversions.Bson

@CompileStatic
class MongoReadRepository extends MongoViewRepository {

    boolean createIndexes = true

    MongoReadRepository(EntityModel modelBean) {
        super(modelBean)
    }

    @Override
    DslObject initializeRelativeSubcollections(DslObject mod) {
        Map<String, DslObject> foundSub = mod.findObjects(obj -> obj.subCollection != null && !obj.subCollection.global)
        if (foundSub == null)
            return null

        Iterator<String> foundSubIt = foundSub.keySet().iterator()
        //backup root class as override clears it
        DslObject result = mod.override(foundSub.keySet(), (DslModelItem i) -> {
            DslObject obj = (DslObject)i
            String path = foundSubIt.next().replace('.#','')

            if ( obj.subCollection.fullPathName) {
                int li = path.lastIndexOf('.')
                if ( li != -1)
                    obj.subCollection.name = path.substring(0,li+1) + obj.subCollection.name
            }

            obj.subCollection.name = subCollectionName(obj.subCollection)
            obj.subCollection.global = true
        })

        return result

    }

    @Override
    void afterPropertiesSet() {

        initView()
        Assert.notNull(model().uniqueIdProperty)?.message("Repository entity id property not defined for repository: $beanName")

        if (entityIdField == null)
            entityIdField = '_id' // fallback for mongodb internal id field

        historyEnabled = model.path('_history') != null

        Map<String, DslObject> foundSub = initSubcollections()

        //Special optimization - remove duplicate index that will be created as primary clustered key
        if ( !model.json) {

            initColumnMap()

            if ( model.entityIdProperty != null ) {
                // safe replace indexes
                String propId =  model.entityIdProperty.propertyId
                DslProperty clone = model.entityIdProperty.copy(DslCopyFlag.All)
                clone.propertyId = propId
                clone.indexes?.clear()
                model.objectProperties[propId] = clone
                model.entityIdProperty = clone

            }
        }
        processIndexes()

        if (foundSub!=null) {
            for (entry in foundSub) {
                String subName = entry.value.subCollection.name
                processIndexes( entry.value, subCollection(subName, entry.value))
            }
        }
    }

    String getIndexName(String field, String prefix ) {
        if ( field.startsWith('$') )
            return field.substring(1)
        else
            return prefix + field
    }

    @Override
    void processIndexes() {
        processIndexes(model,collection(null))
    }

    void processIndex (MongoCollection<Document> col, DslIndex dslIndex, String fullPath, Map<String,Document> indexes, boolean json) {

        Map<String,Integer> fields = dslIndex.fields
        String indexName = dslIndex.name
        Map<String, Object> fieldsBson
        String path = model().toSimplePath(fullPath)
        String indexPrefix = path?(path + '.'):''

        if ( fields == null ) {
            fields = [:]
            fields['$' + path] = 1
            indexName = path
        } else {
            if ( indexName != null )
                indexName = getIndexName(indexName,indexPrefix)
        }

        Collection<String> fieldsList = fields.keySet()
        Map<String,Object> fieldsMap = [:]
        for ( fld in fields )
            fieldsMap.put ( getIndexName(fld.key, indexPrefix), fld.value )

        fieldsBson = new Document( fieldsMap )
        indexName = indexName?: indexPrefix + fieldsList.join('#')


        boolean unique = dslIndex.unique && !dslIndex.applicationUniqueCheck
        boolean unaccent = dslIndex.unaccent
        boolean text = dslIndex.text
        boolean drop = dslIndex.drop
        Bson partialFilterExpressionDef = dslIndex.filter
        BsonDocument partialFilterExpression

        if ( partialFilterExpressionDef != null) {
            partialFilterExpression = partialFilterExpressionDef.toBsonDocument(BsonDocument,col.getCodecRegistry())
 /*           String jsonStr = bsonDoc.toJson()
            partialFilterExpression = Document.parse(jsonStr)
*/        }
/*
        Map ixOptions = [
                text:text,
                unique:unique,
                partialFilterExpression: partialFilterExpression,
                key:fieldsBson
        ]*/

        String dropIndexName = indexName
        Document index = indexes.get(indexName)
        if ( index == null ) {
            for ( entry in indexes) {
                if ( sameIndex(entry.value, dslIndex, fieldsBson, partialFilterExpression)) {
                    index = entry.value
                    drop = true //rename index using drop/create
                    dropIndexName = entry.key
                    break
                }
            }
        }

        if ( index != null ) {
            try {
                if ( drop || !sameIndex( index, dslIndex, fieldsBson, partialFilterExpression))
                    col.dropIndex(dropIndexName)
                else
                    return // no index change, avoid duplicate index error
            } catch ( Exception e) {
                log.error("Error while dropping database index '"+indexName+"' on collection '"+collectionName+"'.", e)
                return
            }
        }

        IndexOptions indexOptions = new IndexOptions()
                .background(true)
                .unique(unique)
                .name(indexName)

        if ( unaccent)
            indexOptions.unaccent()

        if ( text )
            indexOptions.textVersion(3) //currently the latest index version in mongo

        if ( partialFilterExpression != null )
            indexOptions.partialFilterExpression(partialFilterExpression)

        try {
            if ( !dslIndex.drop )
                createIndex(col, fieldsBson, indexOptions, json)
        } catch ( Exception e) {
            log.error("Error while creating database index '"+indexName+"' on collection '"+col.namespace.collectionName+"'.", e)
        }

    }

    void createIndex (MongoCollection<Document> col, Map<String, Object> fields, IndexOptions indexOptions, boolean json ) {
        col.createIndex((Bson) fields, indexOptions)
    }

    void processIndexes(DslObject meta, MongoCollection<Document> col ) {
        if ( !createIndexes || col == null)
            return

        ListIndexesIterable<Document> indexList = col.listIndexes()
        Map<String,Document> indexes = indexList.collectEntries ( doc -> {
            Object partialFilterExpression = doc.partialFilterExpression
            if ( partialFilterExpression instanceof Document )
                doc.partialFilterExpression = partialFilterExpression.toBsonDocument(BsonDocument,col.getCodecRegistry())

            [doc.name, doc]
        })

        meta.traverse ( (DslModelContext ctx)->{
            DslModelItem item = ctx.item
            //stop on the child sub collection
            if ( !item.is(meta) && item instanceof DslObject && item.subCollection != null )
                return false

            if ( !this.arrayIndexSupport() && ctx.item instanceof DslArray )
                return false

            String path = ctx.path.join('.')
            if ( path.endsWith('$') ) // test for additional properties and skip
                return false

            if ( ctx.item.indexes != null ) {
                for ( dslIndex in ctx.item.indexes)
                    processIndex(col,dslIndex ,path,indexes, meta.json)
            }
            return true
        })

        analyzeIndexes(clientFactory)
    }

    boolean sameIndex( Document index, DslIndex dslIndex, Bson fieldsBson, BsonDocument partialFilterExpression) {
        int textVersion = (int)(index.textVersion?:0)
        boolean unique = (Boolean )index.unique
        boolean dslUnique = dslIndex.unique && !dslIndex.applicationUniqueCheck
        return  dslUnique == unique &&
                index.partialFilterExpression == partialFilterExpression &&
                index.key == fieldsBson &&
                (textVersion > 0) == dslIndex.text
    }

}
