package com.gratex.bl.dsl

import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.repository.type.LocalizedString
import com.gratex.bl.utils.Pair
import groovy.transform.CompileStatic

import java.util.function.Consumer
import java.util.function.Function
import java.util.function.Predicate

@CompileStatic
abstract class DslWorkflowItem extends DslBase {

    Map<String, Pair<DslFunction,Consumer<EntityContext>>> rules
    Map<String, Pair<DslFunction,Predicate<EntityContext>>> predicates

    Map < String,DslAction> actions

    LocalizedString description
    LocalizedString name

    Map extensions

    DslObject model

    List <DslTask> tasks

    List<String> requiredProperties

    String colorPalette
    String colorId

    Function<EntityContext, List<String>> requiredPropertiesFunction

    static Set<String> dslKeywords = new HashSet<>([
            'description', 'name', 'rules', 'predicates', 'functions', 'permissions', 'actions', 'state', 'updateInfo',
            'events', 'start', 'model', 'dslModel', 'dslWorkflow', 'response', 'serviceModel', 'transitionProperties',
            'gatewayExclusive', 'followUp', 'requiredProperties', 'requiredPropertiesFunction', 'colorPalette', 'colorId'
    ])

    @Override
    DslWorkflowItem path (String singlePath ) {
        (DslWorkflowItem)super.path(singlePath)
    }

    DslAction asAction() {
        if (this instanceof DslAction)
            return (DslAction) this

        throw new IllegalArgumentException("Dsl item is not instance of dsl action")
    }

    DslState asState() {
        if (this instanceof DslState)
            return (DslState) this

        throw new IllegalArgumentException("Dsl item is not instance of dsl state")
    }

    DslWorkflow asWorkflow() {
        if (this instanceof DslWorkflow)
            return (DslWorkflow) this

        throw new IllegalArgumentException("Dsl item is not instance of dsl workflow")
    }

    void toMapFunctions(Map map, String group, Map<String, Function<EntityContext,Map>> functions) {
        if (functions == null)
            return
        Map mapGroup = (Map) map.get(group)
        if (mapGroup == null) {
            mapGroup = [:]
            map.put(group, mapGroup)
        }
        for (entry in functions) {
            mapGroup.put(entry.key, entry.value)
        }
    }

    static void toMapEntityRules(Map map, String group, Map<String, Pair<DslFunction, Consumer<EntityContext>>> rules) {
        if (rules == null)
            return
        Map mapGroup = (Map) map.get(group)
        if (mapGroup == null) {
            mapGroup = [:]
            map.put(group, mapGroup)
        }
        for (entry in rules) {
            mapGroup.put(entry.key, entry.value)
        }
    }

    void addReadPermission(List<String> tokens, List<String> properties = null, boolean deny = false) {
        if (readPermissions == null)
            readPermissions = []
        readPermissions.add(new DslPermission(tokens: tokens, objectProperties: properties, deny: deny))
    }

    void addWritePermission(List<String> tokens, List<String> properties = null, boolean deny = false) {
        if (writePermissions == null)
            writePermissions = []
        writePermissions.add(new DslPermission(tokens: tokens, objectProperties: properties, deny: deny))
    }

    DslWorkflowItem createTask( DslTask task = null) {
        if ( tasks == null)
            tasks = []
        tasks.add(task)
        return this
    }

    Map saveModel() {
        Map map = [:]

        toMapEntityRules(map,'rules', rules)
        toMapEntityPredicates(map, 'predicates', predicates)

        if (this.actions != null)
            map.actions = this.actions.collectEntries { String name, DslAction prop ->
                [name, prop.saveModel()]
            }

        toMapPermissions(map, 'write' , writePermissions)
        toMapPermissions(map, 'read' , readPermissions)
        if (name !=null )
            map.name = name.value

        if (description !=null )
            map.description = description.value

        if (requiredProperties !=null )
            map.requiredProperties = requiredProperties

        if (requiredPropertiesFunction !=null )
            map.requiredPropertiesFunction = requiredPropertiesFunction

        if (colorPalette !=null )
            map.colorPalette = colorPalette

        if (colorId !=null )
            map.colorId = colorId

        if ( model != null )
            map.model = model.saveModel()

        if (extensions != null)
            map << extensions

        if ( tasks != null ) {
            List<Map> taskList = []
            map.tasks = taskList
            for ( t in tasks ) {
                taskList.add( t.saveModel())
            }
        }

        return map
    }

    abstract DslWorkflowItem copy(DslCopyFlag... flags)

    void mergeTo(DslWorkflowItem to, DslCopyFlag... flags) {

        to.name = to.name ?: this.name
        to.description = to.description ?: this.description
        to.model = to.model ?: this.model
        to.requiredPropertiesFunction = to.requiredPropertiesFunction ?: this.requiredPropertiesFunction

        to.colorPalette = to.colorPalette ?: this.colorPalette
        to.colorId = to.colorId ?: this.colorId

        if (extensions != null)
            to.extensions = to.extensions == null ? new LinkedHashMap<>(this.extensions) : to.extensions << this.extensions

        if (requiredProperties != null) {
            if ( to.requiredProperties == null )
                to.requiredProperties = new ArrayList<>(requiredProperties)
            else
                to.requiredProperties.addAll( this.requiredProperties )
        }

        if (!flags)
            return

        if (flags.contains(DslCopyFlag.All) || flags.contains(DslCopyFlag.Rules)) {
            if (this.rules != null)
                to.rules = to.rules == null ? new LinkedHashMap<>(this.rules) : to.rules << this.rules
            if (this.predicates != null)
                to.predicates = to.predicates == null ? new LinkedHashMap<>(this.predicates) : to.predicates << this.predicates
        }
        if (flags.contains(DslCopyFlag.All) || flags.contains(DslCopyFlag.Permissions)) {
            if (this.readPermissions != null)
                to.readPermissions = to.readPermissions == null ? new LinkedList<DslPermission>(this.readPermissions) : to.readPermissions + this.readPermissions
            if (this.writePermissions != null)
                to.writePermissions = to.writePermissions == null ? new LinkedList<DslPermission>(this.writePermissions) : to.writePermissions + this.writePermissions
        }
        if (flags.contains(DslCopyFlag.All) || flags.contains(DslCopyFlag.Actions)) {
            if (this.actions != null) {
                if ( to.actions == null )
                    to.actions = new LinkedHashMap<String, DslAction>(this.actions)
                else
                    to.actions.putAll(this.actions)
            }
        }

        if ( tasks != null)
            to.tasks = tasks

    }
    DslWorkflowItem predicate(String name, Predicate<EntityContext> rule) {
        if (predicates == null)
            predicates = [:]
        predicates.put(name, new Pair<>(new DslFunction().name(name), rule))
        return this
    }

    DslWorkflowItem rule(String name, Consumer<EntityContext> rule) {
        if (rules == null)
            rules = [:]
        rules.put(name, new Pair<>(new DslFunction().name(name), rule))
        return this
    }

    DslWorkflowItem predicate(DslFunction closure, Predicate<EntityContext> rule) {
        if (predicates == null)
            predicates = [:]
        predicates.put(closure.name, new Pair<>(closure, rule))
        return this
    }

    DslWorkflowItem rule(DslFunction closure, Consumer<EntityContext> rule) {
        if (rules == null)
            rules = [:]
        rules.put(closure.name, new Pair<>(closure, rule))
        return this
    }

/*
    DslWorkflowItem permission(Predicate<EntityContext> predicate) {
        if (permissions == null)
            permissions = []
        permissions.add(new DslEntityPermission(predicate: predicate))
        return this
    }

    DslWorkflowItem permission(List<String> tokens) {
        if (permissions == null)
            permissions = []
        permissions.add(new DslEntityPermission(tokens: tokens))
        return this
    }
*/

    DslWorkflowItem extension(Map extension) {
        if (extensions == null)
            extensions = [:]

        extensions << extension
        return this
    }

    DslWorkflowItem model(DslObject model) {
        this.model = model
        return this
    }


    DslWorkflowItem actions(Map < String, DslAction> actions) {
        if ( this.actions == null )
            this.actions = actions
        else
            this.actions.putAll(actions)
        return this
    }

    @Override
    DslWorkflowItem selectOne(String pathPart) {
        return actions?.get(pathPart)
    }

    @Override
    protected Map<String, DslBase> selectAll(Collection<String> pathParts) {
        Map<String, DslBase> result = [:]
        for ( part in pathParts)
            findWildcardInMap( (Map) actions,result,part)
        return result
    }

    @Override
    protected void removeAll(Collection<String> pathParts) {
        if ( actions == null )
            return
        Map<String,DslBase> toRemove = selectAll(pathParts)

        for ( entry in toRemove)
            actions.remove(entry.key)
    }

    @Override
    protected void setPath(String pathPart, DslBase item) {
        if (actions == null)
            actions = [:]
        actions.put(pathPart, (DslAction)item)
    }

}







