// Generated/modified by AI Kilo Code 7.8.32, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.workflow

import com.gratex.bl.dsl.DslAction
import com.gratex.bl.dsl.DslModelItem
import com.gratex.bl.dsl.DslState
import com.gratex.bl.dsl.DslWorkflow
import com.gratex.bl.exception.FrameworkException
import com.gratex.bl.exception.code.WorkflowExceptions
import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.RuleContext
import com.gratex.bl.interfaces.notification.DocumentNotificationCollector
import com.gratex.bl.interfaces.security.PermissionService
import com.gratex.bl.interfaces.utils.LazyRef
import com.gratex.bl.interfaces.workflow.WorkflowComponent
import com.gratex.bl.interfaces.workflow.WorkflowEngine
import com.gratex.bl.interfaces.workflow.WorkflowInstance
import com.gratex.bl.model.WorkflowModel
import com.gratex.bl.object.MapExt
import com.gratex.bl.repository.type.LocalizedString
import groovy.transform.CompileStatic
import org.springframework.beans.factory.InitializingBean

//import io.opentracing.Tracer

import org.springframework.context.ApplicationContext
import org.springframework.context.ApplicationContextAware
import org.springframework.stereotype.Component
import org.springframework.util.Assert

@CompileStatic
@Component
class CoreWorkflowEngine implements WorkflowEngine, InitializingBean, ApplicationContextAware {

    ApplicationContext applicationContext

    void setApplicationContext(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext
        permissionServ = new LazyRef<>(PermissionService, applicationContext, true, 'permissionService')
    }

    //@Lazy
    //@Autowired
    LazyRef<PermissionService> permissionServ

    PermissionService permissionService(){
        permissionServ.get()
    }

    Map <String, WorkflowComponent > components

    @org.springframework.beans.factory.annotation.Autowired(required = false)
    DocumentNotificationCollector documentNotificationCollector

    @Override
    WorkflowModel model(String workflowId) {
        applicationContext.getBean(workflowId, WorkflowModel.class)
    }

    @Override
    Map<String, Map> collectStates (List<String> workflowIds ) {
        Map<String,Map> result = [:]
        for ( workflowId in workflowIds) {
            WorkflowModel model = model(workflowId)
            DslWorkflow map = model.dslWorkflow
            Map<String, DslState> states = map.states
            if ( states != null )
                for ( entry in states)
                    result.put(entry.key, [
                            name : entry.value.name?:new LocalizedString(entry.key),
                            colorPalette : entry.value.colorPalette,
                            colorId : entry.value.colorId
                    ])
        }
        return result
    }


    @Override
    Map<String,Map> collectActions ( List<String> workflowIds ){
        Map<String,Map> result = [:]
        for ( workflowId in workflowIds) {
            WorkflowModel model = model(workflowId)
            DslWorkflow map = model.dslWorkflow
            Map<String, DslState> states = map.states
            if ( states != null )
                for ( entry in states) {
                    DslState stateVal = entry.value
                    Map<String, DslAction> actions = stateVal.actions
                    if ( actions != null)
                        for (action in actions)
                            result.put( action.key, [ name : action.value.name?:new LocalizedString(action.key)])
                }
        }
        return result
    }

    @Override
    CoreWorkflowInstance init(List<String> workflowIds, EntityContext ctx){

        CoreWorkflowInstance result = null
        try {
            result = workflowIds.findResult (workflowId -> {
                CoreWorkflowInstance wf = createInstance(workflowId, ctx)

                if (!wf.start())
                    return null

                return wf
            })
        } catch (Throwable error) {
            notifyRejected(ctx, workflowIds, 'start', error)
            throw error
        }

        if ( result == null) {
            Map hints = [
                    workflowIds: workflowIds
            ]
            FrameworkException error = new FrameworkException(WorkflowExceptions.WF_START_UNAVAILABLE, hints , null )
            notifyRejected(ctx, workflowIds, 'start', error)
            throw error
        }
        return result
    }

    protected void notifyRejected(EntityContext ctx, List<String> workflowIds, String action, Throwable error) {
        DocumentNotificationCollector collector = this.documentNotificationCollector
        if (collector == null)
            return
        try {
            if (collector.isActive())
                collector.onTransitionRejected(ctx, workflowIds?.join(','), action, error)
        } catch (Throwable collectorError) {
            // notification collection must never change workflow semantics
        }
    }

    @Override
    CoreWorkflowInstance start(List<String> workflowIds, EntityContext ctx, MapExt value) {
            //make context clone for internal entity
        ctx = new CoreWorkflowContext (ctx , value )
        CoreWorkflowInstance wf = init ( workflowIds, ctx)
        wf.apply()
        return wf
    }

    @Override
    CoreWorkflowInstance start(List<String> workflowIds, EntityContext ctx) {
        if ( ctx instanceof RuleContext ) {
            //make context clone for internal entity
            ctx = new CoreWorkflowContext (ctx , null )
        }
        CoreWorkflowInstance wf = init ( workflowIds, ctx)
        wf.apply()
        return wf
    }

    @Override
    WorkflowInstance load( EntityContext ctx, MapExt value) {
        ctx = new CoreWorkflowContext (ctx , value)
        return createInstance(null,ctx)
    }

    @Override
    CoreWorkflowInstance load( EntityContext ctx) {

        if ( ctx instanceof RuleContext ) {
            //make context clone for internal entity
            ctx = new CoreWorkflowContext (ctx , null)
        }

        return createInstance(null,ctx)
    }


    CoreWorkflowInstance createInstance(String workflowId, EntityContext ctx) {
        final CoreWorkflowInstance wf = new CoreWorkflowInstance(
                applicationContext,
                permissionService(),
                workflowId,
                ctx,
                components
        )
        wf.notificationCollector = this.documentNotificationCollector
        return wf
    }

    @Override
    void afterPropertiesSet() throws Exception {
        components = applicationContext.getBeansOfType(WorkflowComponent.class)
    }

    @Override
    WorkflowInstance addMeta(EntityContext ctx) {
        MapExt entity = ctx.valueMap
        MapExt meta = entity.makeMap('_meta')

        WorkflowInstance wf = load(ctx)
        if (wf == null)
            return wf

        Set<String> required = ctx.service.modelUpdate.getEditableProperties()
        required.removeAll(item -> {
            DslModelItem prop = ctx.service.modelUpdate.path(item)
            return !prop.isRequired()
        })

        Map actions = wf.availableActions(required)
        if ( actions != null)
            meta.actions = actions

        Map updateInfo = wf.updateInfo(required)
        if ( updateInfo != null )
            meta.updateInfo = updateInfo

        Map wfMeta = wf.meta()
        if ( wfMeta != null )
            meta.putAll(wfMeta)

        return wf
    }
}
