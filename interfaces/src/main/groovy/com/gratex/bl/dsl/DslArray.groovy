package com.gratex.bl.dsl

import com.gratex.bl.interfaces.RuleContext
import com.gratex.bl.interfaces.http.JsonSchemaGenerator
import com.gratex.bl.repository.type.LocalizedString
import groovy.transform.CompileStatic
import org.springframework.util.Assert

import java.util.function.Consumer
import java.util.function.Function
import java.util.function.Predicate

/**
 * Array contains list of values of given type. type can be simple or object or object choice
 */
@CompileStatic
class DslArray extends DslModelItem<Map> {

    DslModelItem items

    int minItems
    int maxItems

    DslArray build() {

        if ( alreadyBuilt )
            return
        super.build()
        items.propertyId = this.propertyId
        items.build()
        refreshRecursiveFlags(items)
        //detect native class
        return this
    }

    @Override
    boolean isEmpty() { return items == null || items.isEmpty() }

    @Override
    DslArray copy(DslCopyFlag ... flags ) {
        DslArray result = new DslArray()

        mergeTo(result, defaultCopyFlags(flags))
        result.items = items
        result.maxItems = maxItems
        result.minItems = minItems
        return result
    }

    DslArray items (DslModelItem items) {
        alreadyBuilt = false
        this.items = items
        return this
    }

    DslArray minItems (int value) {
        this.minItems = value
        return this
    }

    DslArray maxItems (int value) {
        this.maxItems = value
        return this
    }

    DslArray required (boolean value = true) {
        this.required = value
        return this
    }

    DslArray calculated (boolean value = true) {
        this.calculated = value
        return this
    }

    DslArray persistent (boolean value = true) {
        this.persistent = value
        return this
    }

    DslArray json (boolean value = true) {
        this.jsonStorage = value
        return this
    }


    DslArray internal (boolean value = true) {
        this.internal = value
        return this
    }

    DslArray skipHistory (boolean value = true) {
        this.skipHistory = value
        return this
    }

    DslArray revisionId (boolean value = true) {
        this.revisionId = value
        return this
    }

    DslArray resolve (boolean value = true) {
        this.resolve = value
        return this
    }

    DslArray framework (boolean value = true) {
        this.framework = value
        return this
    }

    boolean isSimpleTypeArray() {
        items instanceof DslProperty
    }

    DslArray name (String name) {
        this.name = new LocalizedString(name)
        return this
    }

    DslArray name (Map<String,String> name) {
        this.name = new LocalizedString(name)
        return this
    }

    DslArray description (String description) {
        this.description = new LocalizedString(description)
        return this
    }

    DslArray description (Map<String,String> description) {
        this.description = new LocalizedString(description)
        return this
    }

    DslArray projectionExcludeRead (boolean value = true) {
        this.projectionExcludeRead = value
        return this
    }

    DslArray projectionExclude (boolean value = true) {
        this.projectionExclude = value
        return this
    }

    DslArray projectionInclude (boolean value = true) {
        this.projectionInclude = value
        return this
    }


    @Override
    Map saveModel() {
        Map map = super.saveModel()
        map.type = 'array'
        map.items = items instanceof DslOneOf ? items.saveModel().type  : items.saveModel()

        if ( minItems != 0)
            map.minItems = minItems
        if ( maxItems != 0)
            map.maxItems = maxItems
        return map
    }

    DslArray inputRule(String name, Consumer<RuleContext> rule) {
        addInputRule( new DslFunction().name(name), rule)
        return this
    }

    DslArray inputRule(DslFunction closure, Consumer<RuleContext> rule) {
        addInputRule( closure, rule)
        return this
    }

    DslArray inputValidation(String name, Consumer<RuleContext> rule) {
        addInputValidation( new DslFunction().name(name), rule)
        return this
    }

    DslArray inputValidation(DslFunction closure, Consumer<RuleContext> rule) {
        addInputValidation( closure, rule)
        return this
    }


    DslArray initRule(String name, Consumer<RuleContext> rule) {
        addInitRule( new DslFunction().name(name), rule)
        return this
    }

    DslArray initRule(DslFunction closure, Consumer<RuleContext> rule) {
        addInitRule( closure, rule)
        return this
    }


    DslArray deleteRule(String name, Consumer<RuleContext> rule) {
        addDeleteRule( new DslFunction().name(name), rule)
        return this
    }

    DslArray deleteRule(DslFunction closure, Consumer<RuleContext> rule) {
        addDeleteRule( closure, rule)
        return this
    }

    DslArray saveRule(String name, Consumer<RuleContext> rule) {
        addSaveRule( new DslFunction().name(name), rule)
        return this
    }

    DslArray saveRule(DslFunction closure, Consumer<RuleContext> rule) {
        addSaveRule( closure, rule)
        return this
    }

    DslArray saveValidation(String name, Consumer<RuleContext> rule) {
        addSaveValidation( new DslFunction().name(name), rule)
        return this
    }

    DslArray saveValidation(DslFunction closure, Consumer<RuleContext> rule) {
        addSaveValidation(closure, rule)
        return this
    }

    DslArray readRule(String name, Consumer<RuleContext> rule) {
        addReadRule( new DslFunction().name(name), rule)
        return this
    }

    DslArray readRule(DslFunction closure, Consumer<RuleContext> rule) {
        addReadRule( closure, rule)
        return this
    }

    DslArray extension(Map extension) {
        super.extension(extension)
        return this
    }

    @Override
    DslModelItem selectOne(String pathPart) {
        if ( items == null)
            return null

        if (pathPart == '#' )
            return items
        else
            return (DslModelItem) items.selectOne(pathPart)
    }

    @Override
    Map<String,DslBase> selectAll(Collection<String> pathParts ) {
        if ( items == null)
            return [:]

        Map<String,DslBase> result = items.selectAll(pathParts)
        if (pathParts.contains('#') )
            result.put('#',items)

        return result
    }

/*
    @Override
    protected void removeAll(Collection<String> pathParts ) {
        items.removeAll(pathParts)
    }
*/

    @Override
    void setPath(String pathPart, DslBase item) {
        if (pathPart == '#' )
            items = (DslModelItem)item
        else
            items.setPath(pathPart,item)
    }

    @Override
    protected <T extends DslModelItem> Map<String, T> findAll (Class<T> cls, List<String> path, Predicate<T> closure) {
        Map<String, T>result

        if ( cls.isAssignableFrom(this.class) && closure.test((T)this)){
            result = [:]
            result.put (path.join('.'), (T)this)
        }

        if ( items != null ) {
            path.add('#')
            Map<String, T> subResult = items.findAll (cls, path, closure)
            path.removeLast()
            if ( subResult != null ) {
                if ( result == null )
                    result = subResult
                else
                    result.putAll(subResult)
            }
        }

        return result
    }


    @Override
    protected <T extends DslModelItem> void traverseAll (DslModelContext<T> ctx, Function<DslModelContext<T>,Boolean> closure) {
        ctx.item = (T)this
        if (ctx.cls.isAssignableFrom(this.class))
            if ( !closure.apply(ctx))
                return

        if ( items != null ) {
            ctx.itemPath.add(items)
            items.traverseAll (ctx, closure)
            ctx.itemPath.removeLast()
        }
    }

    @Override
    protected DslModelItem applyAll (List<String> path, JsonSchemaGenerator.SchemaType schemaType, Function<DslModelItem, DslModelItem> closure){
        if ( this.schemaType != null )
            schemaType = this.schemaType
        else
            this.schemaType = schemaType

        if ( closure.apply(this) == null ){
            return null
        }

        if ( items != null ) {
            items = items.applyAll ( path, schemaType, closure)
        }

        return this
    }


    @Override
    DslBase copyEmpty( DslCopyFlag ... flags ) {
        DslArray result = copy(DslCopyFlag.Basic)
        result.items = (DslModelItem)items.copyEmpty(flags)
        return result
    }


}
