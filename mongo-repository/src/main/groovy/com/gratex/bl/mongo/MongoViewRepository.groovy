// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.mongo

import com.gratex.bl.application.ApplicationEnvironment
import com.gratex.bl.dsl.*
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.persistence.*
import com.gratex.bl.model.EntityModel
import com.gratex.bl.mongo.mapper.DbGenericLazyLoader
import com.gratex.bl.mongo.mapper.DbGenericReadMapper
import com.gratex.bl.object.MapExt
import com.gratex.bl.repository.CoreEntityFinder
import com.gratex.bl.repository.DriverSpecificRepository
import com.gratex.bl.rql.mongo.LookupIn
import com.gratex.bl.rql.mongo.LookupOut
import com.gratex.bl.util.*
import com.gratex.bl.utils.Pair
import com.mongodb.client.MongoCollection
import com.mongodb.client.MongoDatabase
import com.mongodb.client.model.*
import groovy.transform.CompileStatic
import org.bson.BsonDocument
import org.bson.Document
import org.bson.conversions.Bson

import java.util.function.Function

@CompileStatic
class MongoViewRepository extends DriverSpecificRepository {

    DbGenericReadMapper genericReadMapper
    DbGenericLazyLoader genericLazyLoader

    Map<String, DslObject> subCollections
    Map<String, List<DslObject>> eagerSubCollections
    Map<String, List<DslObject>> lazySubCollections

    boolean historyEnabled

    MongoViewRepository(EntityModel modelBean) {
        super(modelBean)
    }

    @Override
    void afterPropertiesSet() {
        initView()
        initSubcollections()
        initColumnMap()
    }

    void initView() {
        String defaultCollectionName = this.modelBean?.beanName

        super.afterPropertiesSet()
        if (entityIdField == null)
            entityIdField = '_id' // fallback for mongodb internal id field

        this.collection = this.collection ?: defaultCollectionName
        this.connectionName = this.connectionName ?: 'application'
        this.genericReadMapper = new DbGenericReadMapper()
        this.genericLazyLoader = new DbGenericLazyLoader(model())
        this.genericLazyLoader.repository = this

        DslObject mod = model()
        Map<String, DslModelItem> foundSub = mod.findItems (obj -> {
            return (obj instanceof DslObject || obj instanceof DslProperty ) &&
                    obj.persistent && obj.propertyId != null && (
                    obj.propertyId.lastIndexOf('_') > 0 || obj.propertyId.lastIndexOf('.') > 0)
        })

        for ( entry in foundSub ) {
            String simplePath = mod.toSimplePath(entry.key)
            DslModelItem item = entry.value

            log.error("Repository: " + beanName + " error: Persistent property: " + item.propertyId + " on path: " + simplePath + " contains restricted separator characters '_' or '.' , please use camel case naming convention")
        }

    }

    Map<String, DslObject> initSubcollections() {
        DslObject mod = model()
        Map<String, DslObject> foundSub = mod.findObjects(obj -> {
            return obj.parentIdProperties != null
        })

        if ( foundSub != null) {
            for (item in foundSub) {
                for (prop in item.value.parentIdProperties) {
                    String simplePath = mod.toSimplePath(item.key)
                    //compare clash with business prop
                    if (prop.parentIdName != null && item.value.objectProperties.containsKey(prop.parentIdName))
                        log.error("Repository: " + beanName + " error: ParentIdName:" + prop.parentIdName + " clash with business property on parentId property:" + prop.propertyId + " on path: " + simplePath)

                    //compare data types on direct parent and root
                    String parentPath = item.key
                    DslObject parent
                    for(;;) {
                        int indexDot = parentPath.lastIndexOf('.')
                        if (indexDot == -1)
                            break
                        String hash = parentPath.getAt(indexDot+1)
                        parentPath = parentPath.substring(0, indexDot)
                        if ( '#'.equals(hash))
                            continue
                        parent = mod.path(parentPath).asObject()
                        if (parent.subCollection != null)
                            break
                    }

                    parentPath = mod.toSimplePath(parentPath)
                    DslModelItem parentProp
                    if ( parent != null ) {
                        if (prop.parentIdName != null)
                            parentProp = parent.selectOne(prop.parentIdName)
                        if (parentProp == null)
                            parentProp = parent.selectOne(prop.propertyId)

                        if (parentProp instanceof DslProperty && parentProp.type != prop.type) {
                            log.error("Repository: " + beanName + " error: ParentId property:" + prop.propertyId + " on path " + simplePath + " has different data type than parent property:" + parentProp.propertyId + " on path: " + parentPath)
                        }
                    }

                    //compare root data type

                    if ( parent == null || !mod.is(parent) ) {
                        if (prop.parentIdName != null)
                            parentProp = mod.selectOne(prop.parentIdName)
                        if (parentProp == null)
                            parentProp = mod.selectOne(prop.propertyId)

                        if (parentProp instanceof DslProperty && parentProp.type != prop.type) {
                            log.error("Repository: " + beanName + " error: ParentId property:" + prop.propertyId + " on path " + simplePath +" has different data type than root property:" + parentProp.propertyId )
                        }
                    }

                }
            }

        }

        DslObject updatedMod = initializeRelativeSubcollections( mod )
        if ( updatedMod != null ) {
            this.model = updatedMod
            modelBean.dslModelItem = this.model
        }

        foundSub = model.findObjects(obj -> obj.subCollection != null && obj.subCollection.name != null)
        if (model.subCollection == null)
            model.sub(new DslSubCollection(null).global(true))
        if (foundSub!= null) {
            subCollections = [:]
            //TODO: add reverse column mapping per sub collection

            for (entry in foundSub) {
                if ( entry.key.isEmpty() )
                    continue

                String subName = entry.value.subCollection.name
                subCollections.put(subName, entry.value)
                Map<String,List<DslObject>> subCollectionsMap
                if (!entry.value.subCollection.isLazyLoad()) {
                    if (eagerSubCollections == null)
                        eagerSubCollections = [:]
                    subCollectionsMap = eagerSubCollections
                } else {
                    if (lazySubCollections == null)
                        lazySubCollections = [:]
                    subCollectionsMap = lazySubCollections
                }

                String simplePath = model.toSimplePath(entry.key)
                List<DslObject> list = subCollectionsMap.get(simplePath)
                if (list == null) {
                    list = []
                    subCollectionsMap.put(simplePath, list)
                }
                list.add(entry.value)

            }
        }
        model.build()
        return foundSub

    }

    void initColumnMap() {
        if (!model.json)
            model.traverse((DslModelContext ctx) -> {
                if (ctx.item instanceof DslProperty) {

                    List<DslModelItem> modelPath = []
                    List<String> propPath = []
                    DslObject topObject = null
                    for (item in ctx.itemPath.reverse()) {
                        if (item instanceof DslObject)
                            topObject = item

                        if (item instanceof DslArray)
                            break

                        if (item instanceof DslObject && item.subCollection != null) {
                            break
                        }

                        if (item.propertyId != null) {
                            modelPath.add(0, item)
                            propPath.add(0, item.propertyId)
                        }

                    }

                    List<String> colPath = []

                    for (propItem in modelPath) {
                        colPath.add(SqlQueryUtils.specificName(propItem.propertyId, propItem) ?: propItem.propertyId)
                    }
                    String col = colPath.join('_')
                    String prop = propPath.join('_')

                    if (!col.equals(prop) && topObject != null) {
                        if (topObject.columnMap == null)
                            topObject.columnMap = [:]

                        if (ctx.item.asProperty().localized && ApplicationEnvironment.allowedLanguageIds.size() > 1) {
                            for (lang in ApplicationEnvironment.allowedLanguageIds)
                                topObject.columnMap.put(col + '_' + SqlQueryUtils.specificName(lang, ctx.item), prop + '_' + lang)
                        } else
                            topObject.columnMap.put(col, prop)
                    }

                }
                return true
            })
    }

    CoreClientFactory getClientFactory() {
        ApplicationEnvironment.clientFactory
    }

    @Override
    String getCollectionName() {
        return collection
    }

    MongoDatabase getDatabase () {
        return clientFactory.getDatabase(this.connectionName)
    }

    MongoCollection<Document> collection(DslObject meta) {
        clientFactory.getCollection(this.connectionName,this.collection,meta?:model())
    }

    MongoCollection<Document> subCollection( String name, DslObject meta) {
        clientFactory.getCollection(this.connectionName,name,meta)
    }

    @Override
    Pair<Bson, Bson> splitQueryByFields(Bson query, List<String> fields) {
        BsonDocument doc = query.toBsonDocument(BsonDocument, collection(null).getCodecRegistry())
        return super.splitQueryByFields(doc,fields)
    }

    @Override
    EntityFinder find() {

        TransactionContext tctx= tctx()
        boolean isChangeMethodContext = isTransactionScope()

        EntityFinder finder = new MongoEntityFinder(genericReadMapper,genericLazyLoader,
                  tctx.getEntityManager().repositoryManager(this)).filter( requiredFilter(tctx))
                .cloneCachedEntity((Boolean)tctx.cloneCachedEntity)
                .cacheAdd(isChangeMethodContext).trackChanges(isChangeMethodContext)
        aggregateQuery((EntityAggregateFinder)finder)
    }

    EntityFinder findHistory () {
        TransactionContext tctx= tctx()
        EntityFinder finder = new HistoryEntityFinder(genericReadMapper,genericLazyLoader,
                tctx.getEntityManager().repositoryManager(this)).trackChanges(false).cache(false)

        return finder
    }

    @Override
    MapExt convertByModel(Map entity, TransactionContext tctx){
        MapExt result = super.convertByModel(entity,tctx)
        genericReadMapper.apply(tctx, result, model() )
        return result
    }

/**
     * Override this method to provide underlying aggregate query
     *
     * @param finder
     * @return
     */
    EntityAggregateFinder aggregateQuery(EntityAggregateFinder finder) {
        // for repositories based on aggregate query here should be:
        // finder.aggregate ( stages )
        // where stages contains aggregate query

        extensionBean?extensionBean.aggregateQuery(finder):finder
    }

    void evalDBObjectQuery(  EntityFinder finder, LookupIn lookupIn,  LookupOut lookupOut, Function<MapExt,String> closure ){
        Document queryDb = lookupIn.query
        Document sortDb = lookupIn.sort

        if (queryDb) {
            Bson query = new Document(queryDb)
            finder.filter(query)
        }

        List<String> ids = []
        List branches = null
        Set<String> sortFields = null
        String entityIdField = null

        if ( sortDb && !lookupOut.collectionName) {
            Map sortMap = new LinkedHashMap<String, Object>(sortDb)
            sortFields = sortMap.keySet()
            entityIdField = '$' + lookupIn.name
        }

        finder.forEach { MapExt map ->

            String entityId = closure.apply(map)
            ids.add(entityId)
            if ( sortDb && !lookupOut.collectionName) {
                    //optimization for sort, generate addField + switch expression
                if ( branches == null)
                    branches = []

                branches.add ([
                        'case' : [ $eq : [ entityIdField , entityId ]   ],
                        'then' : [ $literal : map.subMap( sortFields ) ]])

            }
                //TODO: add switch clause
        }

        if ( branches ) {
            lookupOut.switchExpression = new Document(['$switch': [
                    'branches' : branches
            ]] as Map<String, Object> )
        }

        lookupOut.entityIds = ids

    }

    @Override
    LookupOut lookup(LookupIn lookupIn) {
        LookupOut result = new LookupOut()

        String localField = lookupIn.name
        DslModelItem localFieldModel = lookupIn.model.pathItems(localField)
        Assert.isTrue(localFieldModel instanceof DslProperty)?.message("Local field : $localField in rql lookup not found")

        DslProperty mapLocalField = localFieldModel.asProperty()

        DslReference ref = mapLocalField.ref
        Assert.notNull(ref)?.message("Local field : $localField in rql lookup is not foreign key")
        EntityRepository repository = ref.repository
        result.pathInfo = new ModelPathInfo(lookupIn.model)

        if (repository instanceof EntityAggregateRepository) {
            EntityAggregateRepository repo = (EntityAggregateRepository) repository
            result.collectionName = repo.collectionName
            result.entityIdField = repo.entityIdField()
        }

        if (repository instanceof EnumFullCacheRepository) {
            EnumFullCacheRepository enumRepo = (EnumFullCacheRepository) repository
            evalDBObjectQuery(enumRepo.find(), lookupIn, result, map -> enumRepo.entityId(map))
        } else if (mapLocalField.ref.data != null) {
            EntityFinder finder = new CoreEntityFinder(bsonPredicate, mapLocalField.ref.data)
            evalDBObjectQuery(finder, lookupIn, result,map -> (String)map.get('code'))
        }

        Assert.isTrue(!result.isEmpty())?.message(
                "Local field : $localField in rql lookup is missing repository or data definition")

        return result
    }



    void applyInsertSub(MapExt entity, List<PersistenceContext> sub, TransactionContext tctx) {
        EntityManager manager = tctx.entityManager
        RepositoryManager repoMan = manager.repositoryManager(this)

        for ( ctx in sub ) {
            DslObject meta = ctx.entity.getModel()

            if ( meta.subCollection.view)
                continue

            if (meta.subCollection.name == null) {

                //in bulk mode there may be later changes to entity in cache
                if (!ctx.cloned && manager.bulkMode) {
                    ctx.cloned = true
                    ctx.entity = CloneUtils.clone(ctx.entity)
                }
            }
            repoMan.addBulkCommand(PersistAction.create, meta.json?new InsertOneModel(new Document(ctx.entity)):null,
                    ctx.entity, subCollectionName(meta.subCollection)
            )

        }
    }

    void applyUpdateSub(MapExt entity, MapExt original, List<PersistenceContext> sub, MapExt historyItem, TransactionContext tctx) {
        EntityManager manager = tctx.entityManager
        RepositoryManager repoMan = manager.repositoryManager(this)
        if ( historyItem != null )
            sub.add(new PersistenceContext(
                    entity: historyItem,
                    cloned: true
            ))

        for ( ctx in sub ) {
            DslObject meta = ctx.entity.getModel()
            String subColName = subCollectionName(meta.subCollection)
            if ( meta.subCollection.view)
                continue
            if ( meta.json ) {
                if ( meta.subCollection.name == null) {

                    Bson filter = uniqueIdClause(original)
                    UpdateOptions options = new UpdateOptions()

                    //we need to clone dbDiff as potential next changes to entity may alter generated DB command
                    if (!ctx.cloned && manager.bulkMode) {
                        ctx.cloned = true
                        ctx.dbDiff = CloneUtils.clone(ctx.dbDiff)
                    }

                    Document serialized = MongoUpdateDiff.create(ctx.dbDiff, null, options)
                    repoMan.addBulkCommand(PersistAction.update, new UpdateOneModel(filter, serialized, options), entity, subColName)


                } else {
                    //sub collection cud
                    if (ctx.dbDiff != null) {
                        //case update
                        UpdateOptions options = new UpdateOptions()
                        Bson uniqueIdClause = ctx.entity.getItemIdClause()
                        Document serialized = MongoUpdateDiff.create(ctx.dbDiff, null, options)
                        repoMan.addBulkCommand(PersistAction.update,
                                new UpdateOneModel(uniqueIdClause, serialized, options), ctx.entity, subColName)

                    } else if (ctx.delete) {
                        // case delete
                        Bson uniqueIdClause = ctx.entity.getItemIdClause()
                        repoMan.addBulkCommand(PersistAction.delete,
                                new DeleteOneModel(uniqueIdClause), ctx.entity,subColName)


                    } else {
                        //case insert
                        repoMan.addBulkCommand(PersistAction.create, new InsertOneModel(new Document(ctx.entity)), ctx.entity, subColName)

                    }
                }
            } else {
                if (ctx.dbDiff != null) {
                    if (!ctx.cloned && manager.bulkMode) {
                        ctx.cloned = true
                        ctx.entity = CloneUtils.clone(ctx.entity)
                    }

                    //case update
                    repoMan.addBulkCommand(PersistAction.update, null , ctx.entity, subColName)
                    mergeUpdateColumns(ctx.dbDiff,repoMan.getUpdateColumns( objectNameLiteral( subColName)), null)
                } else if (ctx.delete) {
                    // case delete
                    repoMan.addBulkCommand(PersistAction.delete, null, ctx.entity, subColName)


                } else {
                    //case insert
                    repoMan.addBulkCommand(PersistAction.create, null, ctx.entity, subColName)

                }

            }
        }
    }

    void applyDeleteSub(MapExt entity,  MapExt historyItem, TransactionContext tctx) {
        EntityManager manager = tctx.entityManager
        RepositoryManager repoMan = manager.repositoryManager(this)

        DslObject meta = entity.getModel()

        if ( historyItem != null ) {
            // create history record for delete
            DslObject metaHistory = historyItem.getModel()
            String subColName = subCollectionName(metaHistory.subCollection)
            repoMan.addBulkCommand(PersistAction.create, new InsertOneModel(new Document(historyItem)), historyItem, subColName)
        }

        //delete all sub collection entities
        if ( this.subCollections != null ) {
            for ( entry in subCollections ) {
                if (entry.value.subCollection.view)
                    continue

                DslObject subModel = entry.value
                String subEntityIdField = subModel.parentIdProperties.size() == 1 ? subModel.parentIdProperties.first().propertyId :
                        entityIdField()
                Bson deleteClause = Filters.eq(subEntityIdField, entityId(entity) )
                repoMan.addBulkCommand( PersistAction.deleteMany , new DeleteManyModel( deleteClause ),
                        entity,subCollectionName(entry.value.subCollection ) )

            }
        }
        if ( meta.json ) {
            //delete root entity as the last
            repoMan.addBulkCommand(PersistAction.delete, new DeleteOneModel(uniqueIdClause(entity)),
                    entity, this.collectionName)
        } else  {
            if ( !meta.subCollection.view) {
                repoMan.addBulkCommand(PersistAction.delete, null,
                        entity, this.collectionName)
            }
        }
    }


}
