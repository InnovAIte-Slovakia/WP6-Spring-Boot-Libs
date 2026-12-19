package com.gratex.bl.batch


import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.cron.ExecuteAsyncService
import com.gratex.bl.interfaces.events.RepositoryEventHandler
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

@Component
@CompileStatic
class ExecuteAsyncEventHandler implements RepositoryEventHandler {

    @Autowired
    ExecuteAsyncService executeAsyncService

    @Override
    void eval(MapExt event, EntityContext ctx) {
        Map params = (Map) event.parameters
        Map context = new HashMap(params)
        String batchId = params.batchId
        context.batchInstanceId = ctx.entityId
        context.eventId = event.eventId

        executeAsyncService.run( batchId , (Serializable)context )
    }

    @Override
    boolean isAsync() {
        return true
    }

    @Override
    boolean isRemoveByHandler() {
        return true
    }


    @Override
    boolean isEager() { return true }

}
