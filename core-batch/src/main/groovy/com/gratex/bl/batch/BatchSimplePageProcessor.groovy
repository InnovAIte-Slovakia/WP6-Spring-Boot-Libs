package com.gratex.bl.batch

import com.gratex.bl.application.ApplicationEnvironment
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.persistence.BulkOptions
import com.gratex.bl.interfaces.persistence.EntityFinder
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.util.QueryUtils
import groovy.transform.CompileStatic

/**
 * Iterates in single thread using given finder using pages for better performance.
 * For each item executes closure. In closure the entity should be updated that way it no longer satisfies input query
 * (typically by changing some state on entity to processed ). Otherwise iterator will loop forever
 * This method process pages in single thread one by one.
 * @param <T>
 */
@CompileStatic
abstract class BatchSimplePageProcessor<T> extends BatchRepositoryProcessor {

    /**
     *
     * @return default sort clause by entity id. can be changed in derived class
     sort removed as it causes performance problems
        Bson getSort() {
        EntityRepository repository = getEntityService().repository
        String entityIdField = repository.entityIdField()
        ascending( entityIdField)
    }*/

    @Override
    Integer getPageSize(Map context) {
        Integer size = super.getPageSize(context)
        return size != null ? size :-1 //default behaviour is to process all entities by reading cursor as stream
    }

    @Override
    boolean processEntity() {
        return false
    }

    @Override
    void execute(Map context) {
        EntityRepository repository = getEntityRepository(context)
        TransactionContext tctx = repository.tctx()
        Throwable lastEx
        for (int i = 1; i < QueryUtils.MAX_RETRY_COUNT ; i++) {
            try {

                tctx.entityManager.setPreloadEntity(true)
                if (handleCanBatchBegin(context) != null)
                    return

                EntityFinder finder = repository.find()
                        .validityFilter(validityFilter())
                        .query(queryInternal(context))
                        .name(beanName + '.query')

                if (cacheEntity())
                    finder.cacheAdd(true)
                else
                    finder.cache(false)

                boolean processed = processFinder(context, false, repository, finder, tctx)
                finalizeBatch(context, null, processed ? null : SkipReason.EmptyEntityCursor)
                return
            } catch (Throwable ex) {
                if (ApplicationEnvironment.clientFactory.isDbRetryException(ex)) { //the last time is error
                    tctx.entityManager.clear()
                    log.warn("Batch $beanName retry #: $i , inner ex: ${ex.getMessage()}", ex)
                    sleep(500 * i)
                    lastEx = ex
                } else {
                    if (isNonFatal(ex)) {
                        finalizeBatch(context, ex)
                    }
                    throw ex
                }

            }
        }
        throw lastEx

    }

    /**
     *
     * @param context
     * @param interval
     * @param repository
     * @param finder
     * @param tctx
     * @return true if some data were processed otherwise false
     */
    boolean processFinder( Map context,boolean interval, EntityRepository repository, EntityFinder finder, TransactionContext tctx) {

        boolean result
        BulkOptions options = getBulkOptions(context)
        if ( options != null ) {
            tctx.bulk( options, ()->
                    result = interval?
                            processDataInterval( context, repository, finder , tctx):
                            processDataIterative( context, repository, finder , tctx)
            )
        } else
            result = interval?
                    processDataInterval( context, repository, finder , tctx):
                    processDataIterative( context, repository, finder , tctx)

        //applyInvalidatedEntities( context, tctx)
        return result
    }

}
