package com.gratex.bl.repository

import com.gratex.bl.dsl.*
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.cache.CacheIndex
import com.gratex.bl.interfaces.cache.EnumCacheService
import com.gratex.bl.interfaces.cache.TraversableTypedEnumCache
import com.gratex.bl.interfaces.cache.TypedEnumCache
import com.gratex.bl.interfaces.persistence.EntityFinder
import com.gratex.bl.interfaces.persistence.EnumFullCacheRepository
import com.gratex.bl.interfaces.persistence.EnumMemoryCacheRepository
import com.gratex.bl.interfaces.service.FindOptions
import com.gratex.bl.model.EntityModel
import com.gratex.bl.model.EnumMemoryEntity
import com.gratex.bl.object.ListExt
import com.gratex.bl.object.MapExt
import com.gratex.bl.object.ObjectExt
import com.gratex.bl.util.Assert
import com.gratex.bl.util.RevisionUtils
import com.gratex.bl.utils.Traversable
import groovy.transform.CompileStatic
import org.apache.commons.lang3.StringUtils
import org.bson.conversions.Bson
import org.springframework.beans.factory.InitializingBean
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.context.event.ApplicationReadyEvent
import org.springframework.context.event.EventListener

import java.util.function.Consumer
import java.util.function.Predicate

@CompileStatic
class CoreEnumFullCacheRepository extends CoreEntityRepository implements  EnumFullCacheRepository, EnumMemoryCacheRepository , InitializingBean {
    protected String enumPath
    /**
     * indicates first load or cache reload , default is false  =  first load
     */
    protected boolean reloadCache

    boolean allowChanges

    boolean enableSchemaEnum

    boolean exportData

    @Autowired
    EnumCacheService enumCacheService

    TypedEnumCache<MapExt> typedEnumCache

    List<MapExt> repositoryData
 //   EntityModel initModelBean
    EnumFullCacheRepository parentRepository

    CoreEnumFullCacheRepository(EntityModel modelBean) {
        super(modelBean)
    }

    CoreEnumFullCacheRepository() {
        super(null)
    }

    @Autowired(required = false)
    EnumPersister persister

    @Override
    Bson validityFilter() {
        return null
    }

    @Override
    boolean transactionContextLookup() {
        return false
    }

    DslProperty parentIdField() {

        DslObject obj = model()
        if ( obj.parentIdProperties != null )
            return obj.parentIdProperties.first() // only single parent properties are supported now

        return null
    }

    protected List<MapExt> initData() {
        if ( parentRepository == null ) {
            DslModelItem enumProp = modelBean.model.path(enumPath)
//            def enumProp = ModelUtils.select(initModelBean?.structure, enumPath)
            //reset model bean as inner model is selected by path
            Assert.isInstanceOf(DslProperty, enumProp)?.message( 'Inner model path is invalid on path:' + enumPath + ' repository: ' + beanName)
            DslProperty map =  enumProp.asProperty()
            Assert.notNull(map.ref)?.message( 'Reference with data is required in inner model on path:' + enumPath + ' repository: ' + beanName)

            if ( !map.ref.constData && reloadCache) {
                reloadModel()
                map = modelBean.model.path(enumPath).asProperty()
            }

            List<MapExt> data = map.ref?.data
            Assert.notNull(data)?.message( 'Reference data are null in inner model on path:' + enumPath + ' repository: ' + beanName)

            return data
        } else {

            DslArray arrayModel = DslFactory.array(model())
            arrayModel.build()

            List<MapExt> data = []
            DslProperty parentCol = parentIdField()

            parentRepository.findCache().find(CoreEntityFinder.truePredicate, (MapExt parent)-> {
                ObjectExt record = (ObjectExt) parent[enumPath]
                if ( record == null )
                    return

                Object parentVal = parentRepository.entityId(parent)
                if ( record instanceof MapExt ) {
                    MapExt map = record.object()
                    for (Map.Entry entry in map) {
                        Map val = (Map)entry.value
                        MapExt item = MapExt.create(model(),val)
                        item[entityIdField] = entry.key
                        item[parentCol.propertyId] = parentVal
                        data.add(item)
                    }
                } else if ( record instanceof ListExt) {
                    ListExt<MapExt> list = record.array()
                    for ( val in list ) {
                        MapExt item = MapExt.create(model(),val)
                        item[parentCol.propertyId] = parentVal
                        data.add (item )
                    }

                } else {
                    throw new IllegalArgumentException( "List or Map required on enumPath: $enumPath , parent entity: $parent, repository: $beanName")
                }
            })
            return data
        }

    }

    @Override
    void afterPropertiesSet() {

        if (enumPath != null) {
            if (parentRepository == null) {
                DslProperty colProp = modelBean.dslModelItem.path(enumPath).asProperty()
                Assert.notNull(colProp.ref)?.message("Property found on  enumPath: $enumPath does not contain reference configuration on bean: ${modelBean.beanName}")

                model = colProp.ref.selectModel?.build() ?: ((EnumMemoryEntity) applicationContext.getBean('enumMemoryEntity')).model
                entityIdField = model.entityIdProperty.propertyId ?: 'code'
            } else {

                DslModelItem colProp = modelBean.dslModelItem.path(enumPath)
                Assert.notNull(colProp)?.message("Model not found on enumPath: $enumPath on parent repository: ${parentRepository.beanName}")

                if (colProp instanceof DslArray &&
                        colProp.items instanceof DslObject) {
                    model = colProp.items.asObject()
                } else if (colProp instanceof DslObject &&
                        colProp.additionalProperties instanceof DslObject) {
                    // maybe later support for colProp.additionalProperties instanceof DslOneOf )
                    model = colProp.additionalProperties.asObject()
                } else {
                    throw new IllegalArgumentException('Inner enumPath is nor array either object with additional properties on path:' + enumPath + ' repository: ' + beanName)
                }
                Assert.notNull(model.uniqueIdProperty)?.message('unique id property is required in inner model on path:' + enumPath + ' repository: ' + beanName)
                entityIdField = model.uniqueIdProperty.propertyId
                Assert.notNull(parentIdField())?.message('parentId property is required in inner model on path:' + enumPath + ' repository: ' + beanName)
                parentRepository.subscribeOnDataChange(this)
            }
        }

        super.afterPropertiesSet()
        typedEnumCache = enumCacheService.register(this)
 // lazy load       findCache().find(beanName)

    }

    String getEnumPath() {
        return enumPath
    }

    void setEnumPath(String enumPath) {
        this.enumPath = enumPath
        repositoryId ?: StringUtils.substringAfter(enumPath,'.')
    }

    @Override
    TypedEnumCache<MapExt> cache() {
        return typedEnumCache
    }

    String displayNameField() {
        return 'name'
    }
    /**
     * By convention return property name.
     * If name property does not exists then this method must be overriden
     * @param entity
     * @return
     */
    @Override
    String displayName(MapExt entity) {
        //TODO: check localized string data type
        if ( entity instanceof Map ) {
            Object res = entity.get(displayNameField())
            return (String)res
        }
        return entity.toString()
    }

 /*   @Override
    boolean securityFilter(Object entity) {
        return true
    }
*/
    @Override
    void onDataChanged ( PersistAction action , MapExt entity) {
        super.onDataChanged(action, entity)
        typedEnumCache.release()
    }

    @Override
    TraversableTypedEnumCache<MapExt> findCache() {
        return (TraversableTypedEnumCache<MapExt>)cache()
    }

    @Override
    EntityFinder findDb() {
        return find()
    }

    @Override
    void forEach(Consumer<? super MapExt> block) {
        find().forEach(block)
    }

    @Override
    EntityFinder find() {
        TransactionContext tctx = tctx()
        return new CoreEntityFinder( tctx.getEntityManager().repositoryManager(this) )
    }

    @Override
    String getPkIndexName() {
        return null
    }

    @Override
    MapExt getByEntityId(Object entityId, Bson filter = null, Bson projection = null, boolean caching = false) {

        if ( !entityId ) //compatible behaviour with DB getByEntityId
            return null

        MapExt result = findCache().find(entityId)

        if ( result != null && filter ) {
            Predicate<MapExt> predicate = bsonPredicate.create(filter)

            if ( !predicate.test(result))
                return null
        }
        return  result
    }

    @EventListener(ApplicationReadyEvent.class)
    def onApplicationReadyEvent(){
        if(exportData){
            findInternal()
        }
    }

    protected EntityFinder findInternal() {
        List<MapExt> collection = loadData()
        if ( persister != null && exportData) {
            persister.save(repositoryId, collection)
        }

        return new CoreEntityFinder(bsonPredicate, collection )
    }

    protected List<MapExt> loadData() {
        List<MapExt> entities
        if (extensionBean != null )
            entities  = extensionBean.loadData()

        if ( repositoryData != null )
            entities = repositoryData

        if ( entities == null )
            return []

        TransactionContext tctx = tctx()
    //    transform(entities)
        for ( item in entities) {
            applyReadRules(item, new FindOptions(), tctx)
        }

        return entities

    }

    /**
     * Executed when enum cache loads data
     * @return
     */

    void reloadModel() {
        if ( reloadCache ) {
            //reinit model bean when cache is reloaded
            modelBean?.afterPropertiesSet()
        } else
            reloadCache = true
    }

    Traversable<MapExt> doLoad() {
        if (enumPath != null) {
            repositoryData = initData()
        } else {
            List<? extends Map> data = modelBean.data()
            if (data != null) {
                repositoryData = []
                for (item in data)
                    repositoryData.add(item instanceof MapExt?(MapExt)item:MapExt.create(modelBean.model, (Map)item))
            }
        }
        return findInternal()
    }

/*    @Override
    String entityId(MapExt mapExt) {
        return entityId(mapExt)
    }*/

    @Override
    Traversable<MapExt> load() {
        return new Traversable<MapExt>(){
            @Override
            void forEach(Consumer<? super MapExt> block) {
                doLoad().forEach(block)
            }
        }
    }

    @Override
    EntityFinder findByEntityIds ( Iterable entityIds ) {
        return this.find().lookupEntityIds(entityIds).trackChanges(false).cacheAdd(false)
    }

    @Override
    boolean loadAfterRelease() {
        return true
    }
//
//    void applyInvalidateEntity (MapExt entity, MapExt original, FrameworkException ex, TransactionContext tctx ) {
//
//    }

    @Override
    List<CacheIndex<MapExt, Object>> indexes() {
        return model().cacheIndexes()
    }

    @Override
    String getTag(MapExt entity) {
        return revisionId(entity)?:''
    }

    @Override
    boolean isValid(MapExt entity) {
        RevisionUtils.isValid(entity)
    }

    @Override
    String uniqueId(MapExt mapExt) {
        Object k = entityId(mapExt)
        if(k == null){
            throw new RuntimeException("uniqueId for "+mapExt+" is null")
        }
        if(k instanceof String) {
            return k
        }
        return k.toString()
    }

    @Override
    String subCollectionName(DslSubCollection subCollection) {
        return super.collectionName
    }

    @Override
    String tempTableName( String baseName) {
        return baseName
    }

}
