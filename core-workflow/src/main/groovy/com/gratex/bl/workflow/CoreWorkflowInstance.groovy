// Generated/modified by AI Kilo Code 7.8.32, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.workflow

import com.gratex.bl.context.CoreEntityContext
import com.gratex.bl.dsl.*
import com.gratex.bl.exception.FrameworkException
import com.gratex.bl.exception.code.InfrastructureExceptions
import com.gratex.bl.exception.code.WorkflowExceptions
import com.gratex.bl.google.ContextGoogleCalendar
import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.events.Event
import com.gratex.bl.interfaces.notification.DocumentNotificationCollector
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.security.PermissionService
import com.gratex.bl.interfaces.service.CoreDynamicContext
import com.gratex.bl.interfaces.service.CreateOptions
import com.gratex.bl.interfaces.service.EntityService
import com.gratex.bl.interfaces.workflow.WorkflowComponent
import com.gratex.bl.interfaces.workflow.WorkflowGatewayComponent
import com.gratex.bl.interfaces.workflow.WorkflowInstance
import com.gratex.bl.model.WorkflowModel
import com.gratex.bl.object.ListExt
import com.gratex.bl.object.MapExt
import com.gratex.bl.repository.type.LocalizedString
import com.gratex.bl.util.Assert
import com.gratex.bl.util.ModelUtils
import com.gratex.bl.util.PermissionEvaluator
import com.gratex.bl.utils.Pair
import com.mongodb.client.model.Filters
import groovy.transform.CompileStatic

//import com.gratex.opentracing.TracerX

import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.context.ApplicationContext

import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.function.Consumer
import java.util.function.Function
import java.util.function.Predicate

import static com.gratex.bl.util.FastUtils.equal

@CompileStatic
class CoreWorkflowInstance extends CoreDynamicContext implements WorkflowInstance {
    static final Logger logger = LoggerFactory.getLogger(WorkflowInstance.class)

    String source

    String action

    String state

    String originalState

    MapExt entity

    EntityContext context

    String targetState

 //   boolean mergeRequest

    DslState stateDef

    DslWorkflow workflow

    DslObject contextModel

    String workflowId

    List stack

    DslAction transitionDef

    Map history

    ApplicationContext applicationContext

    PermissionService permissionService

    EntityRepository actionRepository

    WorkflowModel workflowModel

    Map <String, WorkflowComponent > components

    Map<String,DslAction> transitionPath

    String nextAction

    DocumentNotificationCollector notificationCollector

    CoreWorkflowInstance(ApplicationContext applicationContext,
                         PermissionService permissionService,
                         String workflowModelBean,
                         EntityContext context,
                         Map <String, WorkflowComponent > components ) {


        this.context = context
        ((CoreEntityContext)context).workflow = this
        this.workflowId = workflowModelBean
        this.applicationContext = applicationContext
        this.permissionService = permissionService

        this.components = components
        this.entity = context.getValueMap()
  //      this.mergeRequest = true
        this.history = [:]
        this.transitionPath = [:]

        MapExt workflow = entity.map('workflow')
        if ( workflow != null ) {

            loadWorkflow(workflow)
        } else {
            entity.makeMap('workflow',[
                workflowId : this.workflowId
            ])
        }

        if(this.workflowId) {
            this.workflowModel = applicationContext.getBean(this.workflowId, WorkflowModel.class)
            this.workflow =  workflowModel.dslWorkflow
            Assert.notNull( this.workflow)?.message("Workflow ${this.workflowId} not found")
            this.stateDef = state ? getStateDef(state) : null
        }

        DslProperty actionProp = context.model.pathProperty('workflow.action')
        if ( actionProp != null )
            actionRepository = actionProp.ref?.repository

    }

    protected loadWorkflow( Map workflow) {

        if ( workflow.subWorkflowId ) {
            this.workflowId =  (String)workflow.subWorkflowId
            this.state = (String)workflow.subState
            this.stack =[
                    [ workflowId :  workflow.workflowId ,
                       state : workflow.state ]]
        } else {
            this.workflowId =  (String)workflow.workflowId
            this.state = (String)workflow.state
        }

    }

    @Override
    WorkflowInstance start() {
        DslAction start = this.workflow.start
        Assert.notNull (start)?.message( 'Workflow must contain start transition')

        action = 'start'
        transitionPath.put(action, start)
        if ( !applyActionPredicates(context, start)) {
            // workflow start was not successful, remove temporal thrash in workflow
            entity.workflow = null
            return null
        }
        this.transitionDef = applyTransition ( start, true )

        return this.transitionDef?this:null

    }

    @Override
    DslState applyEvent( String eventId) {
        DslAction eventDef = this.workflow?.events?.get(eventId)
        Assert.notNull( eventDef)?.message( "Event id: ${eventId} does no exist in workflow ${this.workflowModel.class.name}" )

        source = state
        action = eventId
        transitionPath.put(eventId, eventDef)
        if ( !applyPredicates(context, eventDef.predicates))
            return null

        this.transitionDef = applyTransition ( eventDef, true )
        return apply()
    }


    @Override
    WorkflowInstance action( String action) {
        DslAction transition

        DslState stateDef =  this.workflow.states[this.state]
        Map<String, DslAction> actions = stateDef?.actions

        transition = actions ? findByAction(actions, action) : null
        if (transition == null ) {
            actions = workflow.actions
            transition = actions ? findByAction(actions, action) : null
        }
        if (transition == null ) {
            Map hints = [
                    action: action,
                    state: this.state,
                    workflow: this.workflowModel.class.name
            ]

            if ( context.errors )
                hints.reasons = context.errors

            // keep the requested action/source state visible to the notification collector
            this.source = this.state
            this.action = action

            FrameworkException error = new FrameworkException(WorkflowExceptions.WF_ACTION_UNAVAILABLE, hints, null, action, this.state, this.workflowModel.class.name)
            notifyRejected(error)
            throw error
        }

        return this
    }

    @Override
    WorkflowInstance state( String state) {
        String sourceState = this.state
        DslAction transition = findByState(  state)
        if ( transition == null) {
            this.state = sourceState
            Map hints = null
            if (context.errors)
                hints = [reasons: context.errors]
            this.source = this.state
            FrameworkException error = new FrameworkException(WorkflowExceptions.WF_STATE_UNAVAILABLE, hints, null, state, this.state, this.workflowModel.class.name)
            notifyRejected(error)
            throw error
        }
        return this
    }

    protected void notifyRejected(Throwable error) {
        DocumentNotificationCollector collector = this.notificationCollector
        if (collector == null)
            return
        try {
            if (collector.isActive())
                collector.onTransitionRejected(this, context, error)
        } catch (Throwable collectorError) {
            logger.warn('Unable to record rejected workflow transition', collectorError)
        }
    }

    String spanName(Object name){"$workflowId-$state-$action-$name"}

/*
    protected boolean applyPermission (EntityContext ctx, DslEntityPermission permission ) {
        List<String> tokens
        if ( permission.tokens != null )
            tokens = permission.tokens
        else if ( permission.predicate != null && permission.predicate.test(ctx)) {
            tokens = [SecurityModel.ALLOW_ALL]
        } else
            return false

        return permissionService.hasPrivilege( ctx, tokens )
    }
*/
    boolean evalTokens ( EntityContext context, List<String> tokens) {

        if ( context.transactionContext.currentUser == null)
            return true

        if ( workflow.predicates == null)
            return permissionService.hasPrivilege(tokens)

        List<String> staticTokens = []
        Set<String> predicateTokens = new HashSet<>()
        for ( token in tokens) {
            if ( workflow.predicates.containsKey(token))
                predicateTokens.add(token)
            else
                staticTokens.add(token)
        }
        if ( !staticTokens.isEmpty() && permissionService.hasPrivilege(staticTokens))
            return true

        for ( token in predicateTokens) {
            Boolean permissionResult = context.transactionContext.getPermissionResult(token)
            if ( permissionResult != null && permissionResult)
                return permissionResult
            Pair<DslFunction,Predicate<EntityContext>> pair = workflow.predicates.get(token)
            Assert.notNull(pair)?.message("Predicate $token not found")
            permissionResult = pair.right().test(context)
            context.transactionContext.putPermissionResult(token, permissionResult)
            if ( permissionResult)
                return true
        }
        return false
    }

    boolean applyActionPredicates (EntityContext context, DslAction action) {

        if ( action.denyTokens != null && evalTokens(context, action.denyTokens )){
            return false
        }

        if ( action.allowTokens != null && !evalTokens(context, action.allowTokens )){
            return false
        }

        return applyPredicates(context, action.predicates)
    }

    boolean applyPredicates (EntityContext context, Map<String, Pair<DslFunction, Predicate<EntityContext>>> predicates ) {

        //TracerX tracer = TracerX.get('workflow')


        if (predicates != null)
            for (entry in predicates) {
                String ruleName = entry.key
                try {
                    if (!entry.value.right().test(context))
                        return false
                } catch( e ) {
                    Map hints = [workflowId : workflowId ,
                                 transitionPath : this.transitionPath,
                                 predicate:  ruleName,
                                 repository: context.repository?.name,
                                 entityId  : context.entityId
                    ]
                    throw new FrameworkException(InfrastructureExceptions.RULE_EXECUTION_ERROR, hints, e)
                }
            }

        return true
    }

    void applyRules (EntityContext context, Map<String, Pair<DslFunction,Consumer<EntityContext>>> rulesMap ) {
        if ( rulesMap == null )
            return
        //TracerX tracer = TracerX.get('workflow')
        for( entry in rulesMap) {
            Consumer<EntityContext> rule = entry.value.right()
            rule.accept(context)

        }

        context.throwIfErrors ()
    }

    Map applyResponseFunction (EntityContext context,Function<EntityContext,Map>function ) {
        if ( function == null )
            return

        //TracerX tracer = TracerX.get('workflow')
        Map ret = function.apply(context)

        context.throwIfErrors ()
        return ret
    }

    Map applyFunctions (EntityContext context, Map<String, Function<EntityContext,Map>> functionsMap ) {
        if ( functionsMap == null )
            return
        Map result = [:]
        //TracerX tracer = TracerX.get('workflow')
        for( entry in functionsMap) {
            String functionName = entry.key
            Function<EntityContext,Map> function =  entry.value
            Map ret = function.apply(context)
            result.put(functionName,ret)
        }

        context.throwIfErrors ()

        return result

    }

    /**
     *
     * @param state
     * @return
     */
    @Override
    DslState getStateDef(String state) {
        workflow?.states?.get(state)
    }

    void nextAction(String applyAction) {
        this.nextAction = applyAction
    }

    void targetState(String state) {
        this.targetState = state
    }


    LocalDate nextWorkingDays(Integer numberOfDays) {
        if (numberOfDays == null )
            return
        applicationContext.getBean(ContextGoogleCalendar).get().nextWorkingDays( numberOfDays)
    }

    DslState applyOneAction() {
        if ( !transitionDef )
            return null

        checkRequired(context, transitionDef)

        this.transitionDef = applyTransition ( this.transitionDef, false )

        if ( !transitionDef )
            return null

        createTasks()
        checkRequired(context, stateDef)

        return this.stateDef

    }

    @Override
    List<String> findRequired(DslWorkflowItem wfItem) {
        List<String> result = []
        if ( wfItem.requiredProperties != null ) {
            result.addAll( wfItem.requiredProperties )
        }
        if ( wfItem.requiredPropertiesFunction ) {
            List<String> dynamicRequired = wfItem.requiredPropertiesFunction.apply(this.context)
            if ( dynamicRequired != null ) {
                result.addAll( dynamicRequired )
            }
        }
        return result
    }

    @Override
    void checkRequired(EntityContext ctx, DslWorkflowItem wfItem) {
        List<String> required = findRequired(wfItem)
        if ( required ) {
            ctx.assertRequired(required)
        }
    }

    void createTasks() {

        EntityService defaultTaskService = this.workflow.defaultTaskService

        Object entityId = this.context.repository.entityId(this.context.entityMap)
        Object itemId = entity.getItemId()
        Collection<DslAction> values = transitionPath.values()
        for ( int i = values.size(); i-- > 0; )
            applyRules(context,values[i].rules)


        String oldState = this.state

        if ( defaultTaskService != null && oldState != null && !equal( targetState, oldState) && itemId != null) {
            // deactivate tasks if state has changed
            defaultTaskService.repository.find ( Filters.and(
                    Filters.eq('entityId', entityId.toString()),
                    Filters.eq('itemId', itemId.toString()),
                    Filters.eq ( 'active', true )
            )).forEach ( task-> defaultTaskService.update(task.string('code'), (Map)null, ctx-> {
                ctx.entity.active = false
            }))
        }

        this.originalState = this.state
        String newState = this.targetState != null ? this.targetState : entity.string('workflow.state')
        this.state = newState

        this.targetState = null
        this.stateDef = getStateDef(this.state)
        Assert.notNull(stateDef)?.message('Target state is invalid: ' + this.state)

        List<DslTask> tasks
        for (int i = values.size(); i-- > 0;) {
            DslAction dslAction = values[i]
            //apply tasks
            if ( !equal( newState, oldState)) {
                if (dslAction.tasks != null) {
                    if (tasks == null)
                        tasks = []

                    tasks.addAll(dslAction.tasks)
                }
            }

            //if action is named delete then delete entity from DB
            if (dslAction.delete)
                context.repository.delete(context)
        }

        if ( !equal( newState, oldState)) {
            //if tasks on actions are empty then try destination state tasks
            if (tasks == null)
                tasks = this.stateDef.tasks

            if (tasks != null) {

                for (task in tasks) {
                    EntityService service = task.taskService ?: defaultTaskService
                    Assert.notNull(service)?.message('Task service not defined for workflow: ' + this.workflowId)
                    if (itemId == null) {
                        context.repository.generatePropertyId(entity, context)
                        if (context.parent instanceof ListExt)
                            ((ListExt) context.parent).addLookupId(entity)
                        itemId = entity.getItemId()
                    }
                    service.create([:], new CreateOptions(rootEntity: this.entity), ctx -> {
                        if (task.assignToCurrentUser)
                            ctx.entity.assignedTo = ctx.transactionContext.currentUser

                        ctx.entity.putAll([
                                entityId     : entityId.toString(),
                                itemId       : itemId.toString(),
                                entityService: context.service.beanName,
                                taskCategory : task.category,
                                description  : task.description ?: this.stateDef.description,
                                active       : true,
                                dueDate      : nextWorkingDays(task.dueDateDays)
                        ])

                        if (task.roles != null) {
                            ListExt<MapExt> roles = ctx.entity.makeList('roles')
                            for (role in roles) {
                                roles.addMap([role: role])
                            }
                        }

                        if (task.initRule != null)
                            task.initRule.accept(ctx) //add try catch if needed
                    })

                }
            }
        }

    }

    @Override
    DslState apply () {

        if ( applyOneAction() == null )
            return null

        while (this.nextAction != null) {
            this.action = null
            this.transitionDef = null
            this.transitionPath.clear()
            action(nextAction)
            this.nextAction = null
            applyOneAction()
        }

        persistWorkflow()

        DocumentNotificationCollector collector = this.notificationCollector
        if (collector != null) {
            try {
                if (collector.isActive())
                    collector.onTransitionApplied(this, context)
            } catch (Throwable collectorError) {
                logger.warn('Unable to record applied workflow transition', collectorError)
            }
        }

        return this.stateDef
    }

    protected DslAction findByAction( Map<String,DslAction> actions, final String transition) {

        DslAction actionDef = actions?.get(transition)
        if (actionDef==null)
            return null

        source = state
        action = transition
        transitionPath.put(transition, actionDef)
        if ( !applyActionPredicates(context, actionDef))
            return null

        this.transitionDef = applyTransition ( actionDef, true )
        return this.transitionDef
    }

    String getPathString() {
        String path = state?:'start'
        transitionPath.each (item -> path += '.' + item.key)
        return path
    }

    protected DslAction applyTransition ( DslAction actionDef, boolean onlyGateway ) {

        for(;;) {

            Map.Entry <String, WorkflowComponent> component = components.find (
                    entry -> actionDef.componentId == entry.key
                )

/*
            if ( actionDef.containsKey('mergeRequest') )
                mergeRequest = actionDef.mergeRequest
*/

            if ( onlyGateway )
                this.contextModel = actionDef.model?:this.contextModel
            else
                targetState = actionDef.state?:targetState

            if ( !component )
                break

            if (onlyGateway && !(component.value instanceof WorkflowGatewayComponent))
                break

            Map.Entry<String,DslAction> entry = component.value.apply( this, actionDef )
            if ( entry != null ) {
                transitionPath.put(entry.key,entry.value)
                actionDef = entry.value
            } else
                break

        }

        Assert.isTrue ( targetState != null || actionDef != null)?.message(
             "No component available on path: ${this.getPathString()} for workflow: ${workflowModel.class.name}")

        return actionDef

    }

    /**
     * Find transition by final state. Obviously can be used only for simple scenarios without workflow components
     * @param context
     * @param state
     * @return
     */
    protected DslAction findByState( final String state) {
        DslState stateDef = getStateDef(this.state)
        if (!stateDef)
            return null

        Map<String,DslAction> transitions = stateDef.actions
        Map.Entry<String,DslAction> entry
        for ( transition in transitions ){
                 if ( transition.value.state == state &&
                         applyActionPredicates(context, transition.value))
                     entry = transition
        }

        if ( !entry )
            return null

        source = state
        action = entry.key
        transitionPath.put(entry.key, entry.value)

        this.state = state
        this.stateDef = getStateDef(state)
        if (!stateDef)
            return null

        DslAction map = entry.value
        this.contextModel = map.model
        this.transitionDef = map
        return map

    }

    Map updateInfo(Set<String> required) {
        if ( this.workflow == null)
            return null

        if ( !this.workflow.updateInfo)
            return null

        DslState stateDef = getStateDef(this.state)
        DslAction updateAction = stateDef != null?
                stateDef.actions?.get('update'):
                this.workflow.start

        if (updateAction == null)
            return null

        if ( stateDef == null || applyActionPredicates(context, updateAction)) {

            PermissionEvaluator evaluator = new PermissionEvaluator(permissionService, context, updateAction.writePermissions, this.workflow).calculateAllow()
            Map result = evaluator.toMap()

            Set<String> combined = new HashSet<>(required)
            Collection<String> compared = ModelUtils.compareRequired(updateAction.model ?: workflow.model ?: context.model, context.service.modelUpdate )
            combined.addAll(compared)

            combined.addAll( findRequired(updateAction) )

            if ( !combined.isEmpty() )
                result.required = combined

            if ( !result.isEmpty() )
                return result

        }
        return null
    }

    Map evalActionAvailable( String t , DslAction a) {
        if ( !a.internal && applyActionPredicates(context, a)) {
            Map dto = [:]
            String localizedName
            if ( actionRepository != null )
                localizedName = LocalizedString.fromObject(actionRepository.getByEntityId(t)?.string('name'))?.toString()

            if ( localizedName == null)
                localizedName = LocalizedString.fromObject(a.name)?.toString()?:
                    this.context.repository.translate(t,context.transactionContext)
            dto.name = localizedName
            List<String> required = findRequired (a)
            if ( required ) {
                 dto.required = required
            }
            if ( a.transitionProperties )
                dto.transition = a.transitionProperties

            if ( a.optionalProperties )
                dto.optional = a.optionalProperties

            return dto
        }
        return null
    }

    Map<String,Map> availableActions(Set<String> required) {
        DslState stateDef = getStateDef(this.state)
        if (stateDef == null)
            return null

        Map<String,DslAction> transitions =  stateDef.actions


        Map<String,Map> response = [:]
        if ( transitions!=null)
            for ( e in transitions) {
                Map dto = evalActionAvailable(e.key, e.value)
                if (dto != null)
                    response[e.key] = dto
            }

        //eval global workflow actions
        transitions =  workflow.actions
        if ( transitions!=null)
            for ( e in transitions) {
                Map dto = evalActionAvailable(e.key, e.value)
                if (dto != null)
                    response[e.key] = dto
            }

        response
    }

    @Override
    Map meta() {
        if (workflow == null)
            return null
        return applyFunctions( context, workflow.meta)
    }

    @Override
    List<? extends MapExt> getPendingEvents (TransactionContext tctx) {
        context.repository.events(context.rootEntity?:entity,tctx)?.findAll( item-> {
            item.beanName == 'coreWorkflowEventHandler' &&
                    context.transactionContext.transactionTime >= (LocalDateTime) item.executionTime
        })
    }

    @Override
    List<? extends MapExt> getFailedEvents ( TransactionContext tctx) {
        context.repository.events(context.rootEntity?:entity,tctx)?.findAll ( item-> {
            item.beanName == 'coreWorkflowEventHandler' && (int)item.maxRetryCount <= (int)item.retryCount
        })
    }

    @Override
    WorkflowInstance addEvent (String eventId, boolean runAsCurrentUser = false, Map params = [:] ) {
        logger.info( "Event added: $eventId, params: $params")
        addEvent ( eventId, null, runAsCurrentUser, params)
    }

    @Override
    WorkflowInstance addEvent (String eventId, LocalDateTime time , boolean runAsCurrentUser = false, Map params = [:]){

        Assert.notNull( this.workflow?.events[eventId])?.message(
                "Event id: ${eventId} does no exist in workflow ${this.workflowModel.class.name}" )
        Map parameters = [
                eventId:eventId
        ]
        if ( this.context.rootEntity ) {
            String entityId = this.context.entityId
            if ( entityId == null ) { //mode create, sub model is in options
                entityId = (String)this.entity.getItemId()
                Assert.notNull ( entityId)?.message( "Sub entity id not defined yet for Event id: ${eventId} in workflow ${this.workflowModel.class.name}")
            }
            parameters << [
                    subEntityProperty: (String)this.context.subEntityProperty,
                    entityId         : entityId
            ]
        }

        if ( params )
            parameters << params

        this.context.repository.addEvent(context.rootEntity?:this.entity, new Event (
                executionTime:time,
                nextRetryDelay:Duration.ofMinutes(5),
                maxRetryCount:5,
                runAsCurrentUser:runAsCurrentUser,
                beanName:'coreWorkflowEventHandler',
                parameters: parameters
            ), this.context.transactionContext)

        return this
    }

    void persistWorkflow (){
        MapExt workflow = entity.map('workflow')
        if ( workflow == null ) {
            workflow = entity.makeMap('workflow')
            return
        }

        if (!this.stack) {
            if (this.state != null) {
                workflow.originalState = this.originalState
                workflow.state = this.state
            }

            workflow.workflowId = this.workflowId
            workflow.remove('subState')
            workflow.remove('subWorkflowId')
        } else if (this.stack.size() == 1) {
            Map parent = (Map) this.stack[0]
            workflow.state = parent.state
            workflow.workflowId = parent.workflowId
            workflow.subState = this.state
            workflow.subWorkflowId = this.workflowId
        }

        if ( this.workflow.history && this.state && !this.transitionDef?.skipHistory) {
            ListExt<MapExt> entries = workflow.makeList('history')

            entries.addMap([
                rowId : entries.size(),
                executed : [
                    date : context.transactionContext.getTransactionTime(),
                    user :  context.transactionContext.getCurrentUser()
                    ],
                action : action,
                state : source,
                target: state

            ])

          }
    }
}
