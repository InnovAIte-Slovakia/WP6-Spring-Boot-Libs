package com.gratex.bl.util


import com.gratex.bl.dsl.*
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.persistence.MapperTraverse
import groovy.transform.CompileStatic

import java.util.function.Function

@CompileStatic
class MapTraverse implements MapperTraverse {

    static class TraverseContext {
        TransactionContext transactionContext
        DslModelItem meta
        Object value
    }

    /**
     * Values with special meaning returned from object traversal closure
     */
    static enum ReturnValue {
        /**
         * Special value used to remove node
         */
        REMOVE
    }

    Function<TraverseContext,Object> closure
    boolean preserveNullValues

    MapTraverse closure (Function<TraverseContext,Object> closure) {
        this.closure = closure
        return this
    }

    MapTraverse preserveNullValues (boolean value) {
        this.preserveNullValues = value
        return this
    }

    @Override
    void apply (TransactionContext ctx, Map rec, DslModelItem model) {
        recursiveApply( ctx , rec, model)
    }

    void applyProperties ( TransactionContext ctx , Map rec, DslObject node ) {

        Map<String,DslModelItem> props = node.objectProperties

        Map modified = [:]
        List keys = rec.keySet().toList()
        TraverseContext  traverseContext = new TraverseContext( transactionContext: ctx )
        for ( keyItem in keys) {
            String key = (String)keyItem
            Object v = rec.get(key)
            if ( v == null ) {
                if ( !preserveNullValues)
                    modified.put( key, null )
            } else {
                DslModelItem prop = props==null?null:props.get(key)
                if ( prop == null ) {
                    if (node.additionalProperties != null)
                        prop = node.additionalProperties
                    else
                        continue
                }

                boolean setNull = false

                if (v instanceof Map) {
                    Map vMap = v
                    // specific if for lookup, skip inner transformation

                    if (vMap.isEmpty())
                        setNull = true
                    else
                        recursiveApply(ctx, v, prop )

                } else if (v instanceof Collection) {
                    Collection vCol = v
                    if ( vCol.isEmpty())
                        setNull = true
                    else
                        recursiveApply(ctx,v, prop)

                }
                if ( setNull )
                    modified.put( key, null )
                else {
                    traverseContext.value = v
                    traverseContext.meta = prop
                    Object cv = closure != null ? closure.apply(traverseContext) : null
                    if (!MapUtils.isNullOrEmpty(cv))
                        modified.put( key, (ReturnValue.REMOVE.is(cv) ? null : cv) )
                }

            }

        }
        for (entry in modified) {
            String k = entry.getKey()
            Object v = entry.getValue()
            if ( v != null)
                rec.put( k, v )
            else
                rec.remove(k)
        }

    }

    void recursiveApply (TransactionContext ctx , Object rec, DslModelItem node) {

        if(node instanceof DslProperty && node.type == DslType.Json ){
            return
        }

        if ( rec instanceof Map) {
            Map map = (Map)rec
            DslObject nodeObj
            if ( node instanceof DslProperty && node.localized && node.type == DslType.String )
                return
            else if ( node instanceof DslOneOf ) {
                nodeObj = node.findType(map)
            } else if ( node instanceof DslObject )
                nodeObj = node
            else if ( node instanceof DslProperty && node.ref != null )
                nodeObj = node.ref.getModel()

            if ( node != null )
                Assert.notNull(nodeObj)?.message("Unknown object type for map value")

            applyProperties ( ctx, map, nodeObj )

        } else if (rec instanceof List) {

            DslModelItem mapNode
            DslArray nodeArray = node.asArray()

            mapNode = nodeArray.items
            boolean isExtArray = !nodeArray.isSimpleTypeArray()

            TraverseContext  traverseContext = new TraverseContext(
                    transactionContext: ctx, meta : mapNode
            )
            for(int i = 0 ; i < rec.size(); i++ ) {
                Object v = rec.get(i)
                if ( isExtArray ) {
                    recursiveApply(ctx, v, mapNode)
                }
                traverseContext.value = v
                Object cv = closure != null ? closure.apply (traverseContext) : null
                if ( cv != null ) {
                    rec.set( i, cv )
                }

            }

        }
    }

}
