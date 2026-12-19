package com.gratex.bl.events

import com.gratex.bl.interfaces.events.BackgroundProcessing
import com.gratex.bl.interfaces.events.EventRef
import com.gratex.bl.interfaces.persistence.EntityFinder
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.service.EntityService
import com.gratex.bl.util.HostInfoProvider
import com.gratex.bl.util.LogUtils
import groovy.transform.CompileStatic
import org.bson.Document
import org.bson.conversions.Bson
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Component

import java.time.LocalDateTime

import static com.mongodb.client.model.Filters.*
import static com.mongodb.client.model.Projections.fields
import static com.mongodb.client.model.Projections.include

/**
 * This bean provides feature for simple persistent registers (key/value pairs)
 * implemented in most effective way (direct use of mongo/jongo driver). The
 * registers can be used to store state of whole application, e.g. amount of
 * work or time period processed in some batch processes. Example can be CDC,
 * change data capture scenario where application copies/transforms data to some
 * other collections for reporting or data synchronization
 *
 */
@Component
@CompileStatic
class SqlRepositoryEventService extends CoreRepositoryEventService {

    @Autowired
    @Lazy
    EntityService sqlEventService

    @Value('${application.debug.events.local:false}')
    boolean localServerEvents

    @Autowired
    HostInfoProvider hostInfoProvider

    @Autowired
    BackgroundProcessing backgroundProcessing

    @Override
    List<EventRef> pull(LocalDateTime threshold, int n, List<EventRef> running) {
        if (backgroundProcessing.disabled()) {
            return null
        }

        try {

            List<EventRef> result = []
            if (eventRepositories == null)
                return result

            EntityRepository repo = sqlEventService.repository
            List<Object> runningIds = []
            for ( eventRef in running ) if(eventRef.entityIds) {
                runningIds.addAll(eventRef.entityIds)
            }

            int eventPageSize = eventPageSize(repo)
            List<Bson> andFilter = [
                    lte('nextRetryTime', threshold),
                    eq('disabled', false),
                    eq('blocked', false),
                    localServerEvents ? eq('server', hostInfoProvider.hostname) :
                            exists('server', false)
            ] as List<Bson>
            if (!runningIds.isEmpty())
                andFilter.add(nin( 'entityId', runningIds))
            EntityFinder finder =
                    repo.find(and(andFilter)).validityFilter(false).securityFilter(false)
                            .projection(fields(include('repository', 'entityId')))
                            .cacheAdd(false).limit(eventPageSize * n)
                            .sort(new Document(['repository': (Object) 1, entityId: 1]))
            //                           .sort(orderBy(ascending ('_events.executionTime')))

            Set<Object> entityIds = []
            String lastRepo = null
            int eventCount = 0
            finder.forEach(rec -> {
                Map map = (Map) rec
                String entityId = map.entityId
                String repository = map.repository
                if (lastRepo == null)
                    lastRepo = repository

                if (lastRepo != repository || entityIds.size() >= eventPageSize) {
                    result.add(new EventRef(false, lastRepo, entityIds))
                    eventCount += entityIds.size()
                    entityIds = []
                    lastRepo = repository
                }
                entityIds.add(entityId)
            })
            if (!entityIds.isEmpty()) {
                result.add(new EventRef(false, lastRepo, entityIds))
                eventCount += entityIds.size()
            }
            //  span.setAttribute("event.count", ''+eventCount)
            if (beatService != null) {
                beatService.beat("event-pull-" + repo.beanName, "gdf3-akka-system", 70, 'high')
            }

            return result.isEmpty() ? null : result
        } catch (Throwable exc) {
            LogUtils.error(logger, exc)
            throw exc
        } finally {
            //ExecutionScopeContextHolder.destroy()
        }

    }

    @Override
    EntityRepository getEventRepository() {
        return sqlEventService.repository
    }

}
