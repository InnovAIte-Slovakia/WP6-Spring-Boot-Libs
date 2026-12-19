package com.gratex.bl.batch

import com.gratex.bl.application.ApplicationEnvironment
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
abstract class BatchSimpleTaskProcessor extends BatchProcessor {

    abstract void handle(Map context)

    @Override
    void execute(Map context) {
        Throwable lastEx
        for (int i = 1; i < QueryUtils.MAX_RETRY_COUNT ; i++) {
            try {
                ApplicationEnvironment.tctx().entityManager.setPreloadEntity(true)
                if (handleCanBatchBegin(context) != null)
                    return

                SkipReason skipReason = createBatchInstance(context)
                if (skipReason == null) {
                    handle(context)
                }
                finalizeBatch(context, null, skipReason)
                return
            } catch (Throwable ex) {
                if (ApplicationEnvironment.clientFactory.isDbRetryException(ex)) { //the last time is error
                    ApplicationEnvironment.tctx().entityManager.clear()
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
}
