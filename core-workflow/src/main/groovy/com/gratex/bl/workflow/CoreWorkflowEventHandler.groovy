package com.gratex.bl.workflow


import com.gratex.bl.context.CoreEventContext
import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.events.RepositoryEventHandler
import com.gratex.bl.interfaces.workflow.WorkflowEngine
import com.gratex.bl.interfaces.workflow.WorkflowInstance
import com.gratex.bl.object.MapExt
import com.gratex.bl.util.MapUtils
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

/**
 *
 */
@Component
@CompileStatic
class CoreWorkflowEventHandler implements RepositoryEventHandler {

    @Autowired
    WorkflowEngine workflowEngine

    protected WorkflowInstance loadWorkflow(EntityContext ctx) {
        WorkflowInstance wf = workflowEngine.load(ctx)

        if (!wf)
            return null

        return wf
    }

    @Override
    void eval(MapExt event, EntityContext ctx) {

        //backup for multiple event evaluation where some events may be executed on sub entity
        MapExt entity = ctx.entity
        MapExt original = ctx.original
        String entityId = ctx.entityId
        CoreEventContext eventCtx = ((CoreEventContext) ctx)

        try {
            applyRunAsUser(event, ctx.transactionContext)

            Map params = (Map) event.parameters
            String subEntityProperty = params.subEntityProperty

            if (subEntityProperty) {
                eventCtx.rootEntity = (MapExt) ctx.entity

                eventCtx.subEntityProperty = subEntityProperty
                eventCtx.entityId = params.entityId
                eventCtx.entity = MapUtils.getId(eventCtx.rootEntity, subEntityProperty,
                        eventCtx.entityId)
                eventCtx.original = MapUtils.getId(eventCtx.original, subEntityProperty,
                        eventCtx.entityId)
            }

            WorkflowInstance wf = loadWorkflow(ctx)
            eventCtx.event = event

            wf.applyEvent((String) params.eventId)
        } finally {
            eventCtx.rootEntity = null
            eventCtx.subEntityProperty = null
            eventCtx.entity = entity
            eventCtx.original = original
            eventCtx.entityId = entityId
        }

    }

}
