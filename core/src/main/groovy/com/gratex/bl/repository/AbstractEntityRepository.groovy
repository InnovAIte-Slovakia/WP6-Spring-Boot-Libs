package com.gratex.bl.repository

import com.gratex.bl.application.ApplicationEnvironment
import com.gratex.bl.dsl.*
import com.gratex.bl.exception.FrameworkException
import com.gratex.bl.exception.code.ValidationExceptions
import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.RuleContext
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.events.Event
import com.gratex.bl.interfaces.persistence.EntityFinder
import com.gratex.bl.interfaces.persistence.SequenceService
import com.gratex.bl.model.EntityModel
import com.gratex.bl.object.ListExt
import com.gratex.bl.object.MapExt
import com.gratex.bl.util.*
import com.mongodb.client.MongoCollection
import com.mongodb.client.model.Filters
import groovy.transform.CompileStatic
import org.bson.Document
import org.bson.conversions.Bson
import org.springframework.beans.factory.annotation.Autowired

import java.time.Duration

@CompileStatic
abstract class AbstractEntityRepository extends CoreEntityRepository {

    @Autowired
    SequenceService sequenceService

    boolean batchSkipHistory

    ApplyRulesTraverse applyRules
    ApplyRulesTraverse applyValidations
    Duration historyRetention

    AbstractEntityRepository() {}

    AbstractEntityRepository(EntityModel modelBean) {
        super(modelBean)
    }

    @Override
    EntityFinder findByEntityIds ( Iterable entityIds ) {
        return this.find().lookupEntityIds(entityIds).trackChanges(isTransactionScope()).cacheAdd(true)
    }

    void copyPropertyId(MapExt map, MapExt originalMap) {
        DslObject objType = map.getModel()
        if ( objType.itemIdGenerated != null )
            map.put ( objType.itemIdGenerated.propertyId, originalMap.get(objType.itemIdGenerated.propertyId))

    }

    String toSimplePath(String path) {
        if ( path.startsWith('$.'))
            path = path.substring(2)
        path.replaceAll( '\\[\\d+]', '')
    }

    @Override
    boolean generatePropertyId(MapExt map, EntityContext ctx){
        DslObject objType = map.getModel()
        if ( objType.itemIdGenerated != null && map.get(objType.itemIdGenerated.propertyId) == null) {
            if ( objType.itemIdGenerated.type == DslType.ObjectId ) {
                map.put(objType.itemIdGenerated.propertyId, generateObjectId())
                return true
            }
            if ( objType.itemIdGenerated.type == DslType.Long || objType.itemIdGenerated.type == DslType.Int) {
                String seqName = objType.subCollection != null ?
                        subCollectionName( objType.subCollection ) :  //case subcollection exists
                        (beanName + (ctx ==null ?'': '-' + toSimplePath(ctx.path)))  // case json data

                if ( objType.itemIdGenerated.type == DslType.Int ) {
                    Integer nextId = (Integer)sequenceService.getNextSequence(seqName)
                    map.put(objType.itemIdGenerated.propertyId, nextId)
                } else {
                    Long nextId = sequenceService.getNextSequence(seqName)
                    map.put(objType.itemIdGenerated.propertyId, nextId)
                }
                return true
            }
        }
        return false

    }

    @Override
    void afterPropertiesSet() {
        super.afterPropertiesSet()

        this.applyRules = new ApplyRulesTraverse(model(), this, DslRuleType.saveRule, true,(RuleContext ctx) -> {
                Object value = ctx.value
                DslModelItem meta = ctx.meta
                if (value instanceof MapExt && !value.isEmpty() && ( meta instanceof DslObject || meta instanceof DslOneOf )) {

                    DslObject metaObj = meta instanceof DslOneOf?meta.findType(value):meta.asObject()

                    Object parent = ctx.parent
                    if (parent instanceof ListExt) {
                        if (generatePropertyId(value,ctx)) {
                            parent.addLookupId(value)
                        }
                    } else if (parent instanceof MapExt ) {

                        int level = 0
                        if ( metaObj.subCollection != null) {
                            int maxLevel = ctx.size()
                            DslModelItem parentFkMeta
                            do {
                                level++
                                parentFkMeta = ctx.meta(level)

                            } while ((parentFkMeta instanceof DslOneOf || (parentFkMeta instanceof DslObject && parentFkMeta.subCollection == null)) && level < maxLevel - 1)

                            if (ctx.originalValueMap != null)
                                copyPropertyId(value, ctx.originalValueMap)

                            MapUtils.applyParentFk(value, parent)
                            if (level > 0) {
                                MapExt parentFk = ctx.parentMap(level)
                                if (parent !== parentFk)
                                    MapUtils.applyParentFk(value, parentFk)
                            }
                        }

                        generatePropertyId(value,ctx)
                    }
                    RuleUtils.applySaveRulesProperties(ctx)

                    //generate revisionId for sub entities when created
                    MapExt map = ctx.valueMap
                    Map<String,DslModelItem> props = metaObj.objectProperties
                    if ( props != null && ctx.size() > 0 && props.containsKey('_revision') ) {
                        RevisionUtils.setRevisionId(
                                map,
                                generateObjectId(),
                                false,
                                ctx.transactionContext)
                    }
                    //if sub collection find the nearest id property on parent. Only single column properties are supported
 /*                   if ( meta.subCollection && meta.parentIdProperty != null) {
                        for ( int i = 1 ;; i++ ) {
                            DslModelItem parentMeta = ctx.meta(i)
                            if ( parentMeta instanceof DslObject ) {
                                DslProperty parentIdProp = parentMeta.uniqueIdProperty
                                if ( parentIdProp != null ) {
                                    Object parentIdVal = ctx.parentMap(i).get(parentIdProp.propertyId)
                                    map.put( meta.parentIdProperty.propertyId, parentIdVal )
                                    break
                                }
                            }
                        }
                    }*/
                } else if (value instanceof ListExt && meta instanceof DslArray && !value.isEmpty() ) {
                    //generate item id for auto-generated array ids
                    ListExt<MapExt> list = (ListExt<MapExt>)value
                    for ( map in list) {
                        if (generatePropertyId(map, ctx))
                            list.addLookupId(map)
                    }
                }
                //collect all changed dmsIds to commit on transaction context
                else if ( meta instanceof DslProperty && value != null && value != ctx.originalValue) {
                    if ( meta.dmsId ) {
                        MapExt entity = ctx.entity
                        Set commitDmsIds = (Set)ctx.transactionContext.get(this,entity,'commitDmsIds')

                        if (commitDmsIds == null) {
                            commitDmsIds = new HashSet()
                            ctx.transactionContext.set(this,entity,'commitDmsIds',commitDmsIds)
                        }
                        commitDmsIds.add(value)
                    }
                }

        })
        this.applyRules.preOrderClosureEval = true

        this.applyValidations = new ApplyRulesTraverse(model(), this, DslRuleType.saveValidation, true, (RuleContext ctx) -> {
                DslModelItem meta = ctx.meta
                if ( meta == null ) {
                    if (!ctx.additionalPropertiesAny)
                        throw new FrameworkException(ValidationExceptions.MODEL_UNWANTED_PROPERTY_ERROR,
                                [
                                        path      : ctx.path,
                                        repository: name,
                                        entityId  : entityId((MapExt)ctx.entity)
                                ],null,
                                ctx.name, ctx.path)
                    return
                }

                ValidationUtils.validateRequired(ctx, this, false)
                if ( meta.additionalPropertiesRef != null )
                    ValidationUtils.validateAdditionalPropertyEnum (ctx, meta.additionalPropertiesRef ,false)
                if ( meta instanceof DslProperty )
                    ValidationUtils.validateEnum(ctx, meta.ref , false)

                if ( meta.indexes != null ) {
                    for ( index in meta.indexes ) {
                        if ( index.applicationUniqueCheck) {
                            String prefix
                            int i = ctx.meta instanceof DslProperty ? 1 : 0
                            for ( ; i < ctx.size() ; i++ ) {
                                Object parent = ctx.parent(i)
                                if ( parent instanceof MapExt && parent.getModel().subCollection != null ) {
                                    DslObject subModel = parent.getModel()
                                    DslSubCollection subCollection = subModel.subCollection

                                    MongoCollection<Document> col = ApplicationEnvironment.clientFactory
                                            .getCollection(subCollectionName(subCollection), subModel)
                                    Bson filter
                                    Object values
                                    if ( meta instanceof DslProperty) {
                                        if ( ctx.value != ctx.originalValue ) {
                                            filter = Filters.eq(prefix == null?meta.propertyId:prefix + '.' + meta.propertyId, ctx.value)
                                            values = ctx.value
                                        }
                                    } else {
                                        List<Bson> andClause = []
                                        List vals = []
                                        boolean changed
                                        MapExt mapExt = ctx.valueMap
                                        MapExt origExt = ctx.originalValueMap
                                        for ( field in index.fields.keySet()) {
                                            Object val =  mapExt[field]
                                            Object orig
                                            if ( origExt != null )
                                                orig = origExt[field]
                                            if ( val != orig )
                                                changed = true
                                            andClause.add ( Filters.eq(prefix == null?field:prefix + '.' + field,val))
                                            vals.add(val)
                                        }

                                        values = vals
                                        if ( !changed)
                                            filter = null
                                        else
                                            filter = Filters.and(andClause)
                                    }

                                    if ( filter != null ) {
                                        Bson validityFilter = validityFilter()
                                        long count = col.countDocuments(validityFilter==null?filter:Filters.and ( filter, validityFilter))
                                        //TODO: count docs in entity cache.
                                        if (count > 0) {
                                            throw new FrameworkException(ValidationExceptions.UNIQUE_INTEGRITY_ERROR,
                                                    [ruleContext: 'save',
                                                     repository : this,
                                                     path       : ctx.path,
                                                     index      : index.fields ?: index.propertyId
                                                    ],null,
                                                    values)
                                        }
                                    }

                                    break
                                } else {
                                    String prop = ctx.meta(i).propertyId
                                    prefix = prefix == null?prop: prop + '.' + prefix
                                }
                            }
                        }
                    }
                }
   //TODO:uncomment when ready             ValidationUtils.validateUniqueItemId(ctx, false)

                //2. check decimal numbers precision
                //3. check string regular expressions

        })

    }

    void addCommitDmsIdEvent(MapExt entity, TransactionContext ctx) {

        Set commitDmsIds = (Set)ctx.get(this,entity,'commitDmsIds')
        if ( commitDmsIds ) {
            addEvent( entity,
                    new Event (
                            maxRetryCount : Integer.MAX_VALUE,
                            beanName: 'dmsDocumentCommitHandler',
                        //    repository : beanName,
                            parameters: [
                                    commitDmsIds : commitDmsIds
                            ]
                    ),
                    ctx )
            ctx.set(this,entity,'commitDmsIds',null)
        }
    }

    @Override
    String getNextSequence(String formatString) {
        return sequenceService.getNextSequence(repositoryId, formatString)
    }

    @Override
    Long getNextSequence() {
        return sequenceService.getNextSequence(repositoryId)
    }

    @Override
    String subCollectionName(DslSubCollection subCollection) {
        if ( subCollection == null || subCollection.name == null )
            return collectionName
        if ( subCollection.global )
            return subCollection.name
        else
            return collectionName + '.' + subCollection.name
    }

    @Override
    String getNextSequence(String formatString, def subSequence) {
        long seqNumber = sequenceService.getNextSequence(repositoryId + '#' + subSequence.toString())
        return String.format(formatString, subSequence, seqNumber)
    }

    void adjustCreate( Map entity ){
    }

    void beforePersist(EntityContext ctx) {
        //dafault is empty method for read only repositories
    }

    void handleBeforePersist(EntityContext ctx) {
      //  try {
/*            if ( ctx.isNew() ) {
                //remove temporal revision data due to validation failure.
                //new revision data will be calculate soon
                Map map = ctx.entity
                map.remove('_revision')
            }*/
            this.beforePersist(ctx)
            //save context warnings if warning occurred during save rules
            applyWarnings(ctx)
            //remove empty warnings due to bug in previous FW versions
            ListExt<MapExt>warnings = ctx.entity.list('_warnings')
            if ( warnings != null && warnings.isEmpty())
                ctx.entity.remove('_warnings')

/*        } catch (FrameworkException ex) {
            if ( ctx.original != null && ex.clientError) {
                ctx.transactionContext.entityManager.invalidateEntity(ctx, ex)
            }
            //for bulk mode do not throw ex but save invalidated entity
            if ( !ctx.transactionContext.entityManager.bulkMode)
                throw ex
        }*/
    }


    @Override
    ListExt<MapExt> events(MapExt entity, TransactionContext ctx) {
        if (!isNew(entity, ctx)) {
            boolean loaded = entity.load('_events', entity)
            entity.initLoaded('_events', true)
            ListExt<MapExt> events = entity.list('_events')
            MapExt original = original(entity, ctx)
            if (original != null) {
                original.initLoaded('_events', true)
                if (loaded) {
                    if (events != null) {
                        ListExt<MapExt> originalEvents = original.makeList('_events')
                        originalEvents.clear()
                        originalEvents.addAll(CloneUtils.clone(events))
                    }
                }
            }
            return events
        } else {
            entity.initLoaded('_events', true)
            return entity.list('_events')
        }


        //TODO:
        // get events lazy from event repo , remove FK field entityId
        // inject events to original entity
        // on entity update store events by

    }

    void mergeUpdateColumns (MapExt dbDiff, Set<String> columns, String prefix ) {}

/*
    protected T getByEntityId(String entityId, Bson filter, Bson projection, boolean caching, boolean trackChanges, boolean history = false) {
        if ( trackChanges ) {
            TransactionContext ctx = tctx()
            RepositoryManager<T> manager = ctx.getEntityManager().repositoryManager(this)
            T entity = manager.get(entityId)
            if (entity) {
                if ( filter != null ){
                    Predicate predicate = bsonPredicate.create(filter)

                    if (!predicate.test(entity))
                        return null
                }
                if ( !manager.trackChanges(entity, BsonUtils.propertyListFromBson(projection)))
                    return entity
            }
        }

        EntityFinder<T> finder = entityIdClause(entityId)
        if (filter != null)
            finder.filter(filter)

        if (projection != null) {
            finder.projection(projection)
        }

        finder.history(history)

        finder.caching(caching).trackChanges(trackChanges)

        finder.first()
    }
*/

/*    @Override
    T trackEntity(String entityId, Bson filter, Bson projection) {
        return getByEntityId(entityId, filter, projection, true, true)
    }

    @Override
    List<T> getByEntityIds ( Iterable<String> entityIds ) {
        return getByEntityIds(null, entityIds)
    }
    @Override
    List<T> getByEntityIds ( Bson projection, Iterable<String> entityIds ) {
        findByEntityIds(entityIds).projection(projection).toArray()
    }*/
}
