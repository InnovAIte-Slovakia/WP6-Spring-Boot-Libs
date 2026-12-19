package com.gratex.bl.mongo

import com.gratex.bl.application.ApplicationEnvironmentStatic
import com.gratex.bl.context.CoreEventContext
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.dsl.DslProperty
import com.gratex.bl.exception.FrameworkException
import com.gratex.bl.exception.code.ApplicationExceptions
import com.gratex.bl.exception.code.InfrastructureExceptions
import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.persistence.*
import com.gratex.bl.model.EntityModel
import com.gratex.bl.object.MapExt
import com.gratex.bl.observability.ObservabilityUtils
import com.gratex.bl.util.CloneUtils
import com.gratex.bl.util.MapDiffUtils
import com.gratex.bl.util.MapPathResolver
import com.gratex.bl.util.MapUtils
import com.mongodb.MongoBulkWriteException
import com.mongodb.bulk.BulkWriteResult
import com.mongodb.client.MongoCollection
import com.mongodb.client.model.UpdateOptions
import com.mongodb.client.result.DeleteResult
import com.mongodb.client.result.UpdateResult
import groovy.transform.CompileStatic
import org.bson.Document

//import io.micrometer.core.instrument.Metrics

import org.bson.conversions.Bson
import org.bson.types.ObjectId
import org.springframework.beans.factory.annotation.Autowired

import java.util.concurrent.TimeUnit

@CompileStatic
class MongoEntityRepository extends MongoReadRepository {

    protected static final String mongoTransactionEventHandler = 'mongoTransactionEventHandler'
    protected static final String dmsDocumentCommitHandler = 'dmsDocumentCommitHandler'


    MongoEntityRepository(EntityModel modelBean) {
        super(modelBean)
    }

    @Override
    MapExt clone (MapExt entity) {
       return CloneUtils.clone(entity)
    }

    MapExt getEntityDiff ( MapExt value, MapExt original, MapDiffUtils.DiffMode mode) {
        //case delete when original is null, make full diff then
        MapExt diff = MapDiffUtils.diff(value, original, mode)
        return diff
    }

    MapExt createHistoryItem (MapExt entity, MapExt original, ObjectId eventId = null ) {
        if ( !historyEnabled)
            return null

        DslObject _history = (DslObject)entity.getModel().pathItems('_history')
        if ( _history == null )
            return null

        boolean isDelete = (original == null)

        Map diff = extensionBean != null?
                extensionBean.historyDiff(entity, original, isDelete?PersistAction.delete: PersistAction.update)
                :getEntityDiff ( isDelete && !deleteAsInvalidate?new MapExt(entity.getModel()):entity,
                original, MapDiffUtils.DiffMode.HISTORY)

        if (diff == null) {
            return null
        }

        if ( isDelete)
            original = entity

        MapExt revOriginal = (MapExt)original._revision
        MapExt revEntity = (MapExt)entity._revision
        MapExt modified = (MapExt)(revEntity.modified)
        MapExt modifiedOrig = (MapExt)(revOriginal.modified)

        //TODO: add getClientCallId
        MapExt result = MapExt.create(_history)
        result.dateFrom = modifiedOrig.date
        result.dateTo = modified.date
        result.user = modified.user
        result.transactionId = revOriginal.transactionId
        result.revisionId = revOriginal.revisionId
        result.caller = revOriginal.caller
        result.diff = diff
        result.entityId = entityId(entity).toString()
        result.deleted = isDelete

        if ( result.getModel().objectProperties.containsKey('state'))
            result.state = original.string('workflow.state')

        MapUtils.applyParentFk(result, entity)

        if ( eventId )
            result.eventId = eventId

        return result

    }

    @Autowired(required = false)
    List<PersistenceListener> persistenceListeners

    void insertOne (MapExt entity , TransactionContext tctx) {

        List<PersistenceContext> sub = []
        MapUtils.recursiveInsertMap(entity,null,null,sub)
        MapExt insertMap = sub.last().entity
        adjustCreate(insertMap)

        EntityRepositoryExtension.ApplyChangeEnum result = extensionBean?.applyInsert( entity, sub)
        if ( result == EntityRepositoryExtension.ApplyChangeEnum.SKIP_CHANGE )
            return

        applyInsertSub(entity,sub, tctx)

        if(persistenceListeners != null){
            for(l in persistenceListeners){
                l.onInsert(entity)
            }
        }

    }

    List<PersistenceContext> makeDbDiff (MapExt entity, MapExt original) {
        List<PersistenceContext> sub = []
        MapDiffUtils.diff(entity, original, sub, MapDiffUtils.DiffMode.DATABASE)
        //TODO: check this behaviour with mongo
         if ( sub.isEmpty())
            return null //should never happen as _revision is always changed
        PersistenceContext last = sub.last() //this is root entity

        if ( sub.size() == 1 ) {
            if (last.dbDiff == null || last.dbDiff.isEmpty())
                return null
            if ( last.dbDiff.size() == 1 && last.dbDiff.containsKey('_revision')) {
                //diff contains only _revision
                Boolean valid = MapPathResolver.path(last.dbDiff, '_revision.valid')
                //special case delete , valid has change to false inside _revision
                if (Boolean.FALSE.equals(valid)) {
                    return sub
                }
                //restore original revision in entity
                entity.put('_revision', original.get('_revision'))
                return null
            }
        }

        return sub

    }


    /**
     * Makes physical update of entity
     * @param entity
     * @param original
     * @param eventId
     * @param tctx
     * @return UpdateResult from mongo or null if no diff and no update performed
     */

    void updateOne ( MapExt entity, MapExt original , boolean valid, TransactionContext tctx) {

        List<PersistenceContext> sub = makeDbDiff(entity, original)

        if (sub == null)
            return // no change skip update

        Map dbDiff = sub.last().dbDiff //by convention the root diff is the last

        if (dbDiff == null)
            return // no change skip update

        //call custom update/delete but ignore in case of _error
        //   if ( dbDiff.get('_error') == null ) {
        EntityRepositoryExtension.ApplyChangeEnum customResult = valid ?
                extensionBean?.applyUpdate(entity, original, dbDiff, sub) :
                extensionBean?.applyDelete(entity)

        if (customResult == EntityRepositoryExtension.ApplyChangeEnum.SKIP_CHANGE)
            return
        //UpdateResult.acknowledged(1, 1, null)

        if (customResult == EntityRepositoryExtension.ApplyChangeEnum.ENTITY_CHANGED) {
            //if entity changed then make diff again
            sub = makeDbDiff(entity, original)
        }
        //   }

        MapExt historyItem = (tctx.currentUser == null && batchSkipHistory) ? null : createHistoryItem(entity, original)
        applyUpdateSub(entity, original, sub, historyItem, tctx)

        if(persistenceListeners != null){
            for(l in persistenceListeners){
                l.onUpdate(entity, dbDiff)
            }
        }
    }

    void deleteOne (MapExt entity, TransactionContext tctx) {

        EntityRepositoryExtension.ApplyChangeEnum result = extensionBean?.applyDelete( entity)
        if ( result == EntityRepositoryExtension.ApplyChangeEnum.SKIP_CHANGE )
            return

        MapExt historyItem = (tctx.currentUser == null && batchSkipHistory)?null:createHistoryItem( entity, null )
        applyDeleteSub(entity, historyItem, tctx)

        if(persistenceListeners != null){
            for(l in persistenceListeners){
                l.onDelete(entity)
            }
        }
    }


    /**
     * Applies relative operation inc or mul
     * @param operation
     * @param entity
     * @param event
     * @param data
     * @param tctx
     * @return UpdateResult from mongo operation
     */

    @Override
    void beforePersist(EntityContext ctx) {
        //move this to event context
        applyValidations.apply(ctx, (MapExt) ctx.entity )
    }

    void applyPersistRules( EntityContext ectx, boolean valid ) {
        MapExt entity = (MapExt)( ectx.rootEntity ?: ectx.entity )
        CoreEventContext ctx = new CoreEventContext(
                entity: entity,
                original: ectx.original,
                entityId: ectx.entityId,
                repository: this,
                model: model(),
                service: ectx.service,
                transactionContext: ectx.transactionContext,
                extensions: ectx.extensions(),
                options: ectx.options,
                warnings: ectx.warnings,
                // save rules read the running workflow (action, transition), e.g. the sla-bridge event
                // Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model google/claude-sonnet-5-5
                workflow: ectx.workflow,
                delete: !valid
        )
        TransactionContext tctx = ectx.transactionContext

        ctx.original = original(entity,tctx)
        
        tctx.saveMode = true
        applyRules.apply(ctx, entity)

        addCommitDmsIdEvent(entity, tctx)
        handleBeforePersist(ctx)
    }

    void applyPersistInternal( EntityContext ectx, boolean valid ) {
        //create unique id clause before new revision is set in setSystemFields

        MapExt entity = ectx.rootEntity ?: ectx.entityMap
        TransactionContext tctx  = ectx.transactionContext
        MapUtils.resetModelRecursive( entity, model() )
//        boolean isNew =  isNew (entity)
        setSystemFields(entity, valid , ectx.subEntityMode, tctx, false)
    }
/*

    @Override
    void writeAll ( TransactionContext ctx ) {

    }
*/

    @Override
    void applyPersist(EntityContext ctx) {
        applyPersistInternal(ctx, true )
        applyPersistRules(ctx, true)
    }

    @Override
    void applyDelete(EntityContext ctx) {
        applyPersistInternal(ctx, false )
    }

    Map<String,List<EntityRepository.BulkContext>>  splitBulkCommands ( List<EntityRepository.BulkContext> commands ) {
        Map<String, List<EntityRepository.BulkContext>> result = [:]
        if (!commands)
            return result

        Set unique = new HashSet<>()

        for (;;) {
            List<EntityRepository.BulkContext> unsafe = []
            unique.clear()
            for (bctx in commands) {
                String colName = bctx.subCollectionName

                Object uniqueId = bctx.entity.getUniqueId()
                if (unique.add(uniqueId)) {
                    List<EntityRepository.BulkContext> safe = result.get(colName)
                    if (safe == null) {
                        safe = []
                        result.put(colName, safe)
                    }
                    safe.add(bctx)
                } else
                    unsafe.add(bctx)

            }

            if (!unsafe)
                break
            commands = unsafe

        }
        //sort by main collection then by name to minimize deadlocks
        return result.sort (( entry1, entry2) -> {
            int srt = subCollectionCompare(entry1) <=> subCollectionCompare(entry2)
            return  srt == 0 ? entry1.key <=> entry2.key: srt

        })
    }

    int subCollectionCompare(Map.Entry<String,List<EntityRepository.BulkContext>> entry){
        EntityRepository.BulkContext bctx = entry.value.first()
        return entry.key.is(bctx.repository.collectionName)?1:0
    }

    void applyOneBatch (Map.Entry<String,List<EntityRepository.BulkContext>> entry, TransactionContext tctx) {

        List<EntityRepository.BulkContext> bulk = entry.value
        DslObject dslModel = subCollections==null?model():subCollections.get(entry.key)
        if ( dslModel == null )
            dslModel = model()

        MongoCollection<Document> col = clientFactory.getCollection(connectionName,
                entry.key,
                dslModel)

        String collectionName = col.namespace.collectionName
        int insertCount = 0
        int updateCount = 0
        int deleteCount = 0

        List<EntityRepository.BulkContext> deleteMany = []

        for ( cmd in bulk ) {
            if ( cmd.action == PersistAction.create )
                insertCount++
            else if ( cmd.action == PersistAction.update )
                updateCount++
            else if ( cmd.action == PersistAction.delete )
                deleteCount++
            else
                deleteMany.add(cmd)
        }

        long startTime = System.currentTimeMillis()
        BulkWriteResult result
        if ( !deleteMany.isEmpty() ) {

            bulkWriteSpecific(col, deleteMany, tctx)
            ObservabilityUtils.intCounter(ApplicationEnvironmentStatic.applicationGroup + '_deleted_rows', [
            'operation': 'delete-many',
            'collection': collectionName,
            'query-name' :collectionName + '-delete-many'
            ],
            deleteMany.size())

            bulk = bulk.findAll( item -> item.action != PersistAction.deleteMany )

        }

        if ( bulk.isEmpty() )
            return

        result = bulkWriteSpecific(col, bulk, tctx)

        int staleUpdateCount = bulk.size() - result.getInsertedCount() - result.getMatchedCount()

        if ( staleUpdateCount > 0 ) {
            ObservabilityUtils.intCounter(ApplicationEnvironmentStatic.applicationGroup + '_stale_update_errors',
            [
                    'operation': 'write',
                    'collection': collectionName,
                    'query-name' :collectionName + '-write'
            ], staleUpdateCount)

            throw new FrameworkException(ApplicationExceptions.STALE_CHECK_ERROR, [ collection : collectionName ], null)
        }

        if ( insertCount > 0 ) {
             ObservabilityUtils.intCounter(ApplicationEnvironmentStatic.applicationGroup + '_inserted_rows',   [
                    'operation': 'insert',
                    'collection': collectionName,
                    'query-name' :collectionName + '-write'
            ],insertCount)
        }

        if ( updateCount > 0 ) {
              ObservabilityUtils.intCounter(ApplicationEnvironmentStatic.applicationGroup + '_updated_rows',   [
                    'operation': 'update',
                    'collection': collectionName,
                    'query-name' :collectionName + '-write'
            ],updateCount)
        }

        if ( deleteCount > 0 ) {
            ObservabilityUtils.intCounter(ApplicationEnvironmentStatic.applicationGroup + '_deleted_rows',   [
                    'operation': 'delete',
                    'collection': collectionName,
                    'query-name' :collectionName + '-write'
            ],deleteCount)
        }

        long elapsed = System.currentTimeMillis() - startTime
        ObservabilityUtils.timer(ApplicationEnvironmentStatic.applicationGroup + '_query_duration',[
                'operation': 'write',
                'collection': collectionName,
                'query-name' :collectionName + '-write'
        ],elapsed, TimeUnit.MILLISECONDS)

        if (elapsed > 5000){
            log.warn("SLOW Batch write time: $elapsed , collection: ${collectionName} , repository: ${this.beanName} , inserted: $insertCount , updated: $updateCount , deleted: $deleteCount , deleteMany: ${deleteMany.size()}")
        }else{
            if ( log.isInfoEnabled())
                log.info("Batch write time: $elapsed , collection: ${collectionName} , repository: ${this.beanName} , inserted: $insertCount , updated: $updateCount , deleted: $deleteCount , deleteMany: ${deleteMany.size()}")
        }

    }

    @Override
    boolean applyBatch (List<EntityRepository.BulkContext> commands, BulkOptions options, TransactionContext tctx) {

        Map<String,List<EntityRepository.BulkContext>> split = splitBulkCommands(commands)
        if (split==null || split.isEmpty())
            return false

        for (entry in split) {
            int errorCount = 0
            List<EntityRepository.BulkContext> bulk = entry.value
            if ( entry.value.isEmpty())
                continue

            if ( log.isInfoEnabled()) {
                StringBuilder summaryInfo = new StringBuilder()
                int i =0
                for ( bctx in bulk) {
                    if ( i < 100)
                        summaryInfo.append("${bctx.entityId},")
                    else {
                        summaryInfo.append(" ... skipped content")
                        break
                    }
                    i++
                }

                //           if ( !options.evalEvents )
                log.info("Batch query: db.${entry.key}, repository: ${this.beanName}, events: ${options.evalEvents},entities: ${summaryInfo}")
            }
            try {
                applyOneBatch(entry, tctx)
            } catch (MongoBulkWriteException ex) {
                //attach exception with

                ex.writeErrors.each (  error -> {
                    EntityRepository.BulkContext ctx = bulk[error.index]
                    if (options.evalEvents && error.code == 11000) {
                        //in event eval mode we ignore duplicate index on system _id field and entityId field as implementation of deduplication
                        //there is no better detection than regex on message text
                        if ( error.message.contains( 'index: _id_' ) ||
                                ( ctx.repository.pkIndexName != null && error.message.contains( 'index: ' +  ctx.repository.pkIndexName )))
                            return
                    }

                    ctx.error = error
                    errorCount++
                })
            } catch (FrameworkException ex) {
                throw ex
            } catch (Exception ex) {
                if ( clientFactory.isDbRetryException(ex))
                    throw ex
                else
                    // WARNING: may report wrong collection if underlying call accesses another collection
                    throw new RuntimeException("Mongo bulk exception: db.${this.collection}, repository: ${this.beanName}, events: ${options.evalEvents}" ,ex)
            }

            StringBuilder errorInfo = errorCount > 0 ? new StringBuilder() : null

            RepositoryManager repositoryManager = tctx.entityManager.repositoryManager(this)

            for ( bctx in bulk) {
                bctx.repository = this
                bctx.transactionContext = tctx
                bctx.meta = model()

                if ( bctx.error == null) {
   //                 repositoryManager.addSubmitEvent( bctx.entity, tctx)
                    options.successHandler?.accept(bctx)
                    onDataChanged(bctx.action, bctx.entity)
                } else {
                    options.errorHandler?.accept(bctx)
                    //cannot rollback as the first version is probably lost
                    if ( bctx.subCollectionName == null )
                        repositoryManager.evict((String)bctx.entityId)

                    errorInfo.append("id: ${bctx.entityId} , op: ${bctx.command.class.simpleName}, error: {$bctx.error}\n")
                }
            }

            if (errorCount > 0) {
                throw new FrameworkException(InfrastructureExceptions.INTERNAL_DB_WRITE_ERROR, null,errorInfo.toString())
            }
        }
        return true

    }

    @Override
    DeleteResult deleteManyExecute (Bson filter , int top) {
        DeleteResult result = collection(null).deleteMany(filter, top)
        return result
    }

    @Override
    UpdateResult updateManyExecute (Bson filter, Bson update, UpdateOptions updateOptions) {
        UpdateResult result = updateOptions ==null ? collection(null).updateMany(filter,update)
                :collection(null).updateMany(filter,update, updateOptions)
        return result
    }

}
