package com.gratex.bl.batch


import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.cron.ExecuteAsyncService
import com.gratex.bl.interfaces.events.RepositoryEventHandler
import com.gratex.bl.interfaces.events.RepositoryEventService
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

@Component
@CompileStatic
class EntityExecuteAsyncEventHandler implements RepositoryEventHandler {

    @Autowired
    ExecuteAsyncService executeAsyncService

    @Autowired
    RepositoryEventService repositoryEventService

    @Override
    void eval(MapExt event, EntityContext ctx) {
        Map params = (Map) event.parameters
        Map context = new HashMap(params)
        String batchId = params.batchId
        context.eventId = event.eventId

        ctx.transactionContext.putCloseable ( 'executeAsyncBatch-' + event.eventId , () -> {
            executeAsyncService.run(batchId, (Serializable) context)
            repositoryEventService.removeEvent(event.eventId)
        })
    }

    @Override
    boolean isRemoveByHandler() {
        return true
    }
}
