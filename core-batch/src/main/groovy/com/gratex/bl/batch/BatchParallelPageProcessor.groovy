package com.gratex.bl.batch

import com.gratex.bl.application.ApplicationEnvironment
import com.gratex.bl.application.ApplicationEnvironmentStatic
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.cron.BatchIntervalProcessor
import com.gratex.bl.interfaces.persistence.AnyQuery
import com.gratex.bl.interfaces.persistence.BulkOptions
import com.gratex.bl.interfaces.persistence.EntityFinder
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.ranges.BatchCoordinator
import com.gratex.bl.interfaces.ranges.Interval
import com.gratex.bl.interfaces.ranges.Intervals
import com.gratex.bl.interfaces.ranges.Range
import com.gratex.bl.interfaces.service.EntityService
import com.gratex.bl.object.MapExt
import com.gratex.bl.observability.ObservabilityUtils
import com.gratex.bl.util.CloneUtils
import com.gratex.bl.util.QueryUtils
import com.gratex.bl.utils.Pair
import com.mongodb.client.model.Filters
import groovy.transform.CompileStatic
import org.bson.conversions.Bson

//import io.micrometer.core.instrument.Metrics

import org.bson.types.ObjectId
import org.springframework.beans.factory.annotation.Autowired

import java.sql.Connection
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit
import java.util.function.Consumer

import static com.mongodb.client.model.Filters.*
import static com.mongodb.client.model.Projections.include
import static com.mongodb.client.model.Sorts.ascending

@CompileStatic
abstract class BatchParallelPageProcessor extends BatchRepositoryProcessor implements Consumer<BatchCoordinator<Range<Object>,Serializable>> {

    @Autowired
    BatchIntervalProcessor batchIntervalProcessor

    boolean processEntity() {
        return true
    }

    String entityIdField() {
        return null
    }

    String weightField() {
        return null
    }

    Bson getProjection(Map context) {
        return null
    }

    Bson getProjection() {
        return null
    }

    BulkOptions getBulkOptions(Map context) {
        return new BulkOptions(
                bulkSize: Integer.MAX_VALUE, // page is flushed only at the end
                isolationLevel: Connection.TRANSACTION_READ_UNCOMMITTED
        )  //bulk size is default 100
    }

    void onBatchCleanup(Map context,  List<Pair<ObjectId, Range<String>>>  uncommittedPages) {}

    EntityService getBatchPageUncommittedService() {
        return null
    }

    void onBulkCompensate(Map context, TransactionContext transactionContext) {
        Range<String> interval = (Range<String> )context.get('interval')
        onBatchCleanup(context, [new Pair<>(transactionContext.transactionId, interval)])
    }
    /**
     * created to make API backward compatible
     * @param context
     * @return
     */
    Bson projectionInternal( Map context ) {
        Bson proj = getProjection(context)
        if ( proj != null )
            return proj
        return getProjection()
    }

    Integer getNumberOfThreads(Map context) {
        return registryService.getInt('batch.' + beanName + '.numberOfThreads')
    }

    int getNumberOfThreadsInternal(Map context) {
        Integer number = (Integer)context.get('numberOfThreads')
        if ( number != null)
            return number

        Integer regValue =  getNumberOfThreads( context)
        number =  regValue?:4
        context.put('numberOfThreads', number)
        return number
    }

    @Override
    void stop () {
        batchIntervalProcessor.stopAll(beanName)
        log.warn("Batch parallel page processor $beanName stopAll")
    }

    boolean isBulkInsertMode() { return false }

    void splitPage(BatchCoordinator<Range<Object>,Serializable> batchCoordinator, Range<Object> inputRange, int ratio, EntityRepository repository, TransactionContext tctx) {

        Map context = (Map) CloneUtils.clone(batchCoordinator.right())
        //FIX: params are cloned, strange memory overwrites

        String entityIdField = entityIdField()
        if (entityIdField == null)
            entityIdField = repository.entityIdField()
        String weightField = weightField()

        AnyQuery query = queryInternal(context)

        //clear projection and sort as we project and sort by entityId
        query.projection(null)
        query.sort(null)

        List<Bson> andFilters = [
                (Bson) gte(entityIdField, inputRange.from()),
                (Bson) lte(entityIdField, inputRange.to())
        ]

        EntityFinder finder = repository.find()
                .filter(and(andFilters))
                .projection(weightField == null ? include(entityIdField) : include(entityIdField, weightField))
                .validityFilter(validityFilter())
                .query(query)
                .name(beanName + '.pageSplitQuery')
                .cache(false)
                .skipTypeConversion()
                .sort(ascending(entityIdField))

        Interval<Range<Object>> ranges = finder.closeableIterable().withCloseable ( iter -> {
            return Intervals.create(Intervals.map(iter, true,
                    record -> record[entityIdField],
                    record -> (weightField == null) ? 1 : (Integer) record[weightField]
            ), getPageSizeInternal(context).intdiv(ratio)?:1, getMaxWeightInternal(context).intdiv(ratio)?:1)
        })

        for ( range in ranges ) {
            try {
                Map context2 = (Map) CloneUtils.clone(batchCoordinator.right())
                context2.interval = range
                applyPage(context2, range, repository, tctx)
            } catch ( BatchPageSplitException ex) {
                splitPage( batchCoordinator, range, ratio * getSplitRatioInternal(), repository, tctx)
            }
        }
    }

    void applyPage ( Map context, Range<Object> range, EntityRepository repository, TransactionContext tctx ) {
        ObjectId pageInfo = null

        tctx.entityManager.setPreloadEntity(true)
        String entityIdField = entityIdField()
        if (entityIdField == null)
            entityIdField = repository.entityIdField()

        AnyQuery query = queryPageInternal(context)
        if (query.isEmpty()) {
            //in case of empty query do not execute it and don't call handle
            BulkOptions options = getBulkOptions(context).bulkInsertMode(isBulkInsertMode())
            if (options.isBulkInsertMode())
                options.compensationHandler(transactionContext -> {
                    onBulkCompensate(context, tctx)
                    if (pageInfo != null)
                        deletePageInfo(pageInfo)
                })
            tctx.bulk(options, () -> {
                if (isBulkInsertMode())
                    pageInfo = insertPageInfo(range, tctx)
                onPageBegin(context)
                onPageEnd(context)
            })
        } else {
            List<Bson> andFilters = [
                    (Bson) gte(entityIdField,range.from()),
                    (Bson) lte(entityIdField, range.to())
            ]
            Bson pageProjection = projectionInternal(context)
            EntityFinder finder = repository.find()
                    .filter(and(andFilters))
                    .validityFilter(validityFilter())
                    .projection(pageProjection)
                    .query(query)
                    .name(beanName + '.pageQuery')

            if (cacheEntity()) {
                finder.cacheAdd(true)
            } else
                finder.cache(false)

            pageInfo = processFinder(context, true, repository, finder, range, tctx)

        }
        if (pageInfo != null)
            deletePageInfo(pageInfo)
        tctx.entityManager.clear()
        tctx.clear()
    }

    @Override
    void accept(BatchCoordinator<Range<Object>,Serializable> batchCoordinator) {
        long start = System.currentTimeMillis()
        Throwable lastEx

        for (int i = 1; i < QueryUtils.MAX_RETRY_COUNT ; i++) {
            TransactionContext tctx
            EntityRepository repository
            try {
                Map context = (Map) CloneUtils.clone(batchCoordinator.right())
                initCallContext()
                initServerCallId()
                //FIX: params are cloned, strange memory overwrites
                Range<Object> interval =  batchCoordinator.left()
                context.interval = interval
                repository = getEntityRepository(context)

                tctx = repository.tctx()
                applyPage(context, interval, repository, tctx)
                return
            } catch ( BatchPageSplitException ex) {
                batchCoordinator.pause()
                splitPage( batchCoordinator, batchCoordinator.left(), getSplitRatioInternal(), repository, tctx)
            } catch (Throwable ex) {
                if (ApplicationEnvironment.clientFactory.isDbRetryException(ex)) { //the last time is error
                    tctx.entityManager.clear()
                    log.warn("Batch $beanName page retry #: $i , inner ex: ${ex.getMessage()}", ex)
                    sleep(500 * i)
                    lastEx = ex
                } else {
                    stop(ex)
                }
            } finally {
                long sysTime = System.currentTimeMillis()
                long elapsed = sysTime - start
                ObservabilityUtils.timer(ApplicationEnvironmentStatic.applicationGroup + '_batch_duration', [
                        'scope': 'page',
                        'batch': beanName
                ], elapsed, TimeUnit.MILLISECONDS)
            }
        }
        stop(lastEx)
    }

    ObjectId processFinder(Map context, boolean interval, EntityRepository repository, EntityFinder finder, Range<Object> range, TransactionContext tctx) {

        ObjectId pageInfo = null
        BulkOptions options = getBulkOptions(context)
        if ( options != null ) {
            options.bulkInsertMode(isBulkInsertMode())
            if (options.isBulkInsertMode()) {
                options.compensationHandler(transactionContext -> {
                    onBulkCompensate(context, tctx)
                    if (pageInfo != null)
                        deletePageInfo(pageInfo)
                })
            }

            tctx.bulk( options, ()-> {
                if (options.isBulkInsertMode()) {
                    pageInfo = insertPageInfo(range, tctx)
                }
                interval ?
                        processDataInterval(context, repository, finder, tctx) :
                        processDataIterative(context, repository, finder, tctx)
            })
        } else
            interval?
                    processDataInterval( context, repository, finder , tctx):
                    processDataIterative( context, repository, finder , tctx)

    //    applyInvalidatedEntities( context, tctx)
        return pageInfo

    }


    Integer getSplitRatio() {
        registryService.getLong('batch.' + beanName + '.splitRatio').intValue()
    }

    int getSplitRatioInternal () {
        Integer regValue = getSplitRatio()
        int ratio = regValue !=null ? regValue: 20
        return ratio

    }

    Integer getMaxWeight(Map context) {
        registryService.getLong('batch.' + beanName + '.maxWeight').intValue()
    }

    int getMaxWeightInternal (Map context) {
        Integer size = (Integer)context.get('maxWeight')
        if ( size != null)
            return size

        Integer regValue = getMaxWeight(context)
        size = regValue !=null ? regValue: getPageSizeInternal(context) * 100

        context.put('maxWeight', size)
        return  size

    }

    Interval<Range<Object>> interval(Map context) {
        EntityRepository repository = getEntityRepository(context)
        String entityIdField = entityIdField()
        if (entityIdField == null)
            entityIdField = repository.entityIdField()
        String weightField = weightField()

        AnyQuery query = queryInternal(context)

        //clear projection and sort as we project and sort by entityId
        query.projection(null)
        query.sort(null)
        EntityFinder finder = repository.find()
                .projection(weightField == null ? include(entityIdField) : include(entityIdField, weightField))
                .validityFilter(validityFilter())
                .query(query)
                .name(beanName + '.initQuery')
                .cache(false)
                .skipTypeConversion()
                .sort(ascending(entityIdField))

        return finder.closeableIterable().withCloseable ( iter -> {
            return Intervals.create(Intervals.map(iter, true,
                    record -> record[entityIdField],
                    record -> (weightField == null) ? 1 : (Integer) record[weightField]
            ), getPageSizeInternal(context), getMaxWeightInternal(context))
        })

    }

    ObjectId insertPageInfo( Range<Object> range, TransactionContext transactionContext) {

        EntityService pageService = getBatchPageUncommittedService()
        if ( pageService == null )
            return null
        MapExt page = pageService.create( [
            batchId: beanName,
            intervalFrom : range.from(),
            intervalTo : range.to(),
            transactionId : transactionContext.transactionId
        ] )

        transactionContext.entityManager.flush()
        return page.objectId('code')
    }

    void deletePageInfo( ObjectId pageInfo ) {

        EntityService pageService = getBatchPageUncommittedService()
        if ( pageService == null )
            return

        pageService.repository.deleteMany ( Filters.eq('code', pageInfo) )
    }

    void handleBatchCleanup(Map context) {
        EntityService pageService = getBatchPageUncommittedService()
        if (pageService == null)
            return
        Throwable lastEx
        TransactionContext tctx = pageService.repository.tctx()
        for (int i = 1; i < QueryUtils.MAX_RETRY_COUNT ; i++) {
            try {
                List< Pair<ObjectId,Range<String>>> uncommittedPages = pageService.repository.find(Filters.eq('batchId', beanName))
                        .toArray().collect(item -> new Pair<ObjectId,Range<String>>( item.objectId('transactionId'),
                                    new Range<String>(item.string('intervalFrom'), item.string('intervalTo'))))

                if (uncommittedPages.isEmpty())
                    return

                onBatchCleanup(context, uncommittedPages)

                pageService.repository.deleteMany(Filters.eq('batchId', beanName))
                return

            } catch (Throwable ex) {
                lastEx = ex
                if (ApplicationEnvironment.clientFactory.isDbRetryException(ex)) { //the last time is error
                    tctx.entityManager.clear()
                    log.warn("Batch $beanName compensation retry #: $i , inner ex: ${ex.getMessage()}", ex)
                    sleep(500 * i)
                } else {
                    break
                }
            }
        }
        throw lastEx
    }

    @Override
    Runnable startInternal(Map context) {
        runTask( ()-> {
            try {
                initCallContext()
                initServerCallId()
                ApplicationEnvironment.tctx().entityManager.setPreloadEntity(true)
                if ( isBulkInsertMode() )
                    handleBatchCleanup(context)

                SkipReason skipReason = handleCanBatchBegin(context)
                if (skipReason != null) {
                    finalizeBatch(context, null, skipReason)
                    return
                }

                Interval<Range<Object>> interval = interval(context)
                skipReason = interval.size() == 0 ? SkipReason.EmptyEntityCursor : null

                if (skipReason == null)
                    skipReason = createBatchInstance(context)
                if (skipReason == null) {
                    CompletableFuture cf = this.batchIntervalProcessor.apply(interval, getNumberOfThreadsInternal(context), beanName, (Serializable) context)
                    cf.get()
                    finalizeBatch(context, null)
                } else {
                    finalizeBatch(context, null, skipReason)
                }
            } catch (Throwable failure) {
                if (isNonFatal(failure)) {
                    logger.error("Non Fatal error in batch bean: $beanName", failure)
                    finalizeBatch(context, failure)
                } else {
                    logger.error("Fatal error in batch bean: $beanName", failure)
                }
                throw failure
            }
        })

    }

}
