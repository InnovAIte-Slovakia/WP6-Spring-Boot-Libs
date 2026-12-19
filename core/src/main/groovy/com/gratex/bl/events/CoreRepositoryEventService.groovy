package com.gratex.bl.events

import com.gratex.bl.application.ApplicationEnvironmentStatic
import com.gratex.bl.context.CoreEventContext
import com.gratex.bl.exception.FrameworkException
import com.gratex.bl.exception.code.InfrastructureExceptions
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.events.*
import com.gratex.bl.interfaces.monitoring.BeatService
import com.gratex.bl.interfaces.persistence.BulkOptions
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.persistence.RegistryService
import com.gratex.bl.log.MdcLog
import com.gratex.bl.object.ListExt
import com.gratex.bl.object.MapExt
import com.gratex.bl.observability.ObservabilityProvider
import com.gratex.bl.observability.ObservabilityUtils
import com.gratex.bl.util.Assert
import com.gratex.bl.util.LogUtils
import com.mongodb.client.model.Filters
import com.mongodb.client.model.Updates
import groovy.transform.CompileStatic
import io.opentelemetry.api.trace.SpanBuilder
import io.opentelemetry.api.trace.SpanKind
import io.opentelemetry.api.trace.StatusCode
import io.opentelemetry.context.Context
import io.opentelemetry.context.Scope
import org.bson.types.ObjectId
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.BeanNameAware
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.ApplicationContext
import org.springframework.context.ApplicationListener
import org.springframework.context.annotation.Lazy
import org.springframework.context.event.ContextRefreshedEvent

import java.time.Duration
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.concurrent.TimeUnit

//import io.micrometer.core.instrument.Metrics

/**
 * This bean provides feature for simple persistent registers (key/value pairs)
 * implemented in most effective way (direct use of mongo/jongo driver). The
 * registers can be used to store state of whole application, e.g. amount of
 * work or time period processed in some batch processes. Example can be CDC,
 * change data capture scenario where application copies/transforms data to some
 * other collections for reporting or data synchronization
 *
 */

@CompileStatic
abstract class CoreRepositoryEventService implements ApplicationListener<ContextRefreshedEvent>,
        RepositoryEventService, BeanNameAware, RealTimeEventFilter {
    static Logger logger = LoggerFactory.getLogger(CoreRepositoryEventService)

    @Autowired
    ApplicationContext applicationContext

    String beanName

    Map<String, EntityRepository> eventRepositories
    Map<String, RepositoryEventHandler> repositoryEventHandlers
    Map<String, Integer> eventPageSizes = [:]

    @Autowired
    RegistryService registryService

    @Override
    void onApplicationEvent(ContextRefreshedEvent event) {

        eventRepositories = applicationContext.getBeansOfType(EntityRepository.class).findAll (
                (String k, EntityRepository v) -> {

                    boolean isEventRepo = v.processEvents != Boolean.FALSE &&
                            v.properties().containsKey('_events')
                    if ( isEventRepo) {
                        Integer pageSize = registryService.getInt('event.' + v.beanName + '.pageSize')
                        if ( pageSize != null)
                            eventPageSizes.put(v.beanName, pageSize)
                    }
                    return isEventRepo
        }) ?: [:] as Map<String, EntityRepository>
        repositoryEventHandlers = applicationContext.getBeansOfType(RepositoryEventHandler.class)

    }

    boolean isAsyncEventHandler(String beanName) {
        if (repositoryEventHandlers == null) {
            return false
        }

        RepositoryEventHandler handler = repositoryEventHandlers.get(beanName)
        if (handler == null)
            return false

        return handler.isAsync()
    }

    void setBeanName(String name) {
        beanName = name
    }

//    boolean isRunningEntityId(String repoName, List<EventRef> running, Object entityId) {
//        for (ref in running) {
//            if (ref.beanName == repoName && ref.entityIds.contains(entityId)) {
//                return true
//            }
//        }
//        return false
//    }

    @Autowired(required = false)
    BeatService beatService

    int eventPageSize(EntityRepository repository) {
        return eventPageSizes.get(repository.beanName)?:10
    }

    @Override
    String componentId() {
        return beanName
    }

    @Lazy
    @Autowired
    EventService eventService

    abstract EntityRepository getEventRepository()

    @Autowired
    ObservabilityProvider observabilityProvider

    @Override
    void eval(EventRef eventRef, LocalDateTime threshold, boolean realTime) {
        //    Metrics.withSpan('event-event-eval', span -> {
        EntityRepository repository = eventRepositories.get(eventRef.beanName)
        if(repository == null){
            throw new RuntimeException('repository not found: '+eventRef)
        }
        TransactionContext tctx = repository.tctx()
        tctx.callerName = "EventService#${repository.beanName}"
        String serverCallId = new ObjectId().toString()
        MdcLog.setServerCallId(serverCallId)
        evalSync(repository, tctx, eventRef, null, realTime)
        //      })
    }

    @Override
    void evalSync(EntityRepository repository, TransactionContext tctx, EventRef eventRef, LocalDateTime threshold, boolean realTime, String... beanNames) {
        Collection<Object> entityIds = eventRef.entityIds

        //       tctx.setTransactionScope(true)
        int eventPageSize = eventRef.singleMode ? 1 : eventPageSize(repository)
        Exception lastEx
        if (entityIds.size() > eventPageSize) {
            List<List<Object>> parts = entityIds.collate(eventPageSize)

            int errorCount = 0
            for (item in parts) {
                preloadEntities(repository, item)
                lastEx = processInternal(repository, tctx, item, threshold, realTime, beanNames)
                if (lastEx != null) {
                    //immediate return if it is circuit breaker exception
                    if ( lastEx instanceof FrameworkException && lastEx.code == InfrastructureExceptions.EVENT_CIRCUIT_BREAKER.code)
                        break
                    errorCount++
                }

                if ( parts.size().intdiv(errorCount) < 4 )  // 25% are errors
                    break
            }

        } else {
            preloadEntities(repository, entityIds.toList())
            lastEx = processInternal(repository, tctx, entityIds, threshold, realTime, beanNames)
        }

        logger.info ("Processed event entities $entityIds")
        if (!entityIds.isEmpty() && lastEx != null ) {
            if ( lastEx instanceof FrameworkException && lastEx.code == InfrastructureExceptions.EVENT_CIRCUIT_BREAKER.code)
                throw lastEx  //optimization avoid inner circuit breaker exception
            throw new FrameworkException(InfrastructureExceptions.EVENT_CIRCUIT_BREAKER, null, lastEx, repository.beanName)
        }

    }

    void preloadEntities(EntityRepository repository, List<Object> entityIds) {
        logger.info("Preload event entities start  $entityIds")
        repository.findByEntityIds(entityIds).trackChanges(true).validityFilter(false)
                .securityFilter(false)
                .loadLazySubcollections(['_events']).forEach(r -> { })
        logger.info("Preload event entities finished $entityIds")
    }

    static int MAX_RETRY_COUNT = 100
    // implement only when events are stored in separate collection

    @Override
    Exception processInternal(EntityRepository repository, TransactionContext tctx, Collection<Object> entityIds, LocalDateTime threshold, boolean realTime, String... beanNames) {
        if (entityIds.isEmpty())
            return null

        tctx.setEventScope(true)
        tctx.setValidateMode(false)
        //       EntityManager manager = tctx.entityManager
        Exception lastEx = null
        int errCount = 0
        int allCount = 0
//        try {

        if (threshold == null)
            threshold = tctx.transactionTime

        tctx.renewTransactionTime()

        boolean circuitBreaker = tctx.bulk(new BulkOptions(
                evalEvents: true,
                errorHandler: (EntityRepository.BulkContext bctx) -> {
                    logger.error("Error while writing id: ${bctx.entityId} , repository: ${bctx.repository.beanName} , error: ${bctx.error.toString()}")
                },
                successHandler: (EntityRepository.BulkContext bctx) -> {
                    if (logger.isDebugEnabled())
                        logger.debug("Success while writing id: ${bctx.entityId} , repository: ${bctx.repository.beanName}")
                }
        ), () -> {
            for (Object entityId in entityIds) {
                CoreEventContext ctx

                MapExt entity

                String serverCallId = new ObjectId().toString()
                MdcLog.setServerCallId(serverCallId)

                allCount++
                logger.info("Start event on entity $entityId")
                tctx.withTransaction(() -> {

                    entity = repository.trackEntity(entityId, null, null, false)
                    //continue if entity nof found. Probably it was already deleted by another process
                    if (entity == null) {
                        allCount-- //set circuit breaker state like this record is ignored
                        logger.warn("Entity not found for event. Events will be deleted for processing, entityId : $entityId, repository : ${repository.beanName}")
                        deleteOrphanEvents(entityId)
                        return
                    }

                    if ( entity.bool('_eventsBlocked') ) {
                        logger.warn("Entity events are blocked. Field _eventsBlocked set to false : $entityId, repository : ${repository.beanName}")
                        entity._eventsBlocked = false
                    }

                    Long startTime = System.currentTimeMillis()
                    ctx = new CoreEventContext(
                            transactionContext: tctx,
                            entity: entity,
                            entityId: entityId,
                            original: repository.original(entity, tctx),
                            model: repository.model(),
                            repository: repository
                    )

                    boolean eagerProcessing = false
                    int eagerRepeat = 0
                    boolean entityChanged = false
                    List<? extends MapExt> pulled
                    //in case of eager event applied we need to repeat processing of events once more.
                    String status = 'success'
                    for (; eagerRepeat < MAX_RETRY_COUNT; eagerRepeat++) {
                        if (eagerRepeat >= 1 && !eagerProcessing)
                            break

                        ListExt<MapExt> events = repository.events(entity, tctx)
                        if (events == null) {
                            //fallback if preload fails
                            entity.initLoaded('_events', false)
                            events = repository.events(entity, tctx)
                        }

                        if (events == null || events.isEmpty())
                            break

                        Map<String, List<MapExt>> eventsByBean = events.findAll(event -> shouldEval(event, threshold, repository, beanNames))
                                .groupBy(event -> (String) event.beanName)

                        if (eventsByBean == null || eventsByBean.isEmpty())
                            break

                        boolean errorFound = false

                        StringBuilder sb = new StringBuilder()
                        sb.append("events on entity: $entityId in batch mode: ${ctx.transactionContext.httpContext == null}")
                        for (entry in eventsByBean) {
                            sb.append(" , eventHandler: ${entry.key} , count: ${entry.value.size()}")
                        }
                        sb.append(" , repository: ${repository.beanName} ")

                        logger.info("Evaluating " + sb.toString())

                        for (entry in eventsByBean) {
                            String k = entry.key
                            List<? extends MapExt> el = entry.value

                            RepositoryEventHandler handler = repositoryEventHandlers.get(k)
                            Assert.notNull(handler)?.message("Event handler bean name: ${k} not found entity id: ${entityId}")

                            //if executed as real time and handler is not real time skip all events for that handler
                            if ( handler.isAsync() && ( ctx.transactionContext.httpContext != null || ctx.transactionContext.asyncEventMode))
                                continue

                            pulled = handler.pull(el)
                            Map<ObjectId, Exception> errors = evalPulledEvents(handler, pulled, ctx)

                            //very special handling where events are already processed inside handler
                            if (ctx.get('eventsProcessed')) {
                                //reset flag for future use
                                ctx.set('eventsProcessed', false)
                                break
                            }

                            for (event in pulled) {

                                ObjectId eventId = event.objectId('eventId')
                                Exception ex = errors?.get(eventId)

                                if (ex != null) {
                                    status = 'fail'
                                    lastEx = ex
                                    repository.reportEventError(event, ex, tctx)
                                    errorFound = true
                                    entityChanged = true
                                    LogUtils.error(logger, "Error while evaluating event in handler bean: ${k} entity id: ${entityId} event id: ${eventId}", ex)
                                    if ( event.bool('blocked')) {
                                        entity._eventsBlocked = true
                                        LogUtils.error(logger, "Events processing blocked on entity entity id: ${entityId} event id: ${eventId}", ex)
                                    }
                                } else if (!handler.isRemoveByHandler()) {
                                    repository.removeEvent(entity, eventId, tctx)
                                    if (handler.isEager()) {
                                        eagerProcessing = true
                                    }
                                    entityChanged = true
                                }else{
                                    //schedule next retry on the event
                                    Duration delay = (Duration) event.nextRetryDelay
                                    event.nextRetryTime = tctx.transactionTime.plus(delay)
                                    entityChanged = true
                                }
                            }
                        }

                        if (errorFound) {
                            eagerProcessing = false
                            errCount++
                        }

                        logger.info("Completed " + sb.toString())

                        //break if there are no more events to process
                        if (!ctx.atLeastOneProcessed)
                            break

                        ctx.atLeastOneProcessed = false
                    }

                    if (entityChanged) {
                        //TODO: check if needed
                        if (!beanNames)
                            repository.setNewRevisionId(entity, tctx)


                        try {
                            repository.update(ctx)
                        } catch (Exception ex) {
                            logger.error(ex.getMessage(), ex)
                            status = 'fail'
                            lastEx = ex
                            errCount++
                            tctx.entityManager.repositoryManager(repository).rollbackTracked(repository.entityId(ctx.entity))
                            // handler for direct individual event update if entity update fails.
                            boolean blocked = false
                            if (pulled != null)
                                for (event in pulled)
                                    blocked = updateEventError(event, ex) || blocked

                            if ( blocked)
                                updateEntityEventsBlocked (repository, entity )
                        }
                    }

                    Long elapsed = System.currentTimeMillis() - startTime

                    ObservabilityUtils.timer(ApplicationEnvironmentStatic.applicationGroup + '_entity_event_duration', [
                            'status' : status,
                            'repository': repository.beanName
                    ], elapsed, TimeUnit.MILLISECONDS)

                    ObservabilityUtils.intCounter(ApplicationEnvironmentStatic.applicationGroup + '_entity_events', [
                            'status' : status,
                            'repository': repository.beanName
                    ], 1)

                    if (elapsed > 5000) {
                        logger.warn("SLOW Events time: $elapsed true, for entity: $entityId , repository: ${repository.beanName} , processed in time: $elapsed")
                    }

                })

                logger.info("Finished event on entity $entityId")
                if ( lastEx instanceof FrameworkException && lastEx.code == InfrastructureExceptions.EVENT_CIRCUIT_BREAKER.code)
                    break
            }


       //     entityIds.size() > this.eventPageSize.intdiv(4) &&  // check event page is at least 25% of maximum
       //             entityIds.size().intdiv(errCount) < 2 ) //

            if ( (lastEx instanceof FrameworkException && lastEx.code == InfrastructureExceptions.EVENT_CIRCUIT_BREAKER.code) ||
                    ( errCount > 0 && allCount > 3 && allCount.intdiv( errCount) <= 2 )) // at least 50% is error from the page where page size is not almost empty.
                return true //after flushing data circuit breaker is thrown

            return false
        })
        tctx.setEventScope(false)
        tctx.setValidateMode(true)

        if (circuitBreaker)
            return lastEx

        return null
    }

    boolean shouldEval(MapExt event, LocalDateTime threshold, EntityRepository repository, String... beanNames) {
        return !threshold.isBefore(event.dateTime('nextRetryTime')) &&
                event.disabled != true && event.blocked != true &&
                (!event.repository || event.repository == repository.beanName) &&
                (!beanNames || beanNames.contains((String) event.beanName))
    }

    void sortEvents(List<? extends MapExt> events) {

        events.sort(event -> event.dateTime('executionTime'))
    }

    /**
     *
     * @param handler
     * @param events
     * @param ctx
     * @return null if nothing was processed, map (event empty) if at least one event was processed
     */
    Map<ObjectId, Exception> evalPulledEvents(RepositoryEventHandler handler, List<? extends MapExt> events, CoreEventContext ctx) {
        Map<ObjectId, Exception> result = null
        boolean isOrdered = handler.isOrdered()
        boolean processOnlyFirstEvent = handler.processOnlyFirstEvent()
        sortEvents ( events )

        for (event in events) {
            Map spanContext = (Map) event.get('spanContext')
            Context context = spanContext != null && ctx.transactionContext.httpContext == null ?
                    observabilityProvider.extractContextFromEventMap(spanContext) :
                    Context.current()

            try (Scope scope = context.makeCurrent()) {

                SpanBuilder spanBuilder = observabilityProvider.tracer()
                        .spanBuilder("event " + event.string('beanName'))
                        .setSpanKind(SpanKind.INTERNAL)

                Integer retryCount = event.int32('retryCount')
                LocalDateTime nextRetryTime = event.dateTime('nextRetryTime')
                ctx.transactionContext.withTrace(spanBuilder, [
                        "entityId"     : event.string('entityId'),
                        "beanName"     : event.string('beanName'),
                        "repository"   : event.string('repository'),
                        "transactionId": event.objectId('transactionId').toString(),
                        "server"       : event.string('server'),
                        "retryCount"   : retryCount
                ] as Map<String, Object>, span -> {
                    Long startTime = System.currentTimeMillis()
                    String status = null
                    try {
                        ctx.atLeastOneProcessed = true
                        handler.eval(event, ctx)
                        status = 'success'
                        if (processOnlyFirstEvent)
                            return
                    } catch (Exception ex) {
                        logger.error(ex.getMessage(), ex)
                        status = 'fail'

                        span.setStatus(StatusCode.ERROR, ex.getMessage())
                        span.recordException(ex)

                        if (result == null)
                            result = [:]

                        result.put((ObjectId) event.eventId, ex)

                        if (ex instanceof FrameworkException && ex.code == InfrastructureExceptions.EVENT_CIRCUIT_BREAKER.code) {
                            status = 'circuit_breaker'
                            return
                        }

                        if (isOrdered || processOnlyFirstEvent)
                            return

                    } finally {
                        Long elapsed = System.currentTimeMillis() - startTime
                        ObservabilityUtils.timer(ApplicationEnvironmentStatic.applicationGroup + '_event_handler_call_duration', [
                                "retryCount": retryCount,
                                "status"    : status,
                                "beanName"  : event.string('beanName'),
                                "repository": event.string('repository')
                        ], elapsed, TimeUnit.MILLISECONDS)

                        ObservabilityUtils.intCounter(ApplicationEnvironmentStatic.applicationGroup + '_event_handler_calls', [
                                "retryCount": retryCount,
                                "status"    : status,
                                "beanName"  : event.string('beanName'),
                                "repository": event.string('repository')
                        ] , 1)

                        LocalDateTime end = LocalDateTime.now( ZoneId.of("UTC").normalized() )
                        Duration waitTime = Duration.between(nextRetryTime, end)

                        ObservabilityUtils.timer(ApplicationEnvironmentStatic.applicationGroup + '_event_handler_wait_duration', [
                                "retryCount": retryCount,
                                "status"    : status,
                                "beanName"  : event.string('beanName'),
                                "repository": event.string('repository')
                        ], waitTime.toMillis(), TimeUnit.MILLISECONDS)

                        if (elapsed > 5000) {
                            logger.warn("SLOW Event handler time: $elapsed , event bean: ${event.beanName} , for entity: ${ctx.entityId} , repository: ${ctx.repository.beanName} , processed in time: $elapsed , parameters: ${event.parameters}")
                        }
                        //       span.end()
                    }
                })
            }
        }
        return result
    }

    @Override
    boolean test(EventRef event, List<EventRef> running) {
        if(running == null) return true

        for(def e : running){
            if(e.entityIds == null || event.entityIds == null){
                if(event.beanName == e.beanName){
                    return false
                }
            }else if(event.beanName == e.beanName){
                if(e.entityIds.intersect(event.entityIds).size() > 0){
                    return false
                }
            }
        }

        return true
    }
    boolean updateEventError (MapExt event, Exception ex) {

        TransactionContext tctx = eventRepository.tctx()

        eventRepository.reportEventError(event, ex, tctx )
        boolean blocked = event.bool('blocked')

        eventRepository.updateMany (Filters.eq('eventId',event.get('eventId')) ,
                Updates.combine([
                        Updates.set('lastErrorStack', event.get('lastErrorStack')),
                        Updates.set('retryCount', event.get('retryCount')),
                        Updates.set('nextRetryTime', event.get('nextRetryTime')),
                        Updates.set('errors', event.get('errors')),
                        Updates.set('blocked', blocked)
                ]))

        return blocked
    }

    void updateEntityEventsBlocked (EntityRepository repository, MapExt entity) {
        def updates = [
                Updates.set('_eventsBlocked', true),
        ]

        repository.updateMany (Filters.eq(repository.entityIdField(), repository.entityId(entity)), Updates.combine(updates))
    }

    void deleteOrphanEvents (Object entityId) {
        eventRepository.deleteMany (Filters.eq('entityId',entityId))
    }

    @Override
    void removeEvent(Object eventId) {
        eventRepository.deleteMany (Filters.eq('eventId', eventId))
    }
}
