package com.gratex.bl.batch


import com.gratex.bl.exception.FrameworkException
import com.gratex.bl.exception.code.InfrastructureExceptions
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.persistence.*
import com.gratex.bl.interfaces.service.EntityService
import com.gratex.bl.object.MapExt
import com.gratex.bl.util.Assert
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired

import java.sql.Connection

import static com.gratex.bl.util.MapPathResolver.path

@CompileStatic
abstract class BatchRepositoryProcessor extends BatchProcessor {

    abstract EntityService getEntityService()

    @Autowired
    RegistryService registryService

    abstract boolean processEntity()

    boolean cacheEntity() {
        processEntity()
    }
    /**
     * @return basic bson query
     */
    AnyQuery getQuery(Map context) {
        return null
    }

    AnyQuery getQuery() {
        return null
    }

    AnyQuery getPageQuery(Map context) {
        return null
    }

    AnyQuery getPageQuery() {
        return null
    }

    /**
     * created to make API backward compatible
     * @param context
     * @return
     */
    AnyQuery queryInternal(Map context) {
        AnyQuery qry = getQuery(context)
        if (qry != null)
            return qry
        return getQuery()
    }

    AnyQuery queryPageInternal(Map context) {
        AnyQuery qry = getPageQuery(context)
        if (qry != null)
            return qry
        qry = getPageQuery()
        if (qry != null)
            return qry

        return queryInternal(context)
    }

    /**
     *
     * @return repository bean
     */
    EntityService getEntityService(Map context) {
        return getEntityService()
    }

    EntityRepository getEntityRepository(Map context) {
        return getEntityService(context).repository
    }

    BulkOptions getBulkOptions(Map context) {
        int size = getPageSizeInternal(context)
        return new BulkOptions(
                bulkSize: size > 0 ? size : 2000,
                isolationLevel: Connection.TRANSACTION_READ_UNCOMMITTED
        )  //bulk size is default 100
    }


    boolean validityFilter() {
        return true
    }

    Integer getPageSize(Map context) {
        return registryService.getInt('batch.' + beanName + '.pageSize')
    }

    void onPageBegin(Map context) {

    }

    void onPageEnd(Map context) {

    }
//
//    void applyInvalidatedEntities(Map context, TransactionContext tctx) {
//        Map<Object,Exception> invalidatedEntities =(Map<Object,Exception>) context.get('invalidatedEntities')
//        if  (invalidatedEntities != null ) {
//            EntityRepository repository = getEntityRepository(context)
//            tctx.withTransaction( () -> {
//                for (entry in invalidatedEntities)
//                    repository.invalidateEntity(entry.key, entry.value, tctx)
//            })
//        }
//    }

    boolean processDataInterval(Map context, EntityRepository repository, EntityFinder finder, TransactionContext tctx) {

        List<MapExt> records = finder.toArray()
        if (records.isEmpty())
            return false
        context.records = records

        onPageBegin(context)

        for (rec in records) {
            context.record = rec
            if (processEntity())
                context.entityId = repository.entityId(rec)

            callHandle(context)
        }
        onPageEnd(context)


    }

    /**
     *
     * @param context
     * @param interval
     * @param repository
     * @param finder
     * @param tctx
     * @param options
     * @return true if some data were processed otherwise false
     */
    boolean processDataIterative(Map context, EntityRepository repository, EntityFinder finder, TransactionContext tctx) {
        boolean first = true
        boolean result = false

        finder.findFirst(rec -> {
            if (first) {
                tctx.nested(() -> {
                    SkipReason skipReason = createBatchInstance(context)
                    if (skipReason != null)
                        return true
                })
                onPageBegin(context)
                first = false
            }

            context.record = rec
            if (processEntity())
                context.entityId = repository.entityId(rec)

            callHandle(context)

            result = true
            return false
        })
        if (result) {
            onPageEnd(context)
        }

        return !first
    }


    /**
     * executes business logic per entity id
     * @param context contains entityId (provided by framework) and other job params provided when job started
     *
     */
    abstract void handle(Map context)

    MapExt record(Map context) {
        MapExt record = path(context, 'record')
        Assert.notNull(record)?.message("Current record not available. Probably entityId is returned. Consider preload mode")
        return record
    }

    MapExt entity(Map context) {
        Assert.isTrue(processEntity())?.message("Entity processing mode is not set. Consider process enntity mode")
        MapExt record = path(context, 'record')
        Assert.notNull(record)?.message("Current record not available. Probably entityId is returned. Consider preload mode")
        return record
    }

    Object entityId(Map context) {
        Object entityId = context.entityId
        Assert.notNull(entityId)?.message("Current entityId not available. Probably record is returned")
        return entityId
    }

/*    JsonEntityService findServiceByRepository(EntityRepository repository) {
        for ( JsonEntityService service in applicationContext.getBeansOfType(JsonEntityService).values()) {
            if ( repository.is(service.repository))
                return service
        }

        return null
    }*/


//    boolean invalidateOnException() {
//        return false
//    }

    void callHandle(Map context) {
        initServerCallId()
        try {
            handle(context)
        } catch (Exception ex) {
            Object entityId = this.processEntity() ? entityId(context) : null
//            if (entityId != null && invalidateOnException() &&
//                !( ex instanceof FrameworkException && ex.clientError &&
//                     !(ex.code in [ ApplicationExceptions.STALE_CHECK_ERROR.code]))) {   // ApplicationExceptions.ENTITY_INCONSISTENT.code ,
//                Map<Object,Exception> invalidatedEntities =(Map<Object,Exception>) context.get('invalidatedEntities')
//                if  (invalidatedEntities == null ) {
//                    invalidatedEntities = [:]
//                    context.put('invalidatedEntities', invalidatedEntities)
//                }
//                invalidatedEntities.put(entityId,ex)
//                transactionContext.entityManager.rollback(ex)
//            } else
            throw new FrameworkException(InfrastructureExceptions.BATCH_EXECUTION_ERROR, ex, entityId, beanName)
        }

    }
}
