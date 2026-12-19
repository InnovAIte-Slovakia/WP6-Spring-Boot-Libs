package com.gratex.bl.dsl


import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.model.SecurityModel
import com.gratex.bl.repository.type.LocalizedString
import groovy.transform.CompileStatic

import java.util.function.Consumer
import java.util.function.Function
import java.util.function.Predicate

@CompileStatic
class DslAction extends DslWorkflowItem {

    String state
    String componentId
    boolean internal
    boolean skipHistory
    boolean delete
    List<String> allowTokens
    List<String> denyTokens

    List<String> transitionProperties
    List<String> optionalProperties

    DslAction createTask( DslTask task = null) {
        return (DslAction)super.createTask(task)
    }

    DslAction gatewayExclusive(Map < String,DslAction> map) {
        componentId = 'gatewayExclusive'
        super.actions ( map)
        return this
    }

    DslAction followUp(Map < String,DslAction> responseMap) {
        componentId = 'followUp'
        super.actions ( responseMap as Map < String,DslAction> )
        return this
    }

    DslAction state(String value) {
        this.state = value
        return this
    }

    DslAction required(Function<EntityContext, List<String>> requiredFunction) {
        this.requiredPropertiesFunction = requiredFunction
        return this
    }

    @Override
    Map saveModel() {
        Map map = super.saveModel()
        if ( this.componentId != null && this.actions != null)
                map.put ( componentId, this.actions.collectEntries { String name, DslAction prop ->
                    [name, prop.saveModel()]
                })

        if ( this.state != null )
            map.state = this.state
        if ( this.internal )
            map.internal = this.internal
        if ( this.skipHistory )
            map.skipHistory = this.skipHistory
        if ( this.delete )
            map.delete = this.delete
        if (transitionProperties !=null )
            map.transitionProperties = transitionProperties
        if (optionalProperties !=null )
            map.optionalProperties = optionalProperties

        if ( this.denyTokens )
            map.denyTokens = this.denyTokens

        if ( this.allowTokens )
            map.allowTokens = this.allowTokens

        return map
    }
    void mergeTo(DslAction to, DslCopyFlag... flags) {
        super.mergeTo(to,flags)
        to.componentId = componentId
        to.state = state
        to.internal = internal
        to.skipHistory = skipHistory
        to.delete = delete

        to.transition( transitionProperties)
        to.transition( optionalProperties)

        to.deny( denyTokens)
        to.allow(allowTokens)
    }

    @Override
    DslAction copy(DslCopyFlag[] flags) {
        DslAction result = new DslAction()
        flags = defaultCopyFlags(flags)
        mergeTo(result,flags)
        return result
    }

    DslAction name (String name) {
        this.name = new LocalizedString(name)
        return this
    }

    DslAction name (Map<String,String> name) {
        this.name = new LocalizedString(name)
        return this
    }

    DslAction description (String description) {
        this.description = new LocalizedString(description)
        return this
    }

    DslAction description (Map<String,String> description) {
        this.description = new LocalizedString(description)
        return this
    }

    DslAction predicate(String name, Predicate<EntityContext> predicate) {
        super.predicate(name,predicate)
        return this
    }

    DslAction rule(String name, Consumer<EntityContext> rule) {
        super.rule(name,rule)
        return this
    }

    DslAction predicate(DslFunction closure, Predicate<EntityContext> predicate) {
        super.predicate(closure,predicate)
        return this
    }

    DslAction rule(DslFunction closure, Consumer<EntityContext> rule) {
        super.rule(closure,rule)
        return this
    }

    DslAction transition(List<String> properties) {
        if ( transitionProperties == null)
            transitionProperties = []
        transitionProperties.addAll(properties)
        return this
    }
    DslAction optional(List<String> properties) {
        if ( optionalProperties == null)
            optionalProperties = []
        optionalProperties.addAll(properties)
        return this
    }

    DslAction allow(List<String> tokens) {
        if ( allowTokens == null)
            allowTokens = []
        allowTokens.addAll(tokens)
        return this
    }

    DslAction deny(List<String> tokens) {
        if ( denyTokens == null)
            denyTokens = []
        denyTokens.addAll(tokens)
        return this
    }

    DslAction denyWriteAll( Collection<String> properties ) {
        denyWrite( properties, [SecurityModel.ALLOW_ALL], null)
        return this
    }

    DslAction denyWriteAll( Collection<String> properties, List<DslNodePermission> arrayPermissions ) {
        denyWrite( properties, [SecurityModel.ALLOW_ALL], arrayPermissions)
        return this
    }

    DslAction denyWrite(Collection<String> properties , Collection<String> tokens) {
        addWritePermission(tokens, properties, null, true)
        return this
    }

    DslAction denyWrite(Collection<String> properties, List<String> tokens, List<DslNodePermission> arrayPermissions) {
        addWritePermission(tokens, properties, arrayPermissions, true)
        return this
    }

    DslAction allowWriteAll( Collection<String> properties) {
        allowWrite(properties, [SecurityModel.ALLOW_ALL])
        return this
    }

    DslAction allowWrite( Collection<String> properties, List<String> tokens ) {
        if ( tokens != null && tokens.contains('*') )
            tokens = [SecurityModel.ALLOW_ALL]
        addWritePermission(tokens, properties, null, false)
        return this
    }

    DslAction extension(Map extension) {
        super.extension(extension)
        return this
    }

    DslAction model(DslObject model) {
        this.model = model
        return this
    }

    DslAction internal(boolean value=true) {
        this.internal = value
        return this
    }

    DslAction skipHistory(boolean value=true) {
        this.skipHistory = value
        return this
    }
    DslAction delete(boolean value=true) {
        this.delete = value
        return this
    }

    DslAction required (List<String> required) {
        this.requiredProperties = required
        return this
    }
}
