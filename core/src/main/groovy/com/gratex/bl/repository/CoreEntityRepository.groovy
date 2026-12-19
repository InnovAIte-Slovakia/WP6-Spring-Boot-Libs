package com.gratex.bl.repository


import com.gratex.bl.application.ApplicationEnvironmentStatic
import com.gratex.bl.context.ReadContext
import com.gratex.bl.dsl.DslArray
import com.gratex.bl.dsl.DslModelItem
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.dsl.DslProperty
import com.gratex.bl.dsl.DslRuleType
import com.gratex.bl.exception.AdditionalInfoException
import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.events.Event
import com.gratex.bl.interfaces.events.EventRef
import com.gratex.bl.interfaces.events.EventService
import com.gratex.bl.interfaces.events.RepositoryEventService
import com.gratex.bl.interfaces.persistence.*
import com.gratex.bl.interfaces.service.GetOptions
import com.gratex.bl.model.EntityModel
import com.gratex.bl.object.ListExt
import com.gratex.bl.object.MapExt
import com.gratex.bl.observability.ObservabilityProvider
import com.gratex.bl.observability.ObservabilityUtils
import com.gratex.bl.rql.mongo.LookupIn
import com.gratex.bl.rql.mongo.LookupOut
import com.gratex.bl.util.*
import com.gratex.bl.utils.Pair
import com.gratex.bl.utils.filters.BsonPredicate

import com.mongodb.client.model.Filters
import com.mongodb.client.model.UpdateOptions
import com.mongodb.client.result.DeleteResult
import com.mongodb.client.result.UpdateResult
import groovy.transform.CompileStatic
import org.apache.commons.lang3.exception.ExceptionUtils
import org.bson.Document
import org.bson.conversions.Bson
import org.bson.types.ObjectId
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.BeanNameAware
import org.springframework.beans.factory.InitializingBean
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.ApplicationContext

import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

import static com.mongodb.client.model.Filters.and
import static com.mongodb.client.model.Filters.eq

@CompileStatic
abstract class CoreEntityRepository implements EntityRepository , InitializingBean , BeanNameAware{

    protected static Logger log = LoggerFactory.getLogger(EntityRepository)

    @Value('${application.debug.events.local:false}')
    boolean localServerEvents

    @Autowired
    HostInfoProvider hostInfoProvider

    @Autowired
    BsonPredicate bsonPredicate

    EntityModel modelBean
    List<String> modules

    Map filter

    @Autowired
    RepositoryEventService repositoryEventService

    String modelPath
    DslObject model

    String repositoryId
    String beanName
    String entityIdField
    int queryMaxLimit = 0
    int batchPageSize = 500
    int bulkInsertSize = 0

    private int sequenceNumber = 0
    boolean externalModel = false

    boolean deleteAsInvalidate = false

    @Autowired
    ApplicationContext applicationContext

    @Autowired
    EventService eventService

    @Autowired
    ObservabilityProvider observabilityProvider

    @Autowired
    EntityRepositoryPageSizeLimiter pageSizeLimiter

    Boolean processEvents

    List<String> requiredProjection

    List<EntityRepository> subscribeOnDataChange

    List<String> resourceBundles

    /**
     * Configurable closure to provide sub entity from main entity. If subEntity does not exists then closure
     * has to createJson/initialize sub entity property as empty Map. If context is createJson should be tested using ctx.isNew()
     *
     * The business logic code will automatically work in scope of subordinate entity
     * In closure entity context contains property subordinateId that should be used to provide sub entity
     */
    EntityRepositoryExtension extensionBean

    CoreEntityRepository() {
        this (null)
    }

    CoreEntityRepository(EntityModel modelBean) {
        this.modelBean = modelBean
     }

    void setBeanName(String name) {
        beanName = name
    }

    @Override
    String getCollectionName() {
        return beanName
    }

    @Override
    String translate( String translationId, TransactionContext ctx) {
        LocalizationUtils.translate(resourceBundles, translationId, ctx.language)
    }

/*
    @Override
    <V> V withTransaction( int isolationLevel, Callable<V> block) {
        block.call()
    }

    @Override
    <V> V withScope( int isolationLevel, Callable<V> block) {
        block.call()
    }
*/

    @Override
    void afterPropertiesSet() {

        if ( !this.repositoryId ) {
            this.repositoryId = beanName
        }

        if ( modules != null && modelBean != null) {
            if (modelBean.modules == null)
                modelBean.modules = new HashSet<>()

            modelBean.modules.addAll(modules)
        }

        model()

        this.entityIdField = model().uniqueIdProperty?.propertyId
        this.externalModel =  model().path('_revision') == null

    }

 /*   String getTag(MapExt entity) {
        return revisionId(entity)?:''
    }
*/
    @Override
    TransactionContext tctx() {
        applicationContext.getBean(TransactionContext.class)
    }

    @Override
    String getName() {
        return beanName
    }

    @Override
    String objectNameLiteral( String objectName ) { return objectName }

    @Override
    Pair<Bson, Bson> splitQueryByFields(Bson query, List<String> fields) {
        return QueryUtils.splitQueryByFields(query,fields)
    }

    @Override
    boolean trackChanges(MapExt entity, Bson projection, TransactionContext ctx ) {
        ctx.getEntityManager().repositoryManager(this)
                .trackChanges(entity, BsonUtils.propertyListFromBson(model(), !ctx.isTransactionScope(), projection) )
    }

    @Override
    boolean trackChanges(MapExt entity, TransactionContext ctx ) {
        ctx.getEntityManager().repositoryManager(this)
                .trackChanges(entity, null )
    }

    @Override
    MapExt original(MapExt entity, TransactionContext ctx) {
        ctx.getEntityManager().repositoryManager(this).original(entity)
    }

    @Override
    boolean isNew(MapExt entity, TransactionContext ctx) {
        ctx.getEntityManager().repositoryManager(this).isNew(entity)
    }

    @Override
    boolean isDeleted(MapExt entity, TransactionContext ctx) {
        !RevisionUtils.isValid(entity) || ctx.getEntityManager().repositoryManager(this).isDeleted(entity)
    }

    void applyPersist(EntityContext ctx) {}

    void applyDelete(EntityContext ctx) {}

    void applyPurge(EntityContext ctx) {}

    void applyWarnings(EntityContext ctx) {
        if (ctx.warnings != null && !ctx.warnings.isEmpty()) {
            MapExt entity = ctx.entity
            ListExt<MapExt>warnings = entity.makeList('_warnings')
            for ( warning in ctx.warnings)
                warnings.addMap(warning)
            ctx.warnings.clear()
        }
    }

    @Override
    void insert(EntityContext ctx) {
        applyPersist(ctx)
        ctx.transactionContext.getEntityManager().insert(ctx)
    }

    @Override
    void update(EntityContext ctx) {
        applyPersist(ctx)
        ctx.transactionContext.getEntityManager().update(ctx)
    }


    @Override
    void delete(EntityContext ctx) {
        applyDelete(ctx)
        ctx.transactionContext.getEntityManager().delete(ctx)
    }

    @Override
    void purge(EntityContext ctx) {
        applyPurge(ctx)
        ctx.transactionContext.getEntityManager().purge(ctx)
    }

    DeleteResult  deleteManyExecute( Bson filter, int top) {
        return null
    }

    String deleteManyQueryStr( Bson filter, DeleteResult result ) {
        return "delete col: " + collectionName + " filter: " + filter
    }

    @Override
    long deleteMany ( Bson filter ) {
        deleteMany(filter, -1)
    }

    @Override
    long deleteMany ( Bson filter, int top ) {

        long startTime = System.currentTimeMillis()
        DeleteResult result = deleteManyExecute( filter, top)
        if ( result == null)
            return 0

        ObservabilityUtils.intCounter(ApplicationEnvironmentStatic.applicationGroup + '_deleted_rows', [
                'operation': 'delete-many',
                'collection': collectionName,
                'query-name' :collectionName + '-delete-many'
        ], result.deletedCount )

        long elapsed = System.currentTimeMillis() - startTime
        ObservabilityUtils.timer(ApplicationEnvironmentStatic.applicationGroup + '_delete_duration',[
                'operation': 'delete-many',
                'collection': collectionName,
                'query-name' :collectionName + '-delete-many'
        ],elapsed, TimeUnit.MILLISECONDS)

        if (elapsed > 5000){
            log.warn("SLOW Delete query time: $elapsed , collection: ${collectionName} , repository: ${this.beanName} , deleteMany: ${result.deletedCount} , query: ${deleteManyQueryStr(filter,result)}")
        }else{
            if ( log.isInfoEnabled())
                log.info("Delete query time: $elapsed , collection: ${collectionName} , repository: ${this.beanName} , deleteMany: ${result.deletedCount} , query: ${deleteManyQueryStr(filter,result)}")
        }

        return result.deletedCount
    }

    UpdateResult  updateManyExecute(Bson filter, Bson update, UpdateOptions updateOptions) {
        return null
    }

    String updateManyQueryStr( Bson filter, Bson update, UpdateResult result ) {
        return "update col: " + collectionName + " filter: " + filter + " update: " + update
    }


    @Override
    long updateMany ( Bson filter, Bson update, UpdateOptions updateOptions = null ) {

        long startTime = System.currentTimeMillis()
        UpdateResult result = updateManyExecute( filter, update, updateOptions)
        if ( result == null)
            return 0

        ObservabilityUtils.intCounter(ApplicationEnvironmentStatic.applicationGroup + '_updated_rows', [
                'operation': 'update-many',
                'collection': collectionName,
                'query-name' :collectionName + '-update-many'
        ], result.matchedCount )

        long elapsed = System.currentTimeMillis() - startTime
        ObservabilityUtils.timer(ApplicationEnvironmentStatic.applicationGroup + '_update_duration',[
                'operation': 'update-many',
                'collection': collectionName,
                'query-name' :collectionName + '-update-many'
        ],elapsed, TimeUnit.MILLISECONDS)

        if (elapsed > 5000){
            log.warn("SLOW Update query time: $elapsed , collection: ${collectionName} , repository: ${this.beanName} , updateMany: ${result.matchedCount}")
        }else{
            if ( log.isInfoEnabled())
                log.info("Update query time: $elapsed , collection: ${collectionName} , repository: ${this.beanName} , updateMany: ${result.matchedCount}")
        }

        return 0
    }

    String validField() {
        '_revision.valid'
    }

    @Override
    Bson validityFilter() {
        ( !deleteAsInvalidate || externalModel) ?null:eq(validField(),true)
    }

    @Override
    Bson securityFilter(TransactionContext tctx) {
        return extensionBean?.securityFilter(tctx)
    }

    @Override
    Bson requiredFilter(TransactionContext tctx) {
        Bson result
        if ( filter != null )
            result = new Document(filter)

        Bson requiredFilter = extensionBean?.requiredFilter(tctx)
        if ( filter != null && requiredFilter != null) {
            return Filters.and( result, requiredFilter)
        } else if ( requiredFilter != null )
            return requiredFilter

        return result
    }

    @Override
    abstract EntityFinder find()

    boolean isTransactionScope() {
        TransactionContext ctx = tctx()
        ctx.isTransactionScope()
    }

    @Override
    MapExt getByEntityId(Object entityId, Bson filter = null , Bson projection = null) {
        if ( entityId == null )
            return null

        findByEntityId ( entityId ).filter(filter).projection(projection).first()
    }

    @Override
    MapExt trackEntity(Object entityId, Bson filter = null, Bson projection = null, boolean securityFilter = true) {
        if ( entityId == null )
            return null

        findByEntityId ( entityId ).filter(filter).projection(projection)
                .cacheAdd(true)
                .securityFilter(securityFilter)
                .trackChanges(true).first()
    }

    EntityFinder findByEntityId ( Object entityId ) {
        if ( entityId == null )
            return null

        return findByEntityIds(Arrays.asList(entityId))
    }

    @Override
    List<MapExt> getByEntityIds ( Iterable entityIds ) {
        return getByEntityIds(null, entityIds)
    }

    @Override
    List<MapExt> getByEntityIds ( Bson projection, Iterable entityIds ) {
        EntityFinder finder = findByEntityIds ( entityIds ).projection(projection)
        finder.toArray()
    }

    @Override
    EntityFinder find(Bson query) {
        return find().filter(query)
    }

    @Override
    EntityFinder find(AnyQuery query) {
        return find().query(query)
    }

    @Override
    <T> T entityId(MapExt entity) {
        T result = (T)entity.get(entityIdField())
        if ( result == null && entity.getModel().entityIdProperty?.identity )
            return System.identityHashCode(entity) as T
        return result
    }

    @Override
    String entityIdField() {
        if ( !entityIdField )
            throw new IllegalStateException( 'Entity model does not contain entityId field')
        return entityIdField
    }

    EntityFinder entityIdClause(Object entityId) {
        return find(eq(this.entityIdField(), entityId))
    }

    @Override
    MapExt revision(MapExt entity) {
        return (MapExt)entity._revision
    }

//    @Override
//    //TODO: change it to return value
//    void transform ( List<MapExt> entities) {
//        if (extensionBean != null )
//            extensionBean.transform(entities)
//    }

    @Override
    void applyReadRules( MapExt entity , GetOptions options, TransactionContext tctx){
        DslObject contextModel = this.model()
        if ( !contextModel.readRulesRecursive)
            return

        ReadContext ctx = new ReadContext(
                transactionContext: tctx?:this.tctx(),
                model: contextModel,
                options: options,
                rootEntity: null,
                service : null,
                repository: this,
                entity: entity

        )

        ApplyRulesTraverse applyRules = new ApplyRulesTraverse(contextModel, ctx.repository, DslRuleType.readRule, false, null )
        applyRules.apply(ctx, (MapExt) ctx.entity)

    }

    @Override
    DslObject model() {
        if (model == null) {
            if ( modelPath == null )
                this.model = this.modelBean.model
            else
                this.model = this.modelBean.model.pathItems(modelPath).asObject()
        }
        return this.model
    }

    @Override
    Map<String,DslModelItem> properties() {
        model().objectProperties
    }

/*    MapExt modifiedInfo (MapExt parent, String property, TransactionContext ctx ) {

        LocalDateTime modified = ctx.getTransactionTime()
        String user = ctx.getCurrentUser()

        MapExt info = parent.makeMap(property)
        info.date = modified

        if ( user != null) {
            info.user = user
        }
        info

    }*/

    @Override
    void setNewRevisionId(MapExt entity, TransactionContext tctx) {
        def newRevision = generateRevisionId(entity)
        Map revision = (Map) entity['_revision']
        revision.revisionId = newRevision
        if (tctx.httpContext)
            revision.wsRevisionId = newRevision
    }

    @Override
    void initNewEntity(MapExt entity, TransactionContext ctx) {
        setSystemFields( entity, true, false, ctx, true )
    }

    void setSystemFields(MapExt entity, boolean valid, boolean subEntityMode, TransactionContext ctx,  boolean initEntity ) {
        if (externalModel)
            return

        //cannot change revision and modified info from events but only from rest thread call

        MapExt revision = entity.map('_revision')
        if (revision == null) {
            revision = entity.makeMap('_revision')
            RevisionUtils.modifiedInfo(revision,'created', ctx)
        }

        if ( revision.valid == null || !valid)
            revision.valid = valid

        revision.transactionId = ctx.getTransactionId()

        // only primary entity is really updated, other entities in transaction are updated via event processing
        // their revision is generated lazy
        // during background event evaluation of primary entity revision is not changed to prevent stale updates
        // during event evaluation only events are removed and some calculated properties can be set
        // calculated properties are not changed by end user so stale update check is not needed
        if (valid && !initEntity) {
            // !ctx.entityManager.bulkOptions?.evalEvents   -  removed this condition as it was replaced with wsRevisionId mechanism

            ObjectId rid = generateRevisionId(entity)
            revision.revisionId = rid
            if (ctx.httpContext != null && !subEntityMode)
                revision.wsRevisionId = rid
        }

        //set modified only for UI requests
        if (ctx.httpContext != null || !revision.containsKey('modified'))
            RevisionUtils.modifiedInfo(revision, 'modified', ctx)

        //TODO: maybe set other modified date for all processes including system batches + events.
        revision.caller = ctx.callerName

    }

    @Override
    MapExt clone (MapExt entity) {
        return CloneUtils.clone(entity)
    }

    void insertOne(MapExt entity, TransactionContext tctx) {}
    void updateOne(MapExt entity, MapExt original , boolean valid, TransactionContext tctx) {}
    void deleteOne(MapExt entity, TransactionContext tctx) {}

    @Override
    MapExt convertByModel(Map entity, TransactionContext ctx){
        //memory read only data are already converted
        return MapExt.create(model(),entity)
    }

    String revisionIdField() {
        '_revision.revisionId'
    }

    ObjectId revisionId(MapExt entity) {
        RevisionUtils.revisionId(entity)
    }

    Bson uniqueIdClause(MapExt entity) {
        Bson uniqueIdClause = eq(this.entityIdField(), entityId(entity))
        ObjectId revisionId = revisionId(entity)
        revisionId!=null?and(uniqueIdClause,eq(revisionIdField(),revisionId)):uniqueIdClause
    }

    @Override
    ObjectId generateObjectId() {
        new ObjectId()
    }

    @Override
    ObjectId generateRevisionId (MapExt entity ) {
        return generateObjectId()
    }

    @Override
    Long getNextSequence() {
        return this.sequenceNumber++
    }


    @Override
    String getNextSequence(String formatString) {
        return String.format( formatString, this.sequenceNumber++ )
    }

    @Override
    String getNextSequence( String formatString, def subSequence) {
        return String.format( formatString, subSequence, this.sequenceNumber++ )
    }

    @Override
    LookupOut lookup(LookupIn lookupIn){
       null
    }

    @Override
    String modelPath( DslObject optionsModel, String path) {
        DslModelItem propModel = optionsModel.path(path)
        if (propModel == null) {
            List<String> colPath = StringUtils.split(path,'.')
            for (int c = colPath.size() - 1; c > 0; c--) {
                String subPath = colPath.subList(0, c).join('.')
                propModel = optionsModel.path(subPath)
                if (propModel instanceof DslProperty && propModel.asProperty().ref != null) {
                    return subPath
                }
            }
            log.warn("Property ${path} not found in model in repository ${beanName}")
        }
        return path
    }

    @Override
    MapExt addEvent(MapExt entity, Event event, TransactionContext tctx) {

        Assert.notNull(event.beanName)?.message('event.bean')

        LocalDateTime execTime = event.executionTime ?: tctx.getTransactionTime()

        Assert.notNull(execTime)?.message('event.bean')

        String runAs
        if (event.runAsCurrentUser)
            runAs = tctx.currentUser
        else if (event.runAs)
            runAs = event.runAs

        Map<String, Object> spanContextMap = new HashMap<String, Object>()
        observabilityProvider.injectContextToEventMap(spanContextMap)

        DslArray eventModel = model().pathArray('_events')
        Assert.notNull(eventModel)?.message('Repository model does not contain _events submodel')
        Map map = [
                eventId       : event.eventId ?: generateObjectId(),
                transactionId : tctx.getTransactionId(),
                priority      : event.priority ?: 0,
                executionTime : execTime,
                nextRetryTime : execTime,
                nextRetryDelay: event.nextRetryDelay ?: Duration.ofSeconds(300),
                maxRetryCount : event.maxRetryCount ?: 5,
                retryCount    : 0,
                disabled      : false,
                blocked       : false,
                beanName      : event.beanName,
                repository    : beanName,
                runAs         : runAs,
                parameters    : event.parameters,
                spanContext   : spanContextMap,
        ]

        if (localServerEvents) {
            map.server = hostInfoProvider.hostname
        }

        if (log.isDebugEnabled())
            log.info('OT: event is {}', map)

//        Map error = (Map) entity._error
//        Assert.isNull(error)?.message('entity is in error state')


        events( entity, tctx)
        ListExt<MapExt> events = entity.makeList('_events')
        MapExt result = events.addMap(map)
        result
    }

  /*  void uniqueEventCategoriesPlanned( Map entity, Map result ) {
        Map toBeStored = [
            beanName : (String)result.beanName,
            repository : (String)result.repository,
            parameters : [
                eventId : ((Map) result.parameters)?.eventId,
                action : ((Map) result.parameters)?.action,
                repository : ((Map) result.parameters)?.repository,
            ]
            // full : result
        ]
        def hash = toBeStored.toString()

        toBeStored.put( "id", new ObjectId() )
        toBeStored.put( "hash", hash )

        entity._uniqueEventCategoriesPlanned = entity._uniqueEventCategoriesPlanned ?: []
        if ( !!! ((List) entity._uniqueEventCategoriesPlanned).find { ((Map) it).hash == hash } ) {
            ((List)entity._uniqueEventCategoriesPlanned) << toBeStored
        }
    }*/

    @Override
    ListExt<MapExt> events(MapExt entity, TransactionContext tctx) {
        entity?.list('_events')
    }

    @Override
    MapExt getEvent ( MapExt entity, ObjectId eventId , TransactionContext tctx) {
        events(entity,tctx)?.lookupId(eventId)
    }

    @Override
    boolean removeEvent ( MapExt entity, ObjectId eventId , TransactionContext tctx) {
        ListExt<MapExt>events = events(entity,tctx)
        if ( events == null )
            return false

        MapExt event = events.lookupId(eventId)
        if ( event == null )
            return false

        return events.remove(event)

    }

    @Override
    void reportEventError ( MapExt event, Exception ex, TransactionContext tctx ) {
        ListExt<MapExt>errList = event.makeList('errors')
        Map error = [
                transactionId: tctx.getTransactionId(),
                message      : ExceptionUtils.getMessage(ex) +
                        ex.getCause() ? ', Cause: ' + ExceptionUtils.getRootCauseMessage(ex) : '',
                created      : tctx.getTransactionTime()
            ]

        String info = AdditionalInfoException.resolve(ex)
        if(info != null)
            error.put('payload', info)

        errList.addMap(error)
        // limit list of last errors to 10
        while (errList.size() > 10 )
            errList.remove(0)

        event.lastErrorStack = ExceptionUtils.getStackTrace(ex)
        int retryCount = (int) event.retryCount + 1
        LocalDateTime nextRetryTime = tctx.transactionTime
        Duration delay = (Duration) event.nextRetryDelay

//        if ( ex instanceof FrameworkException && ex.code == ApplicationExceptions.STALE_CHECK_ERROR.code) {
//            nextRetryTime = nextRetryTime.plus(delay)
//        } else {
            // do not increase retry count for stale check exception
            event.retryCount = retryCount
            retryCount.times ( item -> nextRetryTime = nextRetryTime.plus(delay))
      //  }

        event.nextRetryTime = nextRetryTime
        if (retryCount >= (int) event.maxRetryCount)
            event.blocked = true

        //TODO: add traceId, spanId
        error.spanId = ObservabilityUtils.getSpanId()
        error.traceId = ObservabilityUtils.getTraceId()

    }

    @Override
    Pair<Boolean,Boolean> hasActiveEvents (MapExt entity, TransactionContext tctx) {
        boolean sync = false, async = false
        entity instanceof Map && entity._events?.each ( item -> {
            Map event = (Map)item
            if ( !tctx.getTransactionTime().isBefore((LocalDateTime)(event.nextRetryTime)) &&
                    event.disabled != true && event.blocked != true )
                if ( repositoryEventService.isAsyncEventHandler((String)event.beanName))
                    async = true
                else
                    sync = true
        })
        return new Pair(sync, async)
    }

/*
    @Override
    void addSubmitEvent ( MapExt entity, TransactionContext tctx) {
        tctx.entityManager.repositoryManager(this).addSubmitEvent(entity,tctx)
    }
*/
    @Override
    void preloadEntities( List<Object> entityIds, Collection<String> loadLazySubcollections = null) {
        findByEntityIds(entityIds).trackChanges(true).validityFilter(false)
            .loadLazySubcollections(loadLazySubcollections).forEach (r->{})
    }

    @Override
    void processEvents (List<Object> entityIds, String ... beanNames) {
        TransactionContext ctx = this.tctx()
        preloadEntities(entityIds, ['_events'])
        repositoryEventService.processInternal(this, ctx, entityIds, ctx.transactionTime, false, beanNames )
    }

    @Override
    void fireEvents (List<Object> entityIds, TransactionContext tctx) {
        eventService.submit(repositoryEventService, new EventRef(false, beanName, entityIds.toSet()))
    }

    @Override
    void subscribeOnDataChange( EntityRepository repository ){
        if (subscribeOnDataChange == null)
            subscribeOnDataChange = []

        subscribeOnDataChange.add(repository)
    }

    @Override
    void onDataChanged (EntityRepository.PersistAction action, MapExt entity) {
        extensionBean?.onDataChanged(action, entity)

        subscribeOnDataChange?.each {
            it.onDataChanged(action, entity)
        }
    }

    @Override
    boolean applyBatch (List<EntityRepository.BulkContext> commands, BulkOptions options, TransactionContext tctx) {
    }

    /*    @Override
     void afterBatch (List<BulkContext> commands, BulkOptions options, TransactionContext tctx) {
 }*/

    int getBatchPageSize() {
        return pageSizeLimiter.get(getName(),batchPageSize)
    }

    void setBatchPageSize(int batchPageSize) {
        this.batchPageSize = batchPageSize
    }

    @Override
    Map<String, DslObject> getSubCollections() {
        return null
    }

    @Override
    Map<String, List<DslObject>> getEagerSubCollections() {
        return null
    }

    @Override
    Map<String, List<DslObject>> getLazySubCollections() {
        return null
    }

    @Override
    String createOneColumnTempTable (String tempTableName, String columnName, DslProperty property, Iterable values){}

    @Override
    String createTempTable ( String tempTableName, Map<String,DslProperty> columns, Iterable<? extends Map> values){}

    @Override
    void processIndexes() {}

    @Override
    boolean generatePropertyId(MapExt map, EntityContext ctx){
        return false
    }

    @Override
    DslObject initializeRelativeSubcollections(DslObject mod) {
        return null
    }

    @Override
    EntityFinder findHistory(){
        return null
    }
}
