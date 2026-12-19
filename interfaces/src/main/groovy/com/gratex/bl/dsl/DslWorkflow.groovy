package com.gratex.bl.dsl

import com.gratex.bl.application.ApplicationEnvironment
import com.gratex.bl.application.ApplicationEnvironmentStatic
import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.http.JsonSchemaGenerator
import com.gratex.bl.interfaces.service.EntityService
import com.gratex.bl.repository.type.LocalizedString
import groovy.transform.CompileStatic

import java.util.function.Consumer
import java.util.function.Function
import java.util.function.Predicate

@CompileStatic
class DslWorkflow extends DslWorkflowItem {
    Map<String, Function<EntityContext,Map>> meta
    Map<String, DslState> states
    Map<String, DslAction> events
    DslAction start
    boolean history
    boolean updateInfo = ApplicationEnvironmentStatic.updateInfo
    String defaultAction
    EntityService defaultTaskService
    DslObject serviceModel

    DslWorkflow build() {
        if (alreadyBuilt)
            return this
        super.build()

        if ( serviceModel == null || states == null)
            return

        for ( state in states.values() ) {
            if ( state.actions == null )
                continue

            for ( action in state.actions.values()) {
                createActionModel(action)

            }
        }

        if ( actions != null ) {
            for ( action in actions.values()) {
                createActionModel(action)
            }
        }
        //TODO: foreach state and each action
        // set model by required properties if model is null

        return this
    }

    void createActionModel(DslAction action){
         if ( action.requiredProperties != null) {
             List<String> required = []
             required.addAll(action.requiredProperties)
             if (action.transitionProperties != null)
                 required.addAll(action.transitionProperties)
             action.model(
                     DslFactory.from(this.model, serviceModel.include(required))
                             .override(required, item -> item.required().persistent(true))

             )
         } else if (action.transitionProperties != null )
            action.model(
                    DslFactory.from ( this.model, serviceModel.include(action.transitionProperties ))
                            .override (action.transitionProperties , item -> item.required().persistent(true))
                            .schemaType(JsonSchemaGenerator.SchemaType.create)

            )

        if (action.optionalProperties != null) {
                action.model( DslFactory.from(action.model != null?action.model:this.model,
                        serviceModel.include(action.optionalProperties )))
        }

        action.model?.build()
    }

    DslWorkflow serviceModel( DslObject serviceModel) {
        this.serviceModel = serviceModel
        if ( this.model == null )
            this.model = serviceModel.include(['_revision'])
        return this
    }

    @Override
    DslWorkflow actions(Map < String, DslAction> actions) {
        super.actions(actions)
        return this
    }

    DslWorkflow start(DslAction action) {
        start = action
        return this
    }

    DslWorkflow history(boolean value) {
        history = value
        return this
    }

    DslWorkflow updateInfo(boolean value) {
        updateInfo = value
        return this
    }

    DslWorkflow events(Map<String, DslAction> actions) {
        if ( this.events == null )
            this.events = actions
        else
            this.events << actions
        return this
    }

    DslWorkflow states(Map<String, DslState> states) {
        if ( this.states == null )
            this.states = states
        else
            this.states << states
        return this
    }
    DslWorkflow defaultAction (String action) {
        this.defaultAction = action
        return this
    }

    DslWorkflow defaultTaskService ( EntityService service){
        this.defaultTaskService = service
        return this
    }

    DslWorkflow name (String name) {
        this.name = new LocalizedString(name)
        return this
    }

    DslWorkflow name (Map<String,String> name) {
        this.name = new LocalizedString(name)
        return this
    }

    DslWorkflow description (String description) {
        this.description = new LocalizedString(description)
        return this
    }

    DslWorkflow description (Map<String,String> description) {
        this.description = new LocalizedString(description)
        return this
    }

    DslWorkflow tokenPredicate(String name, Predicate<EntityContext> predicate) {
        super.predicate(name,predicate)
        return this
    }

//    DslWorkflow rule(String name, Consumer<EntityContext> rule) {
//        super.rule(name,rule)
//        return this
//    }

    DslWorkflow meta(String name, Function<EntityContext,Map> function) {
        if (meta == null)
            meta = [:]
        meta.put(name, function)
        return this
    }
//
//    DslWorkflow readPermission(Predicate<RuleContext> predicate, List<String> properties, boolean deny = false) {
//        addReadPermission(predicate, properties, deny)
//        return this
//    }
//
//    DslWorkflow readPermission(List<String> tokens, List<String> properties, boolean deny = false) {
//        addReadPermission(tokens, properties, deny)
//        return this
//    }

    DslWorkflow extension(Map extension) {
        super.extension(extension)
        return this
    }

    DslWorkflow model(DslObject model) {
        this.model = model
        return this
    }
    @Override
    Map saveModel() {
        Map map = super.saveModel()

        if (this.meta != null )
            map.meta = this.meta

        if (this.actions != null)
            map.actions = this.actions.collectEntries ( (String name, DslAction prop) ->
                [name, prop.saveModel()])


        if (this.states != null)
            map.states = this.states.collectEntries (( String name, DslState prop) ->
                [name, prop.saveModel()]
            )

        if (this.events != null)
            map.events = this.events.collectEntries (( String name, DslAction prop) ->
                [name, prop.saveModel()]
            )

        if (this.start != null)
            map.start = this.start.saveModel()

        if (this.history )
            map.history = true

        if (this.updateInfo )
            map.updateInfo = true

        if (this.defaultAction != null )
            map.defaultAction = defaultAction

        if (this.defaultTaskService != null )
            map.defaultTaskService = defaultTaskService.beanName

        return map
    }

    @Override
    DslWorkflow copy(DslCopyFlag ... flags ) {
        DslWorkflow result = new DslWorkflow()
        flags = defaultCopyFlags(flags)
        mergeTo(result, flags)

        if (flags.contains(DslCopyFlag.All) || flags.contains(DslCopyFlag.States)) {
            if (this.states == null)
                result.states = [:]
            result.states.putAll(this.states)
        }
        if (flags.contains(DslCopyFlag.All) || flags.contains(DslCopyFlag.Events)) {
            if (this.events == null)
                result.events = [:]
            result.events.putAll(this.events)
        }
        if (flags.contains(DslCopyFlag.All) || flags.contains(DslCopyFlag.Actions)) {
            if (this.actions == null)
                result.actions = [:]
            result.actions.putAll(this.actions)
            result.start = start
        }

        if (this.meta != null ) {
            if (result.meta == null)
               result.meta = [:]
            result.meta.putAll(this.meta)
        }
        result.history = history
        result.updateInfo = updateInfo
        result.defaultAction = defaultAction
        result.defaultTaskService = defaultTaskService
        result.serviceModel = serviceModel
        return result
    }

    @Override
    DslWorkflowItem selectOne(String part) {
        if ( part == 'start' )
            return start
        else if ( part.startsWith('event$')) {
            return events?.get(part)
        } else {
            DslState state = states?.get(part)
            if ( state != null )
                return state

            return actions?.get(part)

        }
    }


    @Override
    Map<String, DslBase> selectAll(Collection<String> pathParts) {
        Map<String, DslBase> result = [:]
        for ( part in pathParts) {
            if ( part == 'start' && start != null)
                result.put('start',start)
            else if ( part.startsWith('event$')) {
                findWildcardInMap((Map)events, result, part)
            } else {
                findWildcardInMap((Map)states, result, part)
                findWildcardInMap((Map)actions, result, part)
            }
        }

        return result
    }

    @Override
    void removeAll(Collection<String> pathParts) {
        Map<String,DslBase> toRemove = selectAll(pathParts)

        for ( entry in toRemove) {
            if (entry.key == 'start') {
                start = null
            } else if (entry.value instanceof DslState) {
                if (states != null)
                states.remove(entry.key)

            } else if (entry.value instanceof DslAction) {
                if ( entry.key.startsWith('event$')) {
                    String eventName = entry.key.substring(6)
                    if (events != null)
                        events.remove(eventName)
                } else if (actions != null)
                   actions.remove(entry.key)
            }
        }
    }

    @Override
    void setPath(String pathPart, DslBase item) {
        if (pathPart == 'start') {
            start((DslAction)item)
        } else if ( item instanceof DslState ) {
            if ( states == null )
                states = [:]
            states.put(pathPart,(DslState)item)

        } else if ( item instanceof DslAction ){
            if ( pathPart.startsWith('event$')) {
                String eventName = pathPart.substring(6)
                if (events == null)
                    events = [:]
                events.put(eventName,(DslAction)item)
            } else {
                if (actions == null)
                    actions = [:]
                actions.put(pathPart, (DslAction)item)
            }
        }
    }

    protected Collection<String> replaceWorkflowPath(Collection<String>  propertyList) {

        for (path in propertyList)
            if (path.startsWith('event.')) {
                List<String> result = []
                for (inner in propertyList)
                    if (inner.startsWith('event.'))
                        result.add('event$' + inner.substring(6))
                    else
                        result.add (inner)

                return result
            }

        return propertyList
    }

    @Override
    DslWorkflow include(Collection<String> propertyList , DslCopyFlag... copyFlags){
        (DslWorkflow)super.include(replaceWorkflowPath(propertyList), copyFlags)
    }

    @Override
    DslWorkflow exclude(Collection<String> propertyList, DslCopyFlag... copyFlags){
        (DslWorkflow)super.exclude(replaceWorkflowPath(propertyList), copyFlags)
    }

    DslWorkflow override(List<String> propertyList, Consumer<? extends DslWorkflowItem> closure){
        (DslWorkflow)super.overrideInternal(replaceWorkflowPath(propertyList),closure)
    }

    DslWorkflow override(String property, Consumer<? extends DslWorkflowItem> closure) {
        override([property],closure)
    }

    DslWorkflow override( Consumer<DslWorkflow> closure) {
        DslWorkflow result = copy(DslCopyFlag.All)
        return closure.accept(result)
    }

}