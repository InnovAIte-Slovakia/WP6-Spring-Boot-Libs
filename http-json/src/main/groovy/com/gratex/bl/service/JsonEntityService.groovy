package com.gratex.bl.service

import com.fasterxml.jackson.databind.JsonNode
import com.gratex.bl.application.ApplicationEnvironment
import com.gratex.bl.context.CoreEntityContext
import com.gratex.bl.context.ReadContext
import com.gratex.bl.dsl.DslModelItem
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.dsl.DslProperty
import com.gratex.bl.dsl.DslWorkflow
import com.gratex.bl.exception.FrameworkException
import com.gratex.bl.exception.code.ApplicationExceptions
import com.gratex.bl.exception.code.ValidationExceptions
import com.gratex.bl.external.ExternalEntityFinder
import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.EntityServiceExtension
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.cache.EnumSearchMode
import com.gratex.bl.interfaces.cache.TaggedEntity
import com.gratex.bl.interfaces.cache.TraversableTypedEnumCache
import com.gratex.bl.interfaces.http.HttpContext
import com.gratex.bl.interfaces.http.JsonSchemaGenerator
import com.gratex.bl.interfaces.http.TransactionCache
import com.gratex.bl.interfaces.http.TransactionCacheEntry
import com.gratex.bl.interfaces.persistence.*
import com.gratex.bl.interfaces.service.*
import com.gratex.bl.model.EntityModel
import com.gratex.bl.object.MapExt
import com.gratex.bl.object.SetModelMode
import com.gratex.bl.observability.ObservabilityProvider
import com.gratex.bl.repository.CoreEntityFinder
import com.gratex.bl.repository.CoreEntityRepository
import com.gratex.bl.rql.QueryBuilder
import com.gratex.bl.rql.RqlRequest
import com.gratex.bl.rql.match.Matcher
import com.gratex.bl.rql.mongo.Rql2Mongo
import com.gratex.bl.security.InsufficientPrivileges
import com.gratex.bl.util.*
import com.gratex.bl.utils.Traversable
import com.gratex.bl.utils.filters.BsonPredicate
import com.gratex.rqlAntlr.RqlException
import com.gratex.rqlAntlr.model.ITraverse
import com.gratex.rqlAntlr.xpath.XSelect
import com.mongodb.client.model.Filters
import com.mongodb.client.model.Projections
import groovy.transform.CompileStatic
import io.opentelemetry.api.trace.SpanBuilder
import io.opentelemetry.api.trace.SpanKind
import org.bson.conversions.Bson
import org.springframework.beans.factory.InitializingBean
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus

import java.util.function.Consumer
import java.util.function.Predicate

import static com.gratex.bl.object.SetModelMode.merge
import static com.gratex.bl.object.SetModelMode.remove
import static com.gratex.bl.rql.match.Matcher.anyAnd
import static com.gratex.bl.rql.match.Matcher.op

/**
 * Base entity service working with json input
 * Most of the implementation logic is here but schema validation implementation is empty
 * This service class cannot be used with standard json controllers implemented in this module
 */
@CompileStatic
class JsonEntityService extends JsonService implements InitializingBean, EntityService {

 //   static Logger logger = LoggerFactory.getLogger(JsonEntityService);

    EntityRepository repository

    EntityModel modelCreateBean

    EntityModel modelUpdateBean

    EntityModel modelGetBean

    DslObject model

    EntityModel modelBean

    /**
     * Override this method to provide updateJson schema model for specific updateJson schema
     * Schema model can be dependent on current user rights e.g. role (or roles) membership or it can be dependent on
     * schema name provided
     * @return
     */
    DslObject modelCreate

    /**
     * context free updateJson model
     * @return
     */
    DslObject modelUpdate

    /**
     * Override this method to provide updateJson schema model for specific updateJson schema
     * Schema model can be dependent on current user rights e.g. role (or roles) membership or it can be dependent on
     * schema name provided
     * @return
     */
    DslObject modelGet


    /**
     * configurable string path like in mongo query ( names separated by dots ) that points to reference to parent entity
     * @return path to parent property
     */
    String subEntityProperty

    List rqlMatchFields

    List<String> rqlMatchSort

    List<String> rqlDefaultProjection

    @Autowired(required = false)
    RqlValidator rqlValidator

    @Autowired
    ObservabilityProvider observabilityProvider

    /**
     * Configurable closure to provide sub entity from main entity. If subEntity does not exists then closure
     * has to createJson/initialize sub entity property as empty Map. If context is createJson should be tested using ctx.isNew()
     *
     * The business logic code will automatically work in scope of subordinate entity
     * In closure entity context contains property subordinateId that should be used to provide sub entity
     */
    EntityServiceExtension extensionBean

    JsonEntityService(EntityRepository repository) {
        this.repository = repository
    }

    @Override
    void afterPropertiesSet() throws Exception {
        model = model ?: modelBean ? modelBean.model : repository.model()

        modelCreate = modelCreate ?: modelCreateBean ? modelCreateBean.model : model
        modelUpdate = modelUpdate ?: modelUpdateBean ? modelUpdateBean.model : model
        modelGet = modelGet ?: modelGetBean ? modelGetBean.model : model

        if ( !modelGet.is(repository.model())) { //allow reading subcollections for modelGet

            DslObject updatedMod = repository.initializeRelativeSubcollections( modelGet )
            if ( updatedMod != null ) {
                modelGet = updatedMod.build()
                if ( modelGetBean != null )
                    modelGetBean.dslModelItem = modelGet
            }
            modelGet.subCollection = repository.model().subCollection
        }
    }

    @Override
    DslObject model() {
        return model
    }

    @Autowired
    TransactionCache transactionCache

    TransactionCacheEntry checkCachedTransaction(TransactionContext ctx, Object entityId = null) {
        TransactionCacheEntry tce = transactionCache.get(ctx, entityId)
        if ( tce == null || tce.error)
            return null

        return tce
    }

    void putCachedTransaction(TransactionContext ctx, Object entityId, boolean error) {
        transactionCache.put(ctx, entityId, error)
    }

    String schemaFullNameCreate(CreateOptions options) { null }

    String schemaFullNameUpdate(UpdateOptions options) { null }

    String schemaFullNameMulti(UpdateOptions options) { null }

    String schemaFullNameGet(GetOptions options) { null }

    TransactionContext tctx() {
        repository.tctx()
    }

    /**
     * validate entity before creation. can be overriden
     * e.g. schema validation can be implemented here
     * @param entity
     */
    void validateInputJsonCreate(JsonNode json, String schemaName, def model) {
    }

    /**
     * validate entity before creation. can be overriden
     * @param entity
     */
    void beforeCreate(CreateContext ctx) {
        if ( extensionBean != null )
            extensionBean.beforeCreate(ctx)
    }

    /**
     * validate entity before creation. can be overriden
     * @param entity
     */
    void beforePersistCreate(CreateContext ctx) {
        if ( extensionBean!=null )
            extensionBean.beforePersistCreate(ctx)
    }

    void beforeCreateInternal(CreateContext ctx) {
        checkPermissionWrite(ctx, null)
    }

    /**
     * creates primary entity from input json properly wrapped in transaction context
     * schema validation included
     * should be called from controller
     * @param json input object in json format from controller payload
     * @param closure business logic to execute
     * @return created entity
     */
    MapExt createJson(JsonNode json, Consumer<EntityContext>  closure = null) {
        createJson(json, (CreateOptions)null, closure)
    }

    /**
     * creates primary entity from input json properly wrapped in transaction context
     * schema validation included
     * should be called from controller
     * @param json input object in json format from controller payload
     * @param options specific options
     * @param closure business logic to execute
     * @return created entity or null if entity was already created
     */
    MapExt createJson(JsonNode json, CreateOptions options, Consumer<EntityContext> closure = null) {
        TransactionContext transactionContext = tctx()

        // test for duplicate transaction execution
        TransactionCacheEntry tce = checkCachedTransaction(transactionContext)

        if (tce != null && tce.entityId!=null) {
            return repository.getByEntityId(tce.entityId)
        }
        // return result of the first transaction if it is duplicate

        try {
            // if custom model for create schema provided then unique schema name must be provided too


            DslObject model = options.model ?: modelCreate

            // validate input json with create schema
            validateInputJsonCreate(json, schemaFullNameCreate(options), model)

            // deserialize entity from json to internal Map structure
            Map map = deserializeMap(json, model, transactionContext)
            map = transformCreate(map)
            MapExt entity = MapExt.create(repository.model(), map)
            // call primary create with transaction scope

            //TODO: here may be some gathering of important business category attributes to trace
            MapExt result = transactionContext.withBusinessContext([
                    "beanName": this.beanName,
                    "repository" : repository.beanName
            ] as Map<String, Object>, () -> {
                return createInternal(entity, map, transactionContext, options, closure)
            })
            // write transaction result into transaction log table
            putCachedTransaction(transactionContext, findItemId(entity,options), false )
            return result
        } catch (Exception ex ){
            putCachedTransaction(transactionContext, null, true )
            throw ex
        }
    }

    /**
     * creates primary entity properly wrapped in transaction context
     * schema validation is not included
     * should be called from batch
     * @param json input object in json format from controller payload
     * @param closure business logic to execute
     * @return created entity
     */
    MapExt createPrimary(Map entity, Consumer<EntityContext> closure) {
        create ( entity , (CreateOptions)null,  closure )
    }

    MapExt createPrimary(Map entity , CreateOptions options = null, Consumer<EntityContext> closure = null) {
        create ( entity , options,  closure )
    }

    /**
     * creates primary entity properly wrapped in transaction context
     * schema validation is not included
     * should be called from batch
     * @param json input object in json format from controller payload
     * @param closure business logic to execute
     * @return created entity
     */
    @Override
    MapExt create(Map entity, Consumer<EntityContext> closure) {
        create ( entity , (CreateOptions)null,  closure )
    }


    /**
     * creates primary entity properly wrapped in transaction context
     * schema validation is not included
     * should be called from batch
     * @param json input object in json format from controller payload
     * @param options specific options
     * @param closure business logic to execute
     * @return created entity
     */
    @Override
    MapExt create(Map map , CreateOptions options = null, Consumer<EntityContext> closure = null) {
        TransactionContext transactionContext = tctx()
        map = transformCreate(map)
        MapExt entity =  deserializeEntity(map, repository.model(), remove, transactionContext )
        createInternal( entity, map, transactionContext, options, closure)
    }

    /**
     * Initializes transaction scope and creates primary entity inside transaction scope
     * Internal method called from all public API methods that create primary entity
     * @param entity data of entity to create
     * @param model reference to input model
     * @param transactionContext provided by client for better performance
     * @param options input create options
     * @param closure custom business logic to execute
     * @return
     */
    MapExt createInternal (MapExt map, Map input, TransactionContext transactionContext, CreateOptions options, Consumer<EntityContext> closure ) {

        CreateContext ctx = new CreateContext(
                transactionContext: transactionContext,
                entity: map,
                rootEntity: options?.rootEntity,
                patch: input,
                options: options,
                repository: repository,
                service : this,
                request: CloneUtils.clone(map), //clone entity to request as entity will be modified
                model: repository.model()
        )

        return transactionContext.withTransaction( () -> createInternal(ctx,closure))

    }

    DslObject contextModelCreate(CreateContext ctx) {
        DslObject meta
        if ( extensionBean != null )
            meta = extensionBean.contextModelCreate(ctx)

        if ( meta != null )
            return meta

        return ctx.model
    }


    @Override
    void trackNew(EntityContext ctx) {
        if ( ctx.rootEntity )
            return

        if ( repository.entityId(ctx.entityMap) != null ) {
            RepositoryManager repoMan = ctx.transactionContext.entityManager.repositoryManager(repository)
            repoMan.put(ctx.entityMap, null)
            repoMan.trackNew(ctx.entityMap)
        }

    }

    @Autowired
    InsufficientPrivileges insufficientPrivileges

    /**
     * Internal method for creating entity. All public API create methods calls this method.
     * @param ctx
     * @param closure
     * @return
     */
    MapExt createInternal(CreateContext ctx, Consumer<EntityContext> closure) {

        SpanBuilder spanBuilder = observabilityProvider.tracer()
                .spanBuilder("create entity " + this.beanName)
                .setSpanKind(SpanKind.INTERNAL)

        return ctx.transactionContext.withTrace(spanBuilder, [
                "entityId" : 'N/A',
                "beanName": this.beanName,
                "repository" : repository.beanName,
                "transactionId" : ctx.transactionContext.transactionId
        ] as Map<String, Object>, span -> {

            CreateOptions options = ctx.options
            TransactionContext transactionContext = ctx.transactionContext
            MapExt map = ctx.entity

            DslObject meta

            if (options != null) {

                meta = options.model
                if (meta != null)
                    Assert.notNull(options.schemaName)?.message('Unique schema name is required if custom model provided')

                if (options.runAs) {
                    transactionContext.currentLogin = options?.runAs
                }

                if (options.rootEntityId) {
                    ctx.subEntityMode = true
                    applyParentFilter(options)

                    // if entity is subordinate of root entity then initialize transaction as update with root entity
                    ctx.rootEntity = repository.trackEntity(
                            options.rootEntityId,
                            options.serverFilter,
                            null,
                            options.securityFilter
                    )

                    if (ctx.rootEntity == null)
                        return null

                    // add entity into corresponding list in root entity
                    MapUtils.add(ctx.rootEntity, subEntityProperty, map)
                    ctx.subEntityProperty = subEntityProperty
                }

                if (options.parentId != null) {
                    MapUtils.put(map, options.parentProperty, options.parentId)
                }
            }

            Consumer<EntityContext> initialize = ((CreateOptions) ctx?.options)?.initialize
            if (initialize != null)
                initialize.accept(ctx)

            DslObject repoModel = repository.model()
            if (!repoModel.is(ctx.model)) {
                ctx.entity.setModelRemove(repoModel)
            }

            //  optional context model transformation. default is context model provided by client
            ctx.model = contextModelCreate(ctx)
            if (ctx.model == null) {
                throw new FrameworkException(ApplicationExceptions.INSUFFICIENT_PRIVILEGES, insufficientPrivileges.addHints([:]), null)
            }

            // optionally call specific initialize closure provided by client
            // initialization is executed prior to check permission
            // maybe is obsolete
            applyModelInitClosures(ctx)
            repository.generatePropertyId(ctx.entity, null)

            //eager tracking created entity when entityId should already exist
            if (!ctx.dismissSave) {
                trackNew(ctx)
            }

            //     Call custom before create event if exist
            beforeCreate(ctx)

            //     Apply input rules and input validations
            applyModelClosures(ctx)

            Object entityId = repository.entityId(ctx.entity)
            if (entityId != null) {
                transactionContext.updateBusinessContext([
                        entityId: entityId
                ])
            }

            beforeCreateInternal(ctx)

            //     Execute specific business logic    if provided by client
            if (closure != null)
                closure.accept(ctx)

            //convert to persistence model
            ctx.model = repoModel
            ctx.entity.setModelRemove(ctx.model)
            //     Call custom before create event if exist
            beforePersistCreate(ctx)
            ctx.throwIfErrors()

            //    Persists entity into repository
            //    Physical write is executed when transaction is committed
            ctx.rootEntity = null
            if (!ctx.dismissSave)
                repository.insert(ctx)

            //   Return created entity
            return ctx.entity
        })
    }

    String findItemId (MapExt entity, CoreEntityOptions options ) {
        if ( options?.rootEntityId ) {
            List<DslProperty> itemIdProperties = options.model.itemIdProperties
            Assert.isTrue(itemIdProperties!=null && itemIdProperties.size()==1)?.message( 'Sub entity model must have one itemId property')
            return entity.get(itemIdProperties.first().propertyId)
        } else {
            return repository.entityId(entity)
        }
    }

    void mergeEntity(UpdateContext ctx) {

        UpdateOptions options = (UpdateOptions) ctx.options
        if (!options) {
            options = new UpdateOptions()
            ctx.options = options
        }

        if (options.merge) {
            options.merge.accept(ctx)
        } else {
            if (ctx.patch != null)
                MergeObjectTraverse.merge(ctx.entity, ctx.patch, ctx.repository.model(), ctx.repository.entityId(ctx.entity))
        }
    }

    /**
     * validate entity before updateJson. can be overriden
     * e.g. schema validation can be implemented here
     * @param entity
     */
    void validateInputJsonUpdate(JsonNode json, String schemaName, def model) {
    }

    /**
     * validate entity before creation. can be overriden
     * @param entity
     */
    void beforeUpdate(UpdateContext ctx) {
       if ( extensionBean != null )
            extensionBean.beforeUpdate(ctx)
    }

    /**
     * @param entity
     */
    void beforePersistUpdate(UpdateContext ctx) {
        if ( extensionBean != null )
            extensionBean.beforePersistUpdate(ctx)
    }

    void setOriginalEntity(UpdateContext ctx) {
        RepositoryManager manager = ctx.transactionContext.entityManager.repositoryManager(repository)
        if ( ctx.rootEntity == null ) {
            ctx.original = manager.original(ctx.entity)
        } else {
            MapExt original = manager.original(ctx.rootEntity)
            // find updated subordinate entity in structure of parent entity
            ctx.original = MapUtils.getId( original, subEntityProperty, ctx.entityId)
        }

    }

    void beforeUpdateInternal(UpdateContext ctx) {
        // in case update model is different from db model, update ctx for db model
        setOriginalEntity(ctx)

        checkPermissionWrite(ctx, null)

    }

    /**
     * validate entity before updateJson. can be overridden. if generic updateJson schema is too lax then
     * additional entity context validation is needed with entity loaded by id. Generic input updateJson model can be transformed to more strict model in
     * context of given entity and input patch can be validated calling validateByModel
     * @param model generic metadata model for updateJson (already validated using json schema) that can be transformed usually by projection
     * @param entity original entity read from database by entity id provided in Rest updateJson url
     * @return validation model that will be applied to patch. Value null is default meaning no additional context validation is applied.
     * Value empty map ( [:] ) means object is read only
     * if user is not allowed then new FrameworkException
     */
    DslObject contextModelUpdate(UpdateContext ctx) {
        DslObject meta
        if ( extensionBean != null )
            meta = extensionBean.contextModelUpdate(ctx)
        if ( meta != null )
            return meta

        return repository.model()
    }

    void validateByModel(EntityContext ctx) {
        boolean isCreate = ctx instanceof CreateContext
        if (!isCreate && ctx.model != null && ctx.model.schemaType != null) {
            isCreate = ctx.model.schemaType == JsonSchemaGenerator.SchemaType.create
        }

        ValidationUtils.validateByModel(
                ctx.patch,
                ctx.model,
                (EntityContext)ctx,
                isCreate)
    }

    /**
     * updates primary entity from json input properly wrapped in transaction context
     * schema validation is included
     * should be called from controller
     * @param entityId identity of entity to be updated
     * @param json data to be updated in form of patch (only changed data are sent)
     * @param closure business logic to execute
     * @return updated entity
     */
    MapExt updateJson(Object entityId, JsonNode json, Consumer<EntityContext> closure = null) {
        updateJson(entityId, json, (UpdateOptions)null, closure)
    }

    /**
     * updates primary entity from json input properly wrapped in transaction context
     * schema validation is included
     * should be called from controller
     * @param entityId identity of entity to be updated
     * @param json data to be updated in form of patch (only changed data are sent)
     * @param options various optional updateJson behaviour modifiers
     * @param closure business logic to execute
     * @return updated entity
     */
    MapExt updateJson(Object entityId, JsonNode json, UpdateOptions options, Consumer<EntityContext> closure = null) {

        //TODO: apply parameter projection to work only with given subset of properties

        TransactionContext transactionContext = tctx()

        // test for duplicate transaction execution
        TransactionCacheEntry tce = checkCachedTransaction(transactionContext, entityId)
        // return result of the first transaction if it is duplicate
        if (tce != null && tce.entityId) {
            return repository.getByEntityId(tce.entityId)
        }
        try {
            // if custom model for update schema provided then unique schema name must be provided too
            DslObject customModel = options?.model
            if (customModel!=null)
                Assert.notNull(options.schemaName)?.message( 'Unique schema name is required if custom model provided')

            DslObject model = customModel ?: modelUpdate

            // validate input json with update schema
            validateInputJsonUpdate(json, schemaFullNameUpdate(options), model)

            // deserialize entity update patch from json to internal Map structure
            Map patch = deserializePatch(json, model, transactionContext)
            patch = transformUpdate(patch)
            //TODO: here may be some gathering of important business category attributes to trace
            MapExt result = transactionContext.withBusinessContext([
                    entityId : entityId,
                    "beanName": this.beanName,
                    "repository" : repository.beanName
            ] as Map<String, Object>, () -> {
                // call primary update with transaction scope
                return update(entityId, patch, options, closure)
            })

            // write transaction result into transaction log table
            putCachedTransaction(transactionContext, entityId, false )
            return result
        } catch (Exception ex ){
            putCachedTransaction(transactionContext, entityId, true )
            throw ex
        }
    }

    @Override
    MapExt updatePrimary(Object entityId,  Consumer<EntityContext> closure){
        update( entityId, (Map)null,(UpdateOptions)null, closure)
    }

    /**
     * updates primary entity properly wrapped in transaction context
     * schema validation is not included
     * should be called from batch
     * @param entityId identity of entity to be updated
     * @param patch data to be updated in form of patch (only changed data are sent)
     * @param closure business logic to execute
     * @return updated entity
     */
    @Override
    MapExt updatePrimary(Object entityId, Map patch, Consumer<EntityContext> closure  =null) {
        update ( entityId, patch, (UpdateOptions)null, closure)
    }

    /**
     * updates primary entity properly wrapped in transaction context
     * schema validation is not included
     * should be called from batch
     * @param entityId identity of entity to be updated
     * @param patch data to be updated in form of patch (only changed data are sent)
     * @param options various optional updateJson behaviour modifiers
     * @param closure business logic to execute
     * @return updated entity
     */
    @Override
    MapExt updatePrimary(Object entityId, Map patch, UpdateOptions options, Consumer<EntityContext> closure = null) {
        update (  entityId,  patch,  options,   closure )
    }


    /**
     * updates entity other than primary entity using patch data as object ( not jsonNode)
     * should be called internally from business logic as updateJson is applied as additional
     * @param entityId identity of entity to be updated in Map format read from database
     * @param closure business logic to execute
     * @return updated entity
     */
    MapExt update(Object entityId, Consumer<EntityContext> closure) {
        update(entityId,(Map) null, (UpdateOptions)null, closure)

    }

    /**
     * appends updateJson of entity other than primary entity to current transaction scope using closure
     * should be called internally from business logic not from controller
     * @param entityId identity of entity to be updated in Map format read from database
     * @param options updateJson options
     * @param closure business logic to execute
     * @return updated entity
     */
    @Override
    MapExt update(Object entityId, UpdateOptions options, Consumer<EntityContext> closure = null) {
        update(entityId, (Map)null, options, closure)
    }

    /**
     * appends updateJson of entity other than primary entity to current transaction scope using closure
     * should be called internally from business logic not from controller
     * @param entityId identity of entity to be updated in Map format read from database
     * @param patch data to be updated as Map in form of patch (only changed data are sent)
     * @param closure business logic to execute
     * @return updated entity
     */
    @Override
    MapExt update(Object entityId, Map patch, Consumer<EntityContext> closure = null) {
        update(entityId, patch, (UpdateOptions)null, closure)
    }

    /**
     * appends updateJson of entity other than primary entity to current transaction scope using closure
     * should be called internally from business logic not from controller
     * @param entityId identity of entity to be updated in Map format read from database
     * @param patch data to be updated as Map in form of patch (only changed data are sent)
     * @param options updateJson options
     * @param closure business logic to execute
     * @return updated entity
     */
    @Override
    MapExt update(Object entityId, Map patch, UpdateOptions options, Consumer<EntityContext> closure = null) {
        MapExt entity
        TransactionContext tctx = tctx()
        if ( options != null ) {
            applyParentFilter(options)

            if (options.rootEntityId != null && options.rootEntity == null) {
                options.rootEntity = repository.trackEntity(options.rootEntityId, null,
                        options.getProjection(),
                        options.securityFilter
                )
            }

            if (options.rootEntity != null) {
                options.subEntityId = entityId
                entity = MapUtils.getId(options.rootEntity,
                        subEntityProperty, entityId)

            }
        }

        if ( entity == null ) {
            entity = repository.trackEntity(entityId, null,
                    options?.getProjection(),
                    options==null ? true : options.securityFilter
            )
            if ( entity == null ) {
                //try to find entity in entity cache as fallback
                entity = tctx.entityManager.repositoryManager(repository).getPersisted(entityId)
            }
        }

        if ( entity == null )
            throw new FrameworkException(ApplicationExceptions.RESOURCE_NOT_FOUND, null, entityId)

        updateInternal(entity, patch, tctx, options, closure)
    }

    @Override
    MapExt update(MapExt entity,  Consumer<EntityContext> closure ) {
        update(entity, null, closure)
    }

    @Override
    MapExt update(MapExt entity, UpdateOptions options = null, Consumer<EntityContext>  closure = null) {
        updateInternal(entity,null, tctx(), options, closure)
    }


/*
    MapExt updateInternal(Object entityId, Map patch,
                                    TransactionContext transactionContext,
                                    UpdateOptions options, Consumer<EntityContext> closure) {

        MapExt result
        UpdateContext ctx
        try {
            MapExt entity


            // if entity is child entity then inject where condition for get entity by Id
            applyParentFilter(options)



            if (options?.rootEntityId) {

                // initialize transaction scope with updated root entity Id.
                MapExt rootEntity = transactionContext.initUpdate(repository,
                        options.rootEntityId,
                        null,
                        options.serverFilter,
                        options.projection,
                        options.securityFilter)

                if (rootEntity == null)
                    return null

                // initialize transaction scope with updated root entity Id.
                ctx = initUpdateContext(transactionContext, rootEntity, patch, model, options)
                ctx.rootEntity = rootEntity

                // find updated subordinate entity in structure of parent entity
                ctx.entity = MapUtils.getId(rootEntity, subEntityProperty, entityId)
                ctx.subEntityProperty = subEntityProperty
                transactionContext.checkStaleUpdate(entityId,ctx.entity,patch)
                // check stale update of subordinate entity

            } else {
                // initialize transaction scope with updated entity Id.
                // entity is loaded into memory Map structure
                entity = transactionContext.initUpdate(repository,
                        entityId,
                        patch,
                        options?.serverFilter,
                        options?.projection,
                        options == null?true:options.securityFilter)

                if (entity == null)
                    return null
                // initialize update context structure
                ctx = initUpdateContext(transactionContext, entity, patch, model, options)
            }

            ctx.entityId = entityId
            // call internal update
            result = updateInternal(ctx, closure)

            */
/*       if (options?.rootEntityId) {
                // generate revision Id to root entity as it was changed
                RevisionUtils.setRevisionId(result, repository.generateRevisionId(result), transactionContext)
            }*//*


            // write all entities changed in transaction scope into database
            repository.writeAll(transactionContext)
        } catch (Exception e) {
            transactionContext.subEntityMode = false
            if (ctx == null)
                throw e

            if ( options?.failure != null)
                options.failure.accept(ctx)

            EntityManager entityManager = transactionContext.entityManager


            Map map = (Map) ctx.entity
            transactionContext.entityManager.rollback(e)
            if (!map.is(primaryEntity)) {
                entityManager.setPrimaryEntity(primaryEntity)
                entityManager.setPrimaryRepository(primaryRepository)
            }

            if (e instanceof FrameworkException && transactionContext.httpContext == null &&
                    e.code != ApplicationExceptions.STALE_CHECK_ERROR.code &&
                    (e.code == ApplicationExceptions.ENTITY_INCONSISTENT.code || !e.clientError)
                    && ctx.entity instanceof Map) {

                if (!map.containsKey('_error')) {
                    entityManager.invalidate(ctx, e)
                    if (map.is(primaryEntity)) {
                        repository.writeAll(transactionContext)
                    }
                    //           repository.trackChanges(map, null, transactionContext)
                    //           repository.invalidateEntity(map, (Map) ctx.original, e)
                }

            }
            throw e
        }
        return result

    }

*/


    /**
     * appends updateJson of entity other than primary entity to current transaction scope using closure
     * should be called internally from business logic not from controller
     * @param entity instance of entity to be updated in Map format read from database
     * @param closure business logic to execute
     * @return updated entity
     */
    MapExt updateInternal(MapExt entity, Map patch , TransactionContext tctx, UpdateOptions options, Consumer<EntityContext> closure) {

        UpdateContext ctx

        if ( options?.rootEntity != null ) {
            ctx = initUpdateContext(tctx, options.rootEntity, patch, options)
            ctx.rootEntity = options.rootEntity
            ctx.entity = entity
            Assert.notNull(options.subEntityId)?.message( "UpdateOptions.subEntityId is required")
            ctx.original = MapUtils.getId(ctx.original,subEntityProperty,
                    options.subEntityId)

        } else {
            repository.trackChanges( entity, options?.getProjection(), tctx)
            ctx = initUpdateContext(tctx, entity, patch, options)
        }

        return tctx.withTransaction( () -> updateInternal(ctx,closure))

    }

    /**
     * Initialize update context structure
     * @param tctx
     * @param entity
     * @param patch
     * @param model
     * @param options
     * @return
     */
    UpdateContext initUpdateContext(TransactionContext tctx,
                                              MapExt entity,
                                              Map patch,
                                              UpdateOptions options) {
        UpdateContext ctx = new UpdateContext(
                transactionContext: tctx,
                entity: entity,
                entityId : repository.entityId(entity),
                original: repository.original(entity,tctx),
                request: deserializeEntity(patch, repository.model(), SetModelMode.create , tctx ),
                patch:patch,
                options: options,
                repository : repository,
                service : this,
                rootEntity: options?.rootEntity,
                model: repository.model()
        )

        //fallback for multiple repos on the same collection when business reads using one repo
        // but wants to update using another repo
        if ( ctx.original == null ) {
            ctx.original = tctx.entityManager.trackOriginalEntityByCollection(repository,entity)
        }

        return ctx
    }

    EnumResolverContext createResolverContext(TransactionContext tctx, GetOptions options) {
        EnumResolverContext res = super.createResolverContext(tctx,options,repository)
        res.ctx.repository = repository
        res.ctx.rootEntity = options.rootEntity
        return res
    }

    void checkPermissionWrite(EntityContext ctx, DslWorkflow wf) {
        new PermissionEvaluator(permissionService, ctx, ctx.model.writePermissions, wf ).evalWrite()
    }

    /**
     * updates entity other than primary entity
     * should be called internally from business logic
     * @param entity instance of entity to be updated in Map format containing new data
     * @param closure business logic to execute
     * @return updated entity
     */
    MapExt updateInternal(UpdateContext ctx,  Consumer<EntityContext> closure) {

        SpanBuilder spanBuilder = observabilityProvider.tracer()
                .spanBuilder("update entity " + this.beanName)
                .setSpanKind(SpanKind.INTERNAL)

        return ctx.transactionContext.withTrace(spanBuilder, [
                "entityId" : ctx.entityId,
                "beanName": this.beanName,
                "repository" : repository.beanName,
                "transactionId" : ctx.transactionContext.transactionId
        ] as Map<String, Object>, span -> {
            MapExt entity = ctx.entityMap

            ctx.transactionContext.checkStaleUpdate(ctx.entityId, entity, ctx.patch, ctx.options?.primaryController)

            if (ctx.options != null) {

                if (ctx.options.runAs != null) {
                    ctx.transactionContext.currentLogin = ctx.options.runAs
                }
            }

            // if patch provided then merge entity loaded from DB with patch
            // specific merge function can be provided by client in options

            DslObject repoModel = repository.model()
            mergeEntity(ctx)

            // optionally call specific initialize closure provided by client
            // initialization is executed prior to check permission
            Consumer<EntityContext> initialize = ((UpdateOptions) ctx?.options)?.initialize
            if (initialize != null)
                initialize.accept(ctx)

            //  optional context model transformation. default is context model provided by client
            ctx.model = contextModelUpdate(ctx)

            if (ctx.model == null) {
                throw new FrameworkException(ApplicationExceptions.INSUFFICIENT_PRIVILEGES, insufficientPrivileges.addHints([:]), null)
            }

            //     Validate security rules    against current context model


            //     Call custom before update event if exist.
            // in case update model is different from db model transformation from update model to db model should take place here
            beforeUpdate(ctx)

            // if optional programmatic context model is different from provided model then execute extra validation
            //     Apply input rules and input validations
            applyModelClosures(ctx)

            beforeUpdateInternal(ctx)

            //     Execute specific business logic if provided by client
            if (closure != null)
                closure.accept(ctx)

            //convert to repository ( persistence model ) if it is different from update model
            ctx.model = repoModel
            ctx.entity.setModelRemove(repoModel)

            beforePersistUpdate(ctx)
            ctx.throwIfErrors()
            //    Persists entity into repository
            //    Physical write is executed when transaction is commited
            if (!ctx.dismissSave)
                repository.update(ctx)

            //   Return updated entity
            return ctx.entity
        })
    }

    /**
     * Checks duplicate delete operation and deletes primary entity
     * by closing entity validity interval to current transaction datetime
     * Entity remains in DB but default find and get operations skip deleted entity
     * @param entityId
     * @param closure
     * @return deleted entity or null if entity was already deleted by previous transaction
     */
    MapExt deleteJson (Object entityId, DeleteOptions options, Consumer<EntityContext> closure = null) {
        TransactionContext transactionContext = tctx()

        // test for duplicate transaction execution
        TransactionCacheEntry tce = checkCachedTransaction(transactionContext)
        // return null if entity was already deleted by previous transaction
        if (tce != null && tce.entityId) {
            return null
        }

        try {
            MapExt result = transactionContext.withBusinessContext([
                    entityId : entityId,
                    "beanName": this.beanName,
                    "repository" : repository.beanName
            ] as Map<String, Object>, () -> {
                return delete(entityId, options, closure)
            })

            if ( result == null )
                throw new FrameworkException(ApplicationExceptions.RESOURCE_NOT_FOUND, null, entityId)

            // write transaction result into transaction log table
            putCachedTransaction(transactionContext, entityId, false )
            return result
        } catch (Exception ex ){
            putCachedTransaction(transactionContext, entityId, true )
            throw ex
        }
    }

    /**
     * Creates transaction scope and deletes primary entity by closing entity validity interval to current transaction datetime
     * Entity remains in DB but default find and get operations skip deleted entity
     * @param json
     * @param dtoModel
     * @param closure
     * @return
     */
    @Override
    MapExt deletePrimary(Object entityId, DeleteOptions options, Consumer<EntityContext> closure = null) {
        return delete(entityId, options, closure)

    }

    /**
     * apply business logic and validate entity before delete.
     * @param ctx
     */
    void beforeDelete(DeleteContext ctx) {
        if ( extensionBean != null )
            extensionBean.beforeDelete(ctx)
    }

    void beforePersistDelete(DeleteContext ctx) {
        if (extensionBean != null )
            extensionBean.beforePersistDelete(ctx)
    }


    /**
     * Deletes entity by closing entity validity interval to current transaction datetime
     * Entity remains in DB but default find and get operations skip deleted entity
     * @param entityId
     * @param closure specific business logic to execute
     * @return
     */
    @Override
    MapExt delete(Object entityId, DeleteOptions options, Consumer<EntityContext> closure = null) {
        //TODO: add root entity handling like in update
        MapExt entity = repository.trackEntity(entityId, null,
                null,
                options==null?true:options.securityFilter)
        if ( entity == null )
            return null

        delete ( entity , options, closure )
    }

    /**
     * Deletes entity by closing entity validity interval to current transaction datetime
     * Entity remains in DB but default find and get operations skip deleted entity
     * @param entity
     * @param closure specific business logic to execute
     * @return
     */
    @Override
    MapExt delete(MapExt entity,  DeleteOptions options, Consumer<EntityContext> closure = null) {
        TransactionContext transactionContext = tctx()
        deleteInternal(entity, options, transactionContext, closure )
    }

    /**
     * Deletes entity by closing entity validity interval to current transaction datetime
     * Entity remains in DB but default find and get operations skip deleted entity
     * @param entity
     * @param transactionContext
     * @param closure
     * @return
     */
    MapExt deleteInternal(MapExt entity, DeleteOptions options, TransactionContext transactionContext , Consumer<EntityContext> closure = null) {
        // initialize delete context
        DeleteContext ctx = new DeleteContext(
                transactionContext: transactionContext,
                entity: entity,
                original: repository.original(entity,transactionContext),
                model : repository.model(),
                options: options,
                repository: repository,
                service : this
        )
        return transactionContext.withTransaction( () -> deleteInternal(ctx,closure))
    }

    MapExt deleteInternal(DeleteContext ctx , Consumer<EntityContext> closure) {

        SpanBuilder spanBuilder = observabilityProvider.tracer()
                .spanBuilder("delete entity " + this.beanName)
                .setSpanKind(SpanKind.INTERNAL)

        return ctx.transactionContext.withTrace(spanBuilder, [
                "entityId" : ctx.entityId,
                "beanName": this.beanName,
                "repository" : repository.beanName,
                "transactionId" : ctx.transactionContext.transactionId
        ] as Map<String, Object>, span -> {

            ctx.transactionContext.checkStaleUpdate(ctx.entityId, ctx.entity, null, ctx.options?.primaryController)
            applyModelDeleteClosures(ctx)

            beforeDelete(ctx)

            // call specific business logic closure
            if (closure != null)
                closure.accept(ctx)

            beforePersistDelete(ctx)
            ctx.throwIfErrors()
            // delete entity from repository
            if (repository.deleteAsInvalidate)
                repository.delete(ctx)
            else
                repository.purge(ctx)
            return ctx.entity
        })
    }

    /**
     * Purges primary entity by removing entity from database physically
     * @param entityId
     * @param closure
     * @return
     */
    @Override
    MapExt purgePrimary(Object entityId, DeleteOptions options,Consumer<EntityContext>  closure = null) {
        purge ( entityId, options, closure)

    }

    /**
     * Purges primary entity by removing entity from database physically
     * @param entityId
     * @param closure specific business logic to execute
     * @return
     */
    @Override
    MapExt purge(Object entityId,DeleteOptions options, Consumer<EntityContext> closure = null) {
        MapExt entity = repository.trackEntity(entityId, null, null,
                options==null?true:options.securityFilter)
        return entity != null ? purge ( entity , options, closure ) : null
    }

    /**
     * Purges primary entity by removing entity from database physically
     * @param entity
     * @param closure specific business logic to execute
     * @return
     */
    @Override
    MapExt purge(MapExt entity,  DeleteOptions options,Consumer<EntityContext> closure = null) {
        TransactionContext transactionContext = tctx()
        purgeInternal(entity, options, transactionContext, closure )
    }

    MapExt purgeInternal(MapExt entity, DeleteOptions options, TransactionContext transactionContext , Consumer<EntityContext> closure = null) {
        // initialize delete context
        DeleteContext ctx = new DeleteContext(
                transactionContext: transactionContext,
                entity: entity,
                original: repository.original(entity,transactionContext),
                model : repository.model(),
                options: options,
                repository: repository,
                service : this
        )
        return transactionContext.withTransaction( () -> purgeInternal(ctx,closure))
    }

    /**
     * Purges primary entity by removing entity from database physically
     * @param entity
     * @param transactionContext
     * @param closure
     * @return
     */
    MapExt purgeInternal(DeleteContext ctx, Consumer<EntityContext> closure = null) {
        ctx.transactionContext.checkStaleUpdate(ctx.entityId,ctx.entity,null, ctx.options?.primaryController)
        applyModelDeleteClosures(ctx)

        beforeDelete (ctx)

        if ( closure != null )
            closure.accept(ctx)
        ctx.throwIfErrors ()
        repository.purge(ctx)
        return ctx.entity
    }

    /**
     * applies matcher to rql in transaction context and throws proper framework exception if validation fails
     * @param matcher
     */
    void validateRql(Predicate<ITraverse> matcher) {
        TransactionContext ctx = tctx()
        if (!matcher.test(ctx.getHttpContext().rqlQuery))
            throw new FrameworkException(ValidationExceptions.RQL_VALIDATION_ERROR,null, matcher.toString())
    }

    /**
     * executes find query on repository and applies transform closure to each item and applies standard after transformations like
     * enum cache resolving and removing technical fields
     * @param transform
     * @return
     */
    @Override
    Object findRql(Consumer<EntityContext>  transform = null) {
        findRql(null, transform)
    }

    Object findRqlJson(Consumer<EntityContext>  transform = null) {
        findRqlJson(null, transform)
    }

    void applyParentFilter ( CoreEntityOptions options ) {
        if ( options.parentId ) {
            Bson parentFilter = Filters.eq(options.parentProperty, options.parentId)
            if (options.serverFilter)
                options.serverFilter = Filters.and( options.serverFilter , parentFilter)
            else
                options.serverFilter = parentFilter

        }
    }

    void applyGetOptions ( GetOptions options ) {
        if (!options.model)
            options.model = modelGet

        RqlRequest request = tctx().httpContext.rqlRequest()
        String isMeta = request.value('eq', 'meta')
        if ( isMeta != null) {
            try {
                options.meta = Boolean.parseBoolean(isMeta)
            } catch (Exception ex) {
                throw new RqlException("Metadata must be true/false ").httpStatus(400).errorCode("parseError")
            }
            request.remove('eq', 'meta')
        }
        applyParentFilter (options )
    }

    FindOptions initOptions(FindOptions options) {
        if (!options)
            options = new FindOptions()
        applyGetOptions(options)
        return options
    }

    Object findRqlHistoryJson(FindOptions options, Consumer<EntityContext>  transform = null ){
        options = initOptions(options)
        options.primaryController = true


        TransactionContext ctx = tctx()
        EntityFinder finder

        ITraverse rqlQuery = options.traversable ?:  ctx.getHttpContext().rqlQuery

        DslObject historyModel = (DslObject)this.repository.model().pathItems('_history')
        if ( historyModel == null)
            return null
        options.model = historyModel
                // if executed from web service
        // apply all rql parameters specified in url and headers
        Rql2Mongo rql2Mongo = Rql2Mongo.call(
                transformRql(rqlQuery),
                ctx.getHttpContext()?.rqlRequest(),
                new RqlModelFilterHandler(false, historyModel, ctx.timeZone))

        RqlResult rqlResult = new RqlResult(rql2Mongo, historyModel)
        Bson queryFilter = rql2Mongo.filter

        Bson projection
        if (!rql2Mongo.count) {
            projection = rql2Mongo.projection
        }

        finder = this.repository.findHistory()

        if(rql2Mongo.isDistinctSelect()){
            finder.distinct(true)
        }

        finder.filter(queryFilter)
                .projection(projection).sort(rql2Mongo.sort)
                .limit(rql2Mongo.getLimit(getQueryMaxLimit(ctx, options.noLimit))).skip(rql2Mongo.skip)

        finder.filter(repository.securityFilter(ctx))

        if (!rql2Mongo.count && rql2Mongo.hasCount()) {
            rqlResult.count = finder.count()
        }

        long count = -1
        if ( rql2Mongo.count) {
            // case rql contains count() operator
            count = finder.count()
            rqlResult.result = count
        } else if ( rql2Mongo.isFirst() ) {
            // case rql contains first() or one() operator
            rqlResult.result = rql2Mongo.firstOne(finder)
        } else {
            finder.distinct( rql2Mongo.distinct() )
            rqlResult.result = finder
        }

        return applyFind(rqlResult.result, count, options, ctx, transform)
    }

    Object findRqlJson (FindOptions options, Consumer<EntityContext>  transform = null ) {
        options = initOptions(options)
        options.primaryController = true
        return findRqlInternal( options, transform )
        //TODO: validate by find output schema
    }

    @Override
    Object findRql(FindOptions options, Consumer<EntityContext>  transform = null) {
        options = initOptions(options)
        return findRqlInternal( options, transform )
    }

    /**
     * Searches for entities with rql filter provided in url
     * @param options
     * @param transform
     * @return
     */
    Object findRqlInternal(FindOptions options, Consumer<EntityContext>  transform = null) {
        //initialize options structure
        TransactionContext ctx = tctx()

        def result
        if (options.provider != null) {
            // case custom data provider specified in input options
            result = findRqlProvider(options, ctx, transform)
        } else if ( options.rootEntityId )
        // case subordinate entity inside root entity
            result = findRqlSubEntity(options, ctx, transform)
        else if (repository instanceof EnumFullCacheRepository) {
            // case enum cache search
            result = findRqlCache(options, ctx, transform)
        }
        else
        // case regular database search
            result = findRqlRepository(options, ctx, transform)

        if ( result == HttpStatus.NOT_MODIFIED ) {
            options.notModified = true
            return null
        } else
            return result
    }

    int getQueryMaxLimit(TransactionContext ctx, boolean noLimit) {
        if ( noLimit )
            return 0

        //ctx.getHttpContext().rqlRequest().getRange();
        repository.queryMaxLimit > 0 ? repository.queryMaxLimit : applicationEnvironment.queryMaxLimit
    }

    int getMinLengthSearch(String path){
        DslModelItem prop = repository.model().path(path)
        if ( prop instanceof DslProperty)
            return prop.minLengthSearch ?: 3

        return 3
    }

    void validateRqlByMatchFields ( ITraverse rqlQuery, List matchFields ) {
        if ( matchFields ) {
            List<String> safeOps = ['in', 'eq', 'startsWith', 'contains', 'like', 'lt', 'gt', 'le', 'ge']
            Predicate<ITraverse> predicate = null
            List<Predicate<ITraverse>> singleFields = []

            for ( def mf in matchFields) {
                Predicate<ITraverse> innerPredicate
                if (mf instanceof String ) //case simple key field
                    singleFields << op(safeOps, mf)
                else if ( mf instanceof List ) { //case compound keys
                    innerPredicate = Matcher.$and( mf.collect { op (safeOps,it.toString()) } )
                }

                if ( innerPredicate != null ) {
                    if (predicate == null)
                        predicate = innerPredicate
                    else
                        predicate = predicate.or(innerPredicate)
                }
            }

            if ( !singleFields.isEmpty()) {
                Predicate<ITraverse> singlePredicate = anyAnd(singleFields)
                if (predicate == null)
                    predicate = singlePredicate
                else
                    predicate = singlePredicate.or(predicate)
            }

            if ( !predicate.test(rqlQuery) )
                throw new FrameworkException(ApplicationExceptions.RQL_NOT_ALLOWED_COMBINATION,null)
        }
    }

    static class RqlResult {
        final Rql2Mongo rql2Mongo

        RqlResult(Rql2Mongo rql2Mongo, DslObject model) {
            this.rql2Mongo = rql2Mongo
            this.model = model
        }

        long count = -1
        Object result = null
        DslObject model
    }



    RqlResult getRqlFinder(FindOptions options, TransactionContext ctx) {

        EntityFinder finder

        ITraverse rqlQuery = options.traversable ?:  ctx.getHttpContext().rqlQuery

        //call global rql validator if it exist
        rqlValidator?.validate(rqlQuery,options,ctx)

        List matchFields = options.rqlMatchFields?:rqlMatchFields
        validateRqlByMatchFields ( rqlQuery, matchFields)

        // if executed from web service
        // apply all rql parameters specified in url and headers
        Rql2Mongo rql2Mongo = Rql2Mongo.call(
                transformRql(rqlQuery),
                ctx.getHttpContext()?.rqlRequest(),
                new RqlModelFilterHandler(matchFields != null, this.repository.model(), ctx.timeZone))

        DslObject model = options?.model?:this.repository.model()
        RqlResult rqlResult = new RqlResult(rql2Mongo, model)

        Bson queryFilter = rql2Mongo.filter
        AnyQuery anyQuery = options?.query
        Bson serverFilter = options?.serverFilter

        Bson projection
        if (!rql2Mongo.count) {
            if (rql2Mongo.projection && anyQuery?.projection != null)
                projection = Projections.fields(rql2Mongo.projection, anyQuery.projection)
            else
                projection = rql2Mongo.projection ?: anyQuery?.projection

            anyQuery?.projection(null)

            if (projection == null && rqlDefaultProjection)
                projection = Projections.include(rqlDefaultProjection)

            if (projection != null && repository.requiredProjection)
                projection = Projections.fields(Projections.include(repository.requiredProjection), projection)
        }


        finder = this.repository.find().model(model).cache(false)

        if(rql2Mongo.isDistinctSelect()){
            finder.distinct(true)
        }

        if ( this.repository instanceof EntityAggregateRepository && ( rql2Mongo.aggregate || anyQuery?.stages != null )) {
            //case rql contains join operators
            //TODO: create function with implementaion above for count path
            EntityAggregateFinder aggregateFinder = (EntityAggregateFinder)finder
            List<Bson> stages
            if ( anyQuery == null || anyQuery.stages == null) {
                stages = []
                anyQuery = new AnyQuery()
            } else {
                stages = anyQuery.stages
            }

            stages.addAll(rql2Mongo.lookup(model, repository,
                    stages,
                    aggregateFinder.getCodecRegistry()))

            if (rql2Mongo.lookupSort)
                finder.sort(rql2Mongo.lookupSort)
            if (rql2Mongo.lookupFilters != null)
                for ( filter in rql2Mongo.lookupFilters)
                    finder.filter(filter)

            anyQuery.setStages(stages)
        }

        finder.filter(queryFilter).filter(serverFilter)
                .query(anyQuery)
                .projection(projection).sort(rql2Mongo.sort)
                .limit(rql2Mongo.getLimit(getQueryMaxLimit(ctx, options.noLimit))).skip(rql2Mongo.skip)

// TODO: temporarily commented until collation DI is implemented and tested due to performance issues
              /*
                 def locale = ctx.getLocale()
              if(locale != null){
                  def col = Collation.builder().locale(locale.getLanguage()).build()
                  finder = finder.collation(col)
              }*/


        if (!rql2Mongo.count && rql2Mongo.hasCount()) {
            rqlResult.count = finder.count()
        }

        if ( rql2Mongo.count) {
            // case rql contains count() operator
            rqlResult.result = finder.count()
        } else if ( rql2Mongo.isFirst() ) {
            // case rql contains first() or one() operator
            rqlResult.result = rql2Mongo.firstOne(finder)
        } else {
            finder.distinct( rql2Mongo.distinct() )
            rqlResult.result = finder
        }

        return rqlResult

    }

    /**
     * searches database with rql provided in url
     * @param serverFilter filter provided by business logic
     * @param options
     * @param transform
     * @return
     */
    Object findRqlRepository(FindOptions options, TransactionContext ctx ,Consumer<EntityContext>  transform = null) {

        def result
        long count = -1

        if (ctx.getHttpContext() && options?.primaryController ) {
            RqlResult rqlResult = getRqlFinder( options,ctx )
            result = rqlResult.result
            count = rqlResult.count

            applyFind(result, count, options, ctx, transform)
        } else {
            result = this.repository.find(options?.serverFilter)
                    .limit(getQueryMaxLimit(ctx, options.noLimit))
                    .query(options?.query).cacheAdd(false)

            applyFind(result, count, options, ctx, transform)
        }

        // apply find post transformations

    }

    /**
     *
     * @param options
     * @param tctx
     * @param transform
     * @return
     */
    Object findRqlProvider(FindOptions options, TransactionContext tctx, Consumer<EntityContext>  transform = null) {
        //initialize read context for custom provider closure
        ReadContext ctx = new ReadContext(
                transactionContext: tctx,
                model: options.model?:repository.model(),
                options: options,
                rootEntity: options.rootEntity,
                service : this,
                repository: this.repository
        )

        //call custom provider. result is memory collection
        Collection<? extends Map> result = options.provider.apply(ctx)
        if ( result == null)
            return null

        options.set('cloneEntity', true)

        // apply rql on data returned from custom provider
        applyFindMemory(result, options, ctx.transactionContext, transform)

    }


    Object findRqlSubEntity(FindOptions options, TransactionContext tctx, Consumer<EntityContext>  transform = null) {

        //implementation is based on custom data provider
        // in this case custom data provider returns all subordinate entities from root entity
        options.provider = (EntityContext tx) -> {
            CoreEntityContext ctx = (CoreEntityContext) tx
            ctx.rootEntity = repository.getByEntityId(options.rootEntityId)
            // find all subordinate entities in root entity
            return (Collection<? extends Map>) (ctx.rootEntity[subEntityProperty]) ?: []
        }
        // execute custom provider method
        findRqlProvider(options, tctx, transform)

    }

    /**
     * searches enum cache with rql provided in url
     * available for repositories implementing full cache provider only
     * @param serverFilter filter provided by business logic
     * @param dtoModel
     * @param transform
     * @return
     */
    Object findRqlCache(FindOptions options, TransactionContext ctx, Consumer<EntityContext>  transform = null) {

        Assert.isInstanceOf(EnumFullCacheRepository,repository )?.message( 'search in cache is available only for full cache repositories')

        EnumFullCacheRepository erepo = (EnumFullCacheRepository) repository
        // return all data from cache

        TraversableTypedEnumCache<MapExt> findCache = erepo.findCache()
        String tag = findCache.tag()

        if ( options.primaryController) {
            def http = ctx.getHttpContext()
            if (http) {
                //if called from controller and whole enum tag not changed then return not modified
                if (buildInfoETag.apply(http.request(), http.response(), tag)) {
                    return HttpStatus.NOT_MODIFIED
                }
            }
        }

        List data = findCache.find(EnumSet.of(EnumSearchMode.Current, EnumSearchMode.Past, EnumSearchMode.Future), CoreEntityFinder.truePredicate)
        // set cloning mode
        options.set('cloneEntity', true)

        //apply rql on all data returned from cache
        applyFindMemory(data, options, ctx, transform)

    }

    /**
     * Apply rql on memory collection
     * @param data
     * @param options
     * @param ctx
     * @param transform
     * @return
     */
    Object applyFindMemory(Collection data, FindOptions options, TransactionContext ctx, Consumer<EntityContext>  transform) {
        Object result
        long count = -1

        if (ctx.getHttpContext()) {
            //if called from web service
            //create rql builder
            QueryBuilder rql2Mongo = new QueryBuilder(ctx.getHttpContext().rqlRequest())


            List<Bson> additionalFilters = []
            if(options.serverFilter != null)
                additionalFilters.add(options.serverFilter)

            Bson securityFilter = repository.securityFilter(ctx)
            if ( securityFilter != null )
                additionalFilters.add(securityFilter)

            Bson validityFilter = repository.validityFilter()
            if ( validityFilter != null )
                additionalFilters.add(validityFilter)

            Bson requiredFilter = repository.requiredFilter(ctx)
            if ( requiredFilter != null )
                additionalFilters.add(requiredFilter)

            if ( !additionalFilters.isEmpty()) {
                Bson filter = additionalFilters.size()==1?additionalFilters.first(): Filters.and(additionalFilters)
                Predicate<MapExt> predicate = bsonPredicate.create(filter)
                if(predicate != null)
                    rql2Mongo.setPredicate(predicate)
            }

            //apply rql on data collection
            //boolean cloneEntity = options.get('cloneEntity')
            result = rql2Mongo ( hasSelect -> {
                // as a side effect if rql contains select() operator skip cloning entity as it is already cloned
 /*               if ( hasSelect)
                    cloneEntity = false*/
                return data
            })

            count = rql2Mongo.count()

            //set clone entity flag back to options
 //           options.set('cloneEntity', cloneEntity)
        } else {
            //if not executed from web service there is no rql and we can return original data collection
            options.set('cloneEntity', true)
            result = data
        }

        //apply post process transformations on result
        applyFind(result, count, options, ctx, transform)
    }

    Object applyXSelect(Object entity, TransactionContext ctx) {
        RqlRequest rqlRequest = ctx?.httpContext?.rqlRequest()
        XSelect xSelect = rqlRequest?.xSelect(repository.getRequiredProjection())
        Object result = entity
        if ( xSelect != null ) {
            result = xSelect.apply(result)
        }
        return result
    }

    /**
     * Applies post transformations on rql result
     * @param result
     * @param options
     * @param ctx
     * @param transform
     * @return
     */
    Object applyFind(Object result, FindOptions options, TransactionContext ctx, Consumer<EntityContext>  transform) {
        applyFind(result, -1, options, ctx, transform)
    }

    Object applyFind(Object result, long count, FindOptions options, TransactionContext ctx, Consumer<EntityContext> transform) {
        boolean cloneEntity = options.get('cloneEntity')
        // In context of create/update transaction we need to clone entity
        // to avoid change of created/updated entities e.g. by applying get transformations
        if ( ctx.isTransactionScope())
            cloneEntity = true

        if(result instanceof Iterable){
            result = Traversable.traversable( (Iterable)result )
        }

        if ( result instanceof Traversable ) {
            //regular case find returns list

            // create context for resolving enum values to labels
            EnumResolverContext resolverCtx = createResolverContext(ctx, options, repository)
             List out = []
            ReadContext ectx = resolverCtx.ctx

            //iterate whole list of found entities
            result.forEach( (Object o) -> {
                Map item = (Map)o

                MapExt map = item instanceof MapExt ? (MapExt)item: MapExt.create(repository.model(),item)

                ctx.entityManager.initCache()
                //clone entity if needed
                if ( CloneUtils.containsNative(map) )
                    ectx.entity = CloneUtils.cloneToExt(map)
                else
                    ectx.entity = cloneEntity ? CloneUtils.clone(map) : map

                if ( !options.provider)
                    ectx.entity = safeTransformGet(ectx)

                if (!options.noSecurity) {
                    new PermissionEvaluator(permissionService, ectx, ectx.getModel().readPermissions, null).evalRead()
                }

                if ( options.primaryController)
                    ectx.entity = (MapExt)applyXSelect(ectx.entity,ctx)
                //for each entity apply get post-process transformations

                out << applyTransformation(resolverCtx, transform)
            })

            //resolve enum values to labels
            if ( options.resolveEnums )
                resolverCtx.resolver.apply()

            // apply standard paging headers if executed from web service
            if (ctx.getHttpContext()) {
                if(result instanceof ExternalEntityFinder){
                    count = ((ExternalEntityFinder)result).externalCount(count)
                }

                ctx.getHttpContext().rqlRequest().apply(out, count)
            }

            //return transformed list
            result = out

        } else if ( result instanceof Map ) {
            //case rql contains first() or one() and that is why returns object instead of list

            // create context for resolving enum values to labels

            EnumResolverContext resolverCtx = createResolverContext(ctx, options,repository)


            EntityContext ectx = resolverCtx.ctx
            ctx.entityManager.initCache()

            MapExt input =  result instanceof MapExt ? (MapExt)result : MapExt.create(repository.model(),result)

            //clone entity if needed
            if ( CloneUtils.containsNative(input) )
                ectx.entity = CloneUtils.cloneToExt(input)
            else
                ectx.entity = cloneEntity ? CloneUtils.clone(input) : input

            //apply get post-process transformations
            if ( !options.provider)
                ectx.entity = safeTransformGet(ectx)

            if (!options.noSecurity)
                new PermissionEvaluator(permissionService, ectx, ectx.model.readPermissions, null ).evalRead()

            if ( options.primaryController)
                ectx.entity  = (MapExt)applyXSelect(ectx.entity ,ctx)

            result = applyTransformation(resolverCtx, transform)

            //resolve enum values to labels
            if ( options.resolveEnums )
                resolverCtx.resolver.apply()
        }

        //return transformed result
        return result
    }

    /**
     * validate entity after get. can be overriden
     * e.g. schema validation can be implemented here
     *
     * @return original entity or json node converted from entity (schema validator for optimization reason converts entity to json and returns
     */
    MapExt validateOutputJsonGet(MapExt entity, String schemaName, DslObject model) {
        return entity
    }

    @Autowired
    BsonPredicate bsonPredicate

    /**
     * searches enum cache by id
     * available for repositories implementing enum cache provider only
     * @param serverFilter filter provided by business logic
     * @param dtoModel
     * @param transform
     * @return
     */

    MapExt getByEntityIdCache(Object entityId, TransactionContext ctx, GetOptions options) {
        //get entity from cache along with entity tag value
        EnumCacheRepository erepo = (EnumCacheRepository) repository
        TaggedEntity<MapExt> entityTag = erepo.cache().findWithTag(options.rootEntityId?:entityId)

        // if server filter provided in input options then apply filter and return null if filter does not match
        if ( options.serverFilter && entityTag != null ) {
            Predicate<MapExt> predicate = bsonPredicate.create(options.serverFilter)
            if ( !predicate.test(entityTag.entity))
                entityTag = null
        }

        // if entity not found provide proper exception to client
        if (entityTag == null) {
            if ( options.primaryController)
            // if called from controller return 404 resource not found
                throw new FrameworkException(ApplicationExceptions.RESOURCE_NOT_FOUND,null, entityId)
            else
            // if called internally return 500 internal server error
                throw new FrameworkException(ApplicationExceptions.ENTITY_NOT_FOUND,null, entityId)
        }

        if ( options.primaryController) {
            HttpContext http = ctx.getHttpContext()
            if (http) {
                //if called from controller and entity tag not changed then return not modified
                if (buildInfoETag.apply(http.request(), http.response(), entityTag.tag)) {
                    options.notModified = true
                    return null
                }
            }
        }

        //entities returned from cache must be cloned because
        // post-process transformations will change entity data
        options.set('cloneEntity', true)

        return entityTag.entity

    }

    MapExt getByEntityIdJson(Object entityId, Consumer<EntityContext>  transform = null) {
        getByEntityIdJson(entityId, null, transform)
    }

    MapExt getByEntityId(Object entityId, Consumer<EntityContext>  transform = null) {
        getByEntityId(entityId, null, transform)
    }

    GetOptions initOptions(GetOptions options) {
        if (!options)
            options = new GetOptions()

        applyGetOptions(options)
        return options
    }

    /**
     * Retrieves entity from database by entity Id. Validates by output json schema.
     * Expands enum values to labels.
     * This method is used by controller to provide web service output
     * @param entityId
     * @param options
     * @param transform
     * @return
     */
    MapExt getByEntityIdJson(Object entityId, GetOptions options, Consumer<EntityContext> transform = null) {
        options = initOptions(options)
        options.primaryController = true
        MapExt retval = getByEntityIdInternal(entityId, options, transform)

        //validate by output schema
        return validateOutputJsonGet(retval,
                options?.schemaName ?: schemaFullNameGet(options),
                options.model)

    }

    /**
     * Retrieves entity from database by entity Id.
     * Expands enum values to labels
     * This method is used internally e.g. by batch processes
     * @param entityId
     * @param options
     * @param transform
     * @return
     */
    MapExt getByEntityId(Object entityId, GetOptions options, Consumer<EntityContext> transform = null) {
        options = initOptions(options)
        getByEntityIdInternal(entityId, options, transform)
    }

    /**
     * Retrieves entity by Id and searches entity data for given dms file Id.
     * @param entityId
     * @param fileId
     * @param options
     * @return Returns true if entity contains fileId otherwise false
     */
    boolean containsFileId( Object entityId, String fileId, GetOptions options) {

        options.resolveEnums = false
        MapExt entity = getByEntityId( entityId, options )

        boolean found = false
        ObjectTraverse dmsIdTraverse = new ObjectTraverse( options.model?:getModelGet()).closure( ctx -> {
                DslModelItem meta = ctx.meta
                if (meta instanceof DslProperty && meta.dmsId) {
                    if (fileId == ctx.value) {
                        found = true
                    }
                }

                return null
        })
        dmsIdTraverse.apply(tctx(), entity ,entity)
        return found

    }



    /**
     * Retrieves entity from database by entity Id.
     * Expands enum values to labels
     * @param entityId
     * @param options
     * @param transform
     * @return
     */
    MapExt getByEntityIdInternal(Object entityId, GetOptions options, Consumer<EntityContext>  transform) {
        Map retVal

        TransactionContext tctx = tctx()
        if (options?.provider != null) {
            // case options contains custom data provider closure

            // initialize read context
            ReadContext ctx = new ReadContext(
                    transactionContext: tctx,
                    model: options.model?:repository.model(),
                    repository: repository,
                    service : this,
                    options: options
            )
            ctx.set('entityId', entityId)

            // call custom data provider
            retVal = options.provider.apply(ctx).first()
        } else {
            if (repository instanceof EnumCacheRepository)
            // case entity is cached
                retVal = getByEntityIdCache(entityId, tctx, options)
            else {
                // case entity is from standard database repository
                for (int i = 1; i <= QueryUtils.MAX_RETRY_COUNT; i++) {
                    try {
                        retVal = getByEntityIdRepository(entityId, options)
                        break
                    } catch (Exception ex) {
                        if (ApplicationEnvironment.clientFactory.isDbRetryException(ex)) {
                            sleep(i * 50)
                        } else 
                            throw ex
                    }
                }
            }
            
            
        }

        // if entity is cached on UI immediately return
        if ( options.notModified )
            return null

        // do post-process actions on retrieved entity
        retVal = applyEntity(entityId, retVal, tctx, options, transform)

        // return retrieved entity
        return retVal
    }

    /**
     * Retrieves entity from database repository
     * @param entityId
     * @param options
     * @return
     */
    MapExt getByEntityIdRepository(Object entityId, GetOptions options) {
        TransactionContext ctx = tctx()
        Bson filter
        Bson projection

        if ( ctx.getHttpContext() && options?.primaryController ) {
            Rql2Mongo rql2Mongo = Rql2Mongo.call(
                    transformRql(ctx.getHttpContext().rqlQuery),
                    ctx.getHttpContext().rqlRequest(),
                    new RqlModelFilterHandler(false, this.repository.model(), ctx.timeZone))

            if (rql2Mongo.filter && options?.serverFilter)
                filter = Filters.and(rql2Mongo.filter, options?.serverFilter)
            else
                filter = rql2Mongo.filter ?: options?.serverFilter

            if (rql2Mongo.projection != null && options?.query?.projection != null)
                projection = Projections.fields(rql2Mongo.projection, options.query.projection)
            else
                projection = rql2Mongo.projection ?: options?.query?.projection

            if (projection != null && repository.requiredProjection)
                projection = Projections.fields(Projections.include(repository.requiredProjection), projection)
        }
        repository.findByEntityId(options.rootEntityId?:entityId)
                .filter(filter).query(options?.query).projection(projection)
                .cacheAdd(ctx.isTransactionScope()).first()
    }

    MapExt safeTransformGet(EntityContext ctx) {
        Boolean oldFlag
        TransactionContext tctx = ctx.transactionContext
        if ( tctx.transactionScope) {
            oldFlag = (Boolean)tctx.cloneCachedEntity
            tctx.cloneCachedEntity = true
        }
        MapExt result = transformGet(ctx)
        if ( tctx.transactionScope)
            tctx.cloneCachedEntity = oldFlag

        return result
    }

    ITraverse transformRql (ITraverse rql ) {
        if (extensionBean) {
            return extensionBean.transformRql(rql)
        } else
            return rql
    }

    MapExt transformGet(EntityContext ctx) {
        if (extensionBean) {
            Map newEntity = extensionBean.transformGet(ctx)
            if ( newEntity == null )
                return ctx.entity

            return MapExt.create ( ctx.model, newEntity, merge, null )
        }

        return ctx.entity
    }

    Map transformCreate(Map patch) {
        if (extensionBean!=null) {
            return extensionBean.transformCreate(patch)
        } else
            return patch
    }

    Map transformUpdate(Map patch) {
        if (extensionBean!=null) {
            return extensionBean.transformUpdate(patch)
        } else
            return patch
    }

    /**
     * Applies post process transformations for entity get by Id
     * @param entityId
     * @param entity
     * @param tctx
     * @param options
     * @param transform
     * @return
     */
    MapExt applyEntity(Object entityId, Map input, TransactionContext tctx, GetOptions options, Consumer<EntityContext> transform) {
        tctx.entityManager.initCache()

        //throw proper exception if entity does not exists
        if (input == null) {
            if ( options.primaryController )
                throw new FrameworkException(ApplicationExceptions.RESOURCE_NOT_FOUND,null, entityId)
            else
                throw new FrameworkException(ApplicationExceptions.ENTITY_NOT_FOUND,null, entityId)
        }

        // create resolver context for resolving enum values to labels
        EnumResolverContext resolverCtx = createResolverContext(tctx, options,repository)

        ReadContext ctx = resolverCtx.ctx
        MapExt entity = input instanceof MapExt?(MapExt)input:MapExt.create(repository.model(),input)

        if ( options.rootEntityId ) {
            //for root entity context find subordinate entity
            ctx.rootEntity = entity
            entity = MapUtils.getId(entity,subEntityProperty,entityId)
        }

        // In context of create/update transaction we need to clone entity
        // to avoid change of created/updated entities e.g. by applying get transformations
        boolean cloneEntity = options.get('cloneEntity')
        if ( ctx.transactionContext.isTransactionScope())
            cloneEntity = true

        ctx.entity = entity
        //apply rql operators on entity
        if ( options.primaryController ) {
            QueryBuilder rql2Mongo = new QueryBuilder(ctx.transactionContext.getHttpContext().rqlRequest())
            if (repository.requiredProjection) {
                rql2Mongo.addReqProj(repository.requiredProjection)
            }

            ctx.entity = (MapExt)rql2Mongo ( hasSelect ->
                hasSelect || !cloneEntity ? entity : CloneUtils.clone(entity)
            )
            if ( CloneUtils.containsNative(ctx.entity) )
                ctx.entity = CloneUtils.cloneToExt(ctx.entity)
        } else {
            if ( CloneUtils.containsNative(ctx.entity) )
                ctx.entity = CloneUtils.cloneToExt(ctx.entity)
            else if ( cloneEntity )
                ctx.entity = CloneUtils.clone(ctx.entity)
        }

        if ( !options.provider)
            ctx.entity = safeTransformGet(ctx)

        if (!options.noSecurity)
            new PermissionEvaluator(permissionService, ctx, ctx.model.readPermissions, null ).evalRead()
        // execute specific get transformation logic

        //apply specific business transformation from input
        applyTransformation(resolverCtx, transform)

        //apply enum values resolve to labels
        if ( options.resolveEnums )
            resolverCtx.resolver.apply()

        // return transformed result entity
        if ( options.primaryController ) {
            Object result = applyXSelect(ctx.entity, tctx)
            Assert.isInstanceOf (MapExt,result) ?.message("XSelect clause did not returned entity")
            return (MapExt)result
        } else
            return ctx.entity
    }

    Map createEditableProperties(ReadContext ctx) {
        addMeta(ctx)
        return ctx.entityMap
    }

    @Override
    Map createInfo(Map<String,String> map, GetOptions options ) {
        // initialize read context
        ReadContext readContext = new ReadContext(
                transactionContext: tctx(),
                model: options.model?:modelCreate,
                repository: repository,
                service : this,
                options: options
        )

        try {
            readContext.entity = MapExt.create(readContext.model, map)
            if ( readContext.model.defaultValues != null)
                readContext.model.defaultValues.accept(readContext)
        } catch (Exception ex){
            throw new FrameworkException(ValidationExceptions.MODEL_VALIDATION_ERROR, ex)
        }
        createEditableProperties(readContext)
        // create resolver context for resolving enum values to labels
        EnumResolverContext resolverCtx = createResolverContext(readContext.transactionContext, options,repository)

        ReadContext ctx = resolverCtx.ctx
        ctx.entity = readContext.entityMap
        if ( !options.provider)
            ctx.entity = safeTransformGet(ctx)
        //apply enum values resolve to labels

        MapExt result = applyTransformation(resolverCtx, null)
        if ( options.resolveEnums )
            resolverCtx.resolver.apply()

        return result
    }

}
