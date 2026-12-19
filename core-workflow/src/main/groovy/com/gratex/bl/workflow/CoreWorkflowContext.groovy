package com.gratex.bl.workflow

import com.gratex.bl.context.CoreEntityContext
import com.gratex.bl.dsl.DslProperty
import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.EntityOptions
import com.gratex.bl.interfaces.RuleContext
import com.gratex.bl.meta.MapObject
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic

@CompileStatic
class CoreWorkflowContext extends CoreEntityContext {

    EntityOptions options

    MapExt request

    MapExt value

    MapObject parent

    Map patch

    String path

    CoreWorkflowContext (EntityContext ctx, MapExt value) {
        //clone context members
        this.options = ctx.options
        this.request = ctx.request
        this.repository = ctx.repository
        this.service = ctx.service
        this.entity = (MapExt) ctx.entity
        this.original = (MapExt) ctx.original

        this.transactionContext = ctx.transactionContext
        this.rootEntity = ctx.rootEntity
        this.entityId = ctx.entityId
        this.warnings = ctx.warnings
        this.model = ctx.model
        this.patch = ctx.patch
        this.subEntityProperty = ctx.subEntityProperty
 //       this.rootEntityId = ctx.rootEntityId
        this.extensions = ctx.extensions()

        if ( value != null ) {
            this.value = value
            //TODO: path init maybe
        } else if ( ctx instanceof RuleContext) {
            this.path = ctx.path
            if ( ctx.meta instanceof DslProperty) {
                this.value = ctx.parentMap
                this.path = this.path.substring(0, this.path.length() - ctx.meta.propertyId.length() -1)
            } else {
                this.value = ctx.valueMap
            }
        }


    }

}
