package com.gratex.bl.batch


import com.gratex.bl.application.ApplicationEnvironment
import com.gratex.bl.application.ApplicationEnvironmentStatic
import com.gratex.bl.events.graph.IStage
import com.gratex.bl.exception.FrameworkException
import com.gratex.bl.exception.code.ApplicationExceptions
import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.cron.*
import com.gratex.bl.interfaces.events.BatchExecutionEvent
import com.gratex.bl.interfaces.events.Event
import com.gratex.bl.interfaces.service.EntityService
import com.gratex.bl.log.MdcLog
import com.gratex.bl.object.MapExt
import com.gratex.bl.observability.ObservabilityUtils
import com.gratex.bl.scope.ExecutionScopeRunnable
import com.gratex.bl.util.LogUtils
import com.gratex.bl.util.QueryUtils
import com.mongodb.client.model.Filters
import groovy.transform.CompileStatic
import org.bson.types.ObjectId

//import com.gratex.opentracing.TracerX
//import com.gratex.opentracing.SpanX

import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.BeanNameAware
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.ApplicationContext
import scala.util.control.NonFatal

import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit

import static com.gratex.bl.events.async.AsyncService.run

@CompileStatic
abstract class BatchProcessor implements BatchExecutionEvent, Runnable, BeanNameAware, ExecuteAsync, IStage<Map> {
    String beanName

    static final protected Logger log = LoggerFactory.getLogger(BatchProcessor.class)

    @Autowired
    CronService cronService

    @Autowired
    CronCoordinator cronCoordinator

    @Autowired
    ApplicationContext applicationContext

    @Autowired
    ApplicationEnvironment applicationEnvironment
/*
    @Autowired
    BatchPageSizeLimiter pageSizeLimiter*/

    @Autowired
    LockManager lockManager

    Logger getLogger() {
        return log
    }

    /**
     *
     * @return specific/extended service used to manage persistent batch instance entities.
     * If null is returned (the default) then batch framework does not handle batch instance entities at all
     * model for batch instance must be BatchInstance model or its extension
     */
    EntityService getBatchInstanceService() {
        return null
    }

    Integer getPageSize(Map context) {
        return null
    }

    int getPageSizeInternal(Map context) {
        Integer size = (Integer) context.get('pageSize')
        if (size != null)
            return size
        Integer regValue = getPageSize(context)
        size = regValue != null ? regValue : 500

        context.put('pageSize', size)
        return size
    }

    void onBatchBegin(Map context) {

    }

    void onBatchEnd(Map context, Throwable failure, SkipReason skipReason) {

    }

    @Override
    CompletableFuture<Void> start(Map map) {
        return cronCoordinator.submit(new ExecutionScopeRunnable(() -> startInternal(map)))
    }
/**
 * Stops batch instance due to exception
 * @param ex
 */
    void stop(Throwable ex) {
        throw new InterruptException(ex.getMessage() + ' in ' + beanName, ex)
    }

    /**
     * Stops batch instance with some message
     * @param message
     */
    @Override
    void stop() {}

    void stopBatch() {
        cronCoordinator.stop(beanName)
    }

/*    CompletableFuture done(){
        CompletableFuture cf = new CompletableFuture()
        cf.complete(null)
        cf
    }

    CompletableFuture error(Throwable ex){
        CompletableFuture cf = new CompletableFuture()
        cf.completeExceptionally(ex)
        cf
    }*/

    void initCallContext() {
        TransactionContext tctx = applicationContext.getBean(TransactionContext.class)
        tctx.setBatchScope(true)
        tctx.setCallerName("BatchProcessor#$beanName")
    }

    void initServerCallId() {
        String serverCallId = new ObjectId().toString()
        MdcLog.setServerCallId(serverCallId)
    }

    Runnable startInternal(Map context) {
        return runTask(() -> {
            initCallContext()
            initServerCallId()
            execute(context)
        })
    }

    void execute(Map context) {}

    interface StopRun extends Runnable, Stoppable {}

    Runnable runTask(Runnable runnable) {
        //     Lock lock = lockManager.getLock(beanName)
        if (!cronCoordinator.running(beanName)) {
            CronTask cronTask = cronCoordinator.register(beanName, new StopRun() {
                @Override
                void stop() {
                    BatchProcessor.this.stop()
                }

                @Override
                void run() {
                    runnable.run()
                }
            })

            long start = System.currentTimeMillis()

            cronTask.run()

            long sysTime = System.currentTimeMillis()
            long elapsed = sysTime - start
            ObservabilityUtils.timer(ApplicationEnvironmentStatic.applicationGroup + '_batch_duration', [
                    'scope': 'batch',
                    'batch': beanName
            ], elapsed, TimeUnit.MILLISECONDS)
        }
    }

    String dailyCode() {
        LocalDate now = LocalDate.now()
        return "$beanName-$now"
    }

    String monthlyCode() {
        LocalDate now = LocalDate.now()
        //TODO: month for 2 places
        return "$beanName-${now.year}-${now.monthValue.toString().padLeft(2, '0')}".toString()
    }

    String yearlyCode() {
        LocalDate now = LocalDate.now()
        return "$beanName-${now.year}".toString()
    }

    String quarterlyCode() {
        LocalDate now = LocalDate.now()
        int quarter = (now.monthValue - 1).intdiv(4)
        return "$beanName-${quarter}".toString()
    }

    String getBatchInstanceCode() {
        return null
    }

    SkipReason canBatchBegin(Map context) {
        return null
    }

    protected SkipReason createBatchInstanceInternal(Map context) {
        EntityService service = getBatchInstanceService()
        String batchCode = getBatchInstanceCode() ?: (String) context.batchInstanceId

        MapExt batchInstance

        if (batchCode != null) {
            batchInstance = service.repository.getByEntityId(batchCode)
            if (batchInstance.status != 'running')
                return SkipReason.AlreadyExecuted
        }

        if (batchInstance == null) {
            //try find existing running batch instance for the case batch was interrupted due to e.g. OOMKill
            batchInstance = service.repository.find(Filters.and(
                    Filters.eq('batchId',beanName),
                    Filters.eq('status','running')
            )).first()

            if ( batchInstance == null) {
                Map batchBody = [
                        batchId: beanName,
                        parent : context.parentInstanceId,
                        status : 'running',
                        started: LocalDateTime.now(ZoneId.of("UTC").normalized())

                ]

                if (batchCode != null) {
                    batchBody.code = batchCode
                }

                batchInstance = service.create(batchBody, ctx -> {

                    Map params = [batchId: beanName]
                    params << context
                    if (ctx.entity.get('parent') == null)
                        ctx.addEvent(new Event(
                                nextRetryDelay: Duration.ofSeconds(600),
                                maxRetryCount: Integer.MAX_VALUE,
                                executionTime: ctx.transactionContext.transactionTime.plusSeconds(600),
                                beanName: 'executeAsyncEventHandler',
                                parameters: params
                        ))
                })
            }

            context.batchInstanceId = service.repository.entityId(batchInstance)
        }
        onBatchBegin(context)
        return null

    }

    SkipReason createBatchInstance(Map context) {

        EntityService service = getBatchInstanceService()

        SkipReason result
        for (int i = 1; i <= QueryUtils.MAX_RETRY_COUNT; i++) {
            try {
                if (service == null) {
                    log.warn("Batch started: $beanName")
                    onBatchBegin(context)
                    return null
                }

                service.tctx().entityManager.clear()
                result = lockManager.lock(globalLock(), 5, TimeUnit.MINUTES, () -> {
                    return createBatchInstanceInternal(context)
                })
                break
            } catch (TimeoutException ex) {
                if(Thread.currentThread().isInterrupted()){
                    throw ex
                }
                if ( i == QueryUtils.MAX_RETRY_COUNT)
                    throw ex
                sleep(50000 * i)
            } catch (Exception ex) {
                if (isRetryException(ex)) {
                    log.warn("Batch start retry write : $beanName, inner ex: ${ex.getMessage()}", ex)
                    sleep(500 * i)
                } else {
                    log.error("Batch start write error :  $beanName", ex)
                    throw ex
                }
            }
        }

        if (result == null)
            log.warn("Batch started: $beanName , instance: ${context.batchInstanceId}")
        else
            log.info("Batch skipped: $beanName , reason: $result")
        return result
    }

    boolean isRetryException(Throwable failure) {
        if (failure instanceof FrameworkException && failure.code == ApplicationExceptions.STALE_CHECK_ERROR.code)
            return true
        if ( ApplicationEnvironment.clientFactory.isDbRetryException(failure) )
            return true

        return false
    }


    SkipReason handleCanBatchBegin(Map context) {
        for (int i = 1; i <= QueryUtils.MAX_RETRY_COUNT; i++) {
            try {
                applicationEnvironment.tctx().entityManager.clear()
                SkipReason skipReason = lockManager.lock(globalLock(), 5, TimeUnit.MINUTES, () -> {
                    return canBatchBegin(context)
                })

                String instanceStr = (String) context.batchInstanceId
                if (skipReason != null && context.batchInstanceId != null &&
                        (skipReason != SkipReason.AlreadyExecuted || context.eventId != null)) {
                    completeBatchInstance(context, null, instanceStr, skipReason)
                }
                return skipReason
            } catch (TimeoutException ex) {
                if(Thread.currentThread().isInterrupted()){
                    throw ex
                }
                if ( i == QueryUtils.MAX_RETRY_COUNT)
                    throw ex
                sleep(50000 * i)
            } catch (Exception ex) {
                if (isRetryException(ex)) {
                    log.warn("Batch retry can batch begin : $beanName, inner ex: ${ex.getMessage()}", ex)
                    sleep(500 * i)
                } else {
                    log.error("Batch can batch begin write error :  $beanName", ex)
                    throw ex
                }
            }
        }
    }

    void completeBatchWrite(Map context, Throwable failure, String instanceStr, SkipReason skipReason) {

        EntityService service = getBatchInstanceService()
        TransactionContext tctx = ApplicationEnvironment.tctx()

        tctx.entityManager.clear()
        tctx.renewTransactionTime()
        String batchInstanceId = (String) context.batchInstanceId
        if (service != null && batchInstanceId != null) {

            MapExt batchInstance = service.repository.getByEntityId(batchInstanceId)
            if (batchInstance != null && batchInstance.string('status') != 'running')
                return

            service.update(batchInstance, ctx -> {
                MapExt map = ctx.entity

                LocalDateTime finished = LocalDateTime.now( ZoneId.of("UTC").normalized() )
                LocalDateTime started = (LocalDateTime) map.started

                map.finished = finished
                map.duration = Duration.between(started.atZone( ZoneId.of("UTC").normalized() ), finished.atZone( ZoneId.of("UTC").normalized() ))

                MapExt event = ctx.repository.events(map, tctx)?.find(m -> m.beanName == 'executeAsyncEventHandler')
                if (event != null) {
                    ctx.repository.removeEvent(map, event.objectId('eventId'), tctx)
                }
                map.status = failure != null ? 'failed' : 'completed'

                try {
                    onBatchEnd(context, failure, skipReason)
                } catch (Throwable ex) {
                    LogUtils.error(logger, "Batch handler onBatchEnd execution failed for batch: $beanName , instance: $instanceStr", ex)
                    if (failure == null) {
                        failure = ex

                        //execute for 2nd time now with failure
                        onBatchEnd(context, failure, skipReason)
                    }

                }

                if (failure != null) {
                    Map error = LogUtils.toError(failure, ctx.transactionContext, true)
                    map.error = error
                    map.status = 'failed'
                }

            })
        } else {
            onBatchEnd(context, failure, skipReason)
        }
    }

    void completeBatchInstance(Map context, Throwable failure, String instanceStr, SkipReason skipReason) {

        for (int i = 1; i <= QueryUtils.MAX_RETRY_COUNT; i++) {
            try {
                /*                   JsonEntityService service = getBatchInstanceService()
                    if (service == null) {
                        onBatchEnd(context, failure, skipReason)
                        return
                    }*/

                if (failure != null)
                    logger.error("Batch completed with error: $beanName $instanceStr", failure)

                lockManager.lock(globalLock(), 5, TimeUnit.MINUTES, () -> {
                    completeBatchWrite(context, failure, instanceStr, skipReason)
                })
                if ( failure != null )
                    throw failure
                break
            } catch (TimeoutException ex) {
                if(Thread.currentThread().isInterrupted()){
                    throw ex
                }
                if ( i == QueryUtils.MAX_RETRY_COUNT)
                    throw ex
                sleep(50000 * i)
            } catch (Exception ex) {
                if (isRetryException(ex)) { //the last time is error
                    logger.warn("Batch completed retry #: $i , bean: $beanName , instance: $instanceStr , inner ex: ${ex.getMessage()}", ex)
                    sleep(500 * i)
                } else {
                    logger.error("Batch completed write error in bean: $beanName , instance: $instanceStr", ex)
                    throw ex
                }
            }
        }

    }

    String globalLock() {
        return null
    }

    void finalizeBatch(Map context, Throwable failure, SkipReason skipReason = null) {

        String instanceStr = ''

        //  Span span = Metrics.span('batch-'+beanName+'-finalizeBatch')
        try {
            instanceStr = context.batchInstanceId != null ? ", instance: ${context.batchInstanceId}" : ''

            if (skipReason === SkipReason.RetryLater)
                return

            //if this is the main job (has instance str) and some nodes failed to process chunks
            if (!instanceStr.isEmpty() && BatchTimeoutException.contains(failure)) {
                log.warn("Batch retry : $beanName $instanceStr", failure)
                return
            }
            if (failure != null) {
                LogUtils.error(log, "Batch execution failed for batch: $beanName instance: $instanceStr", failure)
                //     span.addEvent(failure)
            } else if (skipReason == null)
                log.warn("Batch completed: $beanName $instanceStr")

            completeBatchInstance(context, failure, instanceStr, skipReason)

        } catch (Exception innerEx) {
            LogUtils.error(log, "Batch completion failed for batch: $beanName instance: $instanceStr", innerEx)
            completeBatchInstance(context, innerEx, instanceStr, skipReason) //   span.addEvent(innerEx)
        }
    }

    @Override
    void run() {
        startInternal([:])
    }

    /**
     * support for ExecuteAsync
     * @return
     */
    @Override
    String internalBatchId(Serializable params) {
        return batchId ((Map) params)
    }

    String batchId(Map params) {
        return beanName
    }

    /**
     * support for ExecuteAsync from event handler
     * @param params
     */
    @Override
    Runnable run(Serializable params) {
        Map context = (Map) params
        return startInternal(context)
    }

    CompletableFuture<Void> runAsync(Map context) {
        run(beanName, (Serializable) context)
    }

    @Override
    void runAsync(EntityContext ctx, Map context) {

        if (batchInstanceService == null)
            run(beanName, (Serializable) context)
        else {

            createBatchInstanceInternal(context)

            Map params = [batchId: beanName]
            params << context

            ctx.repository.addEvent((MapExt) ctx.entity, new Event(
                    beanName: 'entityExecuteAsyncEventHandler',
                    parameters: params,
                    immediate: true
            ), ctx.transactionContext)
        }
    }

    // TODO
    boolean isNonFatal(Throwable t) {
        if (t instanceof InterruptedException)
            return true
        else
            return NonFatal.apply(t)

    }
}
