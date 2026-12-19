// Generated/modified by AI Kilo Code 7.8.32, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.service

import com.fasterxml.jackson.databind.JsonNode
import com.gratex.bl.application.ApplicationEnvironment
import com.gratex.bl.context.ReadContext
import com.gratex.bl.dsl.*
import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.notification.DocumentNotificationCollector
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.service.CreateOptions
import com.gratex.bl.interfaces.service.FindOptions
import com.gratex.bl.interfaces.service.GetOptions
import com.gratex.bl.interfaces.service.UpdateOptions
import com.gratex.bl.interfaces.workflow.WorkflowEngine
import com.gratex.bl.interfaces.workflow.WorkflowInstance
import com.gratex.bl.model.ColorEnumEntity
import com.gratex.bl.model.WorkflowModel
import com.gratex.bl.object.MapExt
import com.gratex.bl.util.LocalizationUtils
import com.gratex.bl.util.ModelUtils
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy

import java.util.function.Consumer

import static com.gratex.bl.dsl.DslFactory.reference

/**
 * Base entity service working with json input that implements json schema lazy generation and validation
 * and works with workflow engine
 * This service class should be used with standard json controllers implemented in this module
 */
@CompileStatic
class JsonSchemaWorkflowService extends JsonSchemaEntityService {

    List<String> workflowModelBeans

    Map<String, List<String>> subWorkflowModelBeans

    @Autowired @Lazy
    ColorEnumEntity colorEnumEntity

    @Autowired(required = false)
    DocumentNotificationCollector documentNotificationCollector

    JsonSchemaWorkflowService(EntityRepository repository) {
        super(repository)
    }

 /*   @Override
    boolean validateModelPropertiesOnInit() {
        return false
    }
*/
    void initWfReferences(String path, List<String> workflowModelBeans) {
        DslObject meta = path == null ? this.repository.modelBean.model : repository.modelBean.model.pathItems(path).asObject()
        DslObject metaGet = path == null ? this.modelGet :  this.modelGet.pathItems(path).asObject()
        DslObject metaUpdate = path == null ? this.modelUpdate :  this.modelUpdate.pathItems(path).asObject()
        DslObject metaCreate = path == null ? this.modelCreate :  this.modelCreate.pathItems(path).asObject()

        DslModelItem stateProperty = meta.path('workflow.state')
        if (stateProperty instanceof DslProperty && stateProperty.ref == null) {
            DslObject wfModel = meta.path( 'workflow').asObject()

            // if ref repository not defined on state then create collect states + translations into data
            // model cannot be reused here for multiple workflows

            meta.objectProperties.workflow = wfModel.override('state', (DslModelItem i)->{
                DslProperty state = (DslProperty)i
                Map<String,Map> states = workflowEngine.collectStates(workflowModelBeans)
                if (repository.resourceBundles != null) {
                    LocalizationUtils.translateAll(
                            repository.resourceBundles,
                            states,
                            ApplicationEnvironment.allowedLanguageIds
                    )
                }

                List<Map> values = states.collect ( entry ->
                                [ code : entry.key, name : entry.value.name, colorPalette: entry.value.colorPalette , colorId: entry.value.colorId ]
                        ) as List<Map>
                state.ref(reference().data(values , true, colorEnumEntity.model ))

            })

            if ( !metaGet.is( meta )) {
                DslModelItem statePropertyGet = metaGet.path('workflow.state')
                if ( statePropertyGet != null ) {
                    metaGet.objectProperties.workflow = meta.objectProperties.workflow
                }
            }
        }

        DslModelItem actionProperty = meta.path('workflow.action')
        if (actionProperty instanceof DslProperty && actionProperty.ref == null) {
            DslObject wfModel = meta.path( 'workflow').asObject()

            // if ref repository not defined on state then create collect states + translations into data
            // model cannot be reused here for multiple workflows

            meta.objectProperties.workflow = wfModel.override('action', (DslModelItem i)->{
                DslProperty action = (DslProperty)i
                Map<String,Map> actions = workflowEngine.collectActions(workflowModelBeans)

                if (repository.resourceBundles != null) {
                    LocalizationUtils.translateAll(
                            repository.resourceBundles,
                            actions,
                            ApplicationEnvironment.allowedLanguageIds
                    )
                }

                List<Map> values = actions.collect ( entry ->
                                [ code : entry.key, name : entry.value ]
                        ) as List<Map>

                action.ref(values)

            })

            if ( !metaGet.is( meta )) {
                DslModelItem actionPropertyGet = metaGet.path('workflow.action')
                if ( actionPropertyGet != null ) {
                    metaGet.objectProperties.workflow = meta.objectProperties.workflow
                }
            }
        }

        //limit write permission properties to context models.
        for ( workflowId in workflowModelBeans) {

            //merge token predicates from repo model to workflow model
            WorkflowModel model = workflowEngine.model(workflowId)
            DslWorkflow wf = model.dslWorkflow

            copyPredicates( wf, metaCreate)
            copyPredicates( wf, metaUpdate)

            combinePermissions( metaCreate , wf.start )
            Map<String, DslState> states = wf.states
            if ( states != null )
                for ( entry in states) {
                    DslState stateVal = entry.value
                    Map<String, DslAction> actions = stateVal.actions
                    if ( actions != null)
                        for (action in actions)
                            combinePermissions( metaUpdate, action.value)
                }
        }
    }

    void copyPredicates (DslWorkflow wf, DslObject meta) {
        if ( meta.predicates != null) {
            if (wf.predicates == null)
                wf.predicates = [:]
            for (entry in meta.predicates) {
                if ( !wf.predicates.containsKey(entry.key))
                    wf.predicates.put(entry.key,entry.value)
            }
        }

    }

    void combinePermissions ( DslObject metaUpdate, DslAction action) {
        if ( action.model != null && metaUpdate.writePermissions != null ) {
            List<DslPermission> permissions = metaUpdate.writePermissions.collect(item -> item.copyTo())
            permissions.removeAll( permission -> {
                ModelUtils.removeByModel (metaUpdate, permission.objectProperties )
                return !permission.objectProperties
            })
            if ( permissions ) {
                DslObject result = action.model
                result.writePermissions = result.writePermissions == null ? permissions : permissions + result.writePermissions
            }
        }

        if ( action.actions != null )
            for ( entry in action.actions )
                combinePermissions( metaUpdate, entry.value )
    }

    @Override
    void afterPropertiesSet() throws Exception {
        super.afterPropertiesSet()

        if ( modules != null )
            for ( workflowId in workflowModelBeans ) {
                WorkflowModel workflowModel = applicationContext.getBean(workflowId, WorkflowModel.class)
                if ( workflowModel.modules == null )
                    workflowModel.modules = new HashSet<>()

                workflowModel.modules.addAll(modules)
            }

        if ( repository.modelBean == null )
            return

        initWfReferences(null, workflowModelBeans)
            //dirty trick to override workflow but not base model

        if ( subWorkflowModelBeans != null )
            for ( entry in subWorkflowModelBeans)
                initWfReferences(entry.key, entry.value)

    }

    WorkflowInstance loadWorkflow(EntityContext ctx) {
        WorkflowInstance wf = workflowEngine.load(ctx)

        if (wf==null)
            return null

        return wf
    }


    /**
     *
     * @param ctx
     * @return first workflow bean instance that was able to start, it means start.predicates returned true in given context
     */
    WorkflowInstance startWorkflow(EntityContext ctx) {
        return workflowEngine.init(workflowModelBeans, ctx)
    }

    @Override
    void beforeCreateInternal(CreateContext ctx) {
        WorkflowInstance wf = startWorkflow(ctx)
        DslObject meta = wf.contextModel

        //create implementation does not validate the global workflow model in  wf.contextModel.
        if ( meta != null && !meta.is(ctx.model )) {
            ctx.model = meta
            validateByModel(ctx)
        }

        List<DslPermission> permissionsCreate = []
        if (ctx.model?.writePermissions != null)
            permissionsCreate.addAll(ctx.model.writePermissions)
        if (wf?.transitionDef?.writePermissions != null)
            permissionsCreate.addAll(wf.transitionDef.writePermissions)

        if (!(permissionsCreate == null || permissionsCreate.isEmpty()))
            new com.gratex.bl.util.PermissionEvaluator(permissionService, ctx, permissionsCreate, wf.workflow).evalWrite()
        else
            checkPermissionWrite(ctx, wf.workflow)
    }

    void afterWorkflowDelete ( DeleteContext ctx) {

    }

    void afterWorkflowUpdate ( UpdateContext ctx) {

    }

    void afterWorkflowCreate ( CreateContext ctx) {

    }

    @Override
    MapExt createJson(com.fasterxml.jackson.databind.JsonNode json, CreateOptions options, Consumer<EntityContext> closure = null) {
        try {
            return super.createJson(json, options, closure)
        } catch (Throwable error) {
            notifyRejected((String) (options?.get('applyAction') ?: 'create'), error)
            throw error
        }
    }

    protected void notifyRejected(String action, Throwable error) {
        DocumentNotificationCollector collector = documentNotificationCollector
        if (collector == null)
            return
        try {
            if (collector.isActive())
                collector.onTransitionRejected(null, workflowModelBeans ? workflowModelBeans.join(',') : null, action, error)
        } catch (Throwable collectorError) {
            // notification collection must never change service semantics
        }
    }

    @Override
    MapExt createInternal(CreateContext ctx, final Consumer<EntityContext> closure) {
        return super.createInternal(ctx, ec-> {

            ec.transactionContext.withBusinessContext([
                    "workflow"     : ec.workflow.workflowId,
                    "action"       : ec.workflow.action,
                    "targetState"  : 'N/A'

            ] as Map<String, Object>, () -> {

                WorkflowInstance wf = ec.workflow
                wf.apply()
                ec.transactionContext.updateBusinessContext([ 'targetState' : (Object)wf.state])
                afterWorkflowCreate(ctx)
                if (closure != null)
                    closure.accept(ec)
            })
        })
    }

    WorkflowInstance getTransition(UpdateContext ctx) {
        WorkflowInstance wf = this.loadWorkflow(ctx)
        UpdateOptions options =(UpdateOptions) ctx.options
        String action = options?.get('applyAction')

        if (action != null) {
            wf.action( action)
        } else {
            String state = options?.get('moveToState')
            if ( state != null )
                wf.state( state)
            else {
                String defaultAction = wf.workflow.defaultAction
                if ( defaultAction != null )
                    wf.action(defaultAction)
                else
                    return null
            }
        }

        return wf
    }

    @Override
    void beforeUpdateInternal(UpdateContext ctx) {
        setOriginalEntity(ctx)
        //Hard coded internal update without workflow
        String applyAction = ctx.options?.get('applyAction')
        if ( applyAction == 'internal') // internal is a special action that overrides default action
            return

        WorkflowInstance wf = getTransition(ctx)
        if ( wf == null) //TODO: add  || applyAction == null
            return

        wf.checkRequired ( ctx, wf.transitionDef )

        DslObject meta =  ( wf.contextModel ?: wf.stateDef.model ) ?: wf.workflow.model
        if ( meta != null && !meta.is(ctx.meta )) {
            ctx.model = meta
            validateByModel(ctx)
        }

        List<DslPermission> permissionsUpdate = []

        if (ctx.model?.writePermissions != null)
            permissionsUpdate.addAll(ctx.model.writePermissions)

        if (wf?.transitionDef?.writePermissions != null)
            permissionsUpdate.addAll(wf.transitionDef.writePermissions)

        if (!(permissionsUpdate == null || permissionsUpdate.isEmpty()))
            new com.gratex.bl.util.PermissionEvaluator(permissionService, ctx, permissionsUpdate, wf.workflow).evalWrite()
        else
            checkPermissionWrite(ctx, wf.workflow)
    }

    @Override
    MapExt updateInternal(UpdateContext ctx, Consumer<EntityContext>  closure) {
        return super.updateInternal(ctx, ectx -> {
            WorkflowInstance wf = ectx.workflow

            //handle case internal update without workflow
            if (wf != null) {
                ectx.transactionContext.withBusinessContext([
                        "workflow"   : wf.workflowId,
                        "action"     : wf.action,
                        'sourceState': wf.state,
                        "targetState": 'N/A'

                ] as Map<String, Object>, () -> {

                    wf.apply()
                    ectx.transactionContext.updateBusinessContext(['targetState': (Object) wf.state])
                    afterWorkflowUpdate(ctx)

                })
            }

            if (closure != null)
                closure.accept(ctx)
        })
    }

    @Override
    MapExt deleteInternal(DeleteContext ctx, Consumer<EntityContext>  closure) {
        WorkflowInstance wf = this.loadWorkflow(ctx)

        wf.action( 'delete')

        return super.deleteInternal(ctx, context-> {
            wf.apply()
            afterWorkflowDelete(ctx)
            if ( closure != null )
                closure.accept(ctx)
        })
    }


    @Override
    Object applyFind(Object result, long count, FindOptions options, TransactionContext ctx, Consumer<EntityContext> transform) {
        return super.applyFind( result, count, options, ctx , tx -> {
                ReadContext rctx = (ReadContext)tx
                addMeta(rctx)
                if ( transform != null )
                    transform.accept(rctx)
        })

    }

    @Override
    void addMeta(ReadContext ctx) {
        if ( ctx.options.meta)
            workflowEngine.addMeta(ctx)
    }

    Map createEditableProperties(ReadContext ctx) {
        startWorkflow(ctx)
        addMeta(ctx)
        return ctx.entity
    }

    @Override
    MapExt updateJson(Object entityId, JsonNode json, UpdateOptions options, Consumer<EntityContext> closure = null) {

        if ( options == null) {
            options = new UpdateOptions()
        }

        //set default action updateJson in current state
        if ( !options.get('applyAction'))
            options.set('applyAction', 'update')

        try {
            return super.updateJson(entityId, json, options, closure)
        } catch (Throwable error) {
            notifyRejected((String) options.get('applyAction'), error)
            throw error
        }
    }
}