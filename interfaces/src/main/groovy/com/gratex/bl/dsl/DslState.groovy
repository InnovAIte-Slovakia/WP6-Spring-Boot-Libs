package com.gratex.bl.dsl

import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.repository.type.LocalizedString
import groovy.transform.CompileStatic

import java.util.function.Function

@CompileStatic
class DslState extends DslWorkflowItem {

    @Override
    DslState actions(Map < String,DslAction> list) {
        super.actions(list)
        return this
    }

    Map saveModel() {
        Map map = super.saveModel()

        if (this.actions != null)
            map.actions = this.actions.collectEntries { String name, DslAction prop ->
                [name, prop.saveModel()]
            }
        return map
    }

    DslState createTask( DslTask task = null) {
        return (DslState)super.createTask(task)
    }


    @Override
    DslState copy(DslCopyFlag[] flags) {
        DslState result = new DslState()
        flags = defaultCopyFlags(flags)
        mergeTo(result,flags)
        return result
    }

    DslState name (String name) {
        this.name = new LocalizedString(name)
        return this
    }

    DslState name (Map<String,String> name) {
        this.name = new LocalizedString(name)
        return this
    }

    DslState description (String description) {
        this.description = new LocalizedString(description)
        return this
    }

    DslState description (Map<String,String> description) {
        this.description = new LocalizedString(description)
        return this
    }

    DslState required (List<String> required) {
        this.requiredProperties = required
        return this
    }

    DslState required(Function<EntityContext, List<String>> requiredFunction) {
        this.requiredPropertiesFunction = requiredFunction
        return this
    }

//    DslState predicate(String name, Predicate<EntityContext> predicate) {
//        super.predicate(name,predicate)
//        return this
//    }
//
//    DslState rule(String name, Consumer<EntityContext> rule) {
//        super.rule(name,rule)
//        return this
//    }
//
//    DslState predicate(DslClosure closure, Predicate<EntityContext> predicate) {
//        super.predicate(closure,predicate)
//        return this
//    }
//
//    DslState rule(DslClosure closure, Consumer<EntityContext> rule) {
//        super.rule(closure,rule)
//        return this
//    }

//
//    DslState readPermission(Predicate<RuleContext> predicate, List<String> properties, boolean deny = false) {
//        addReadPermission(predicate, properties, deny)
//        return this
//    }
//
//    DslState readPermission(List<String> tokens, List<String> properties, boolean deny = false) {
//        addReadPermission(tokens, properties, deny)
//        return this
//    }

    DslState extension(Map extension) {
        super.extension(extension)
        return this
    }

    DslState color(String palette, String key) {
        super.colorPalette = palette
        super.colorId = key
        return this
    }

    DslState model(DslObject model) {
        this.model = model
        return this
    }
}
