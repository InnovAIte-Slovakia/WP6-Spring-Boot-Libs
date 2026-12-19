package com.gratex.bl.dsl

import com.gratex.bl.interfaces.cache.CacheIndex
import com.gratex.bl.object.ListExt
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic
import org.bson.conversions.Bson

/**
 * Object type. Object contains named properties
 */
@CompileStatic
class DslIndex implements CacheIndex<MapExt,Object>{
    String name
    String propertyId
    Map<String,Integer> fields
    String path
    protected Bson filter
    protected boolean unique
    protected boolean drop
    protected boolean text
    protected boolean applicationUniqueCheck
    protected boolean cache
    protected boolean unaccent

    DslIndex unique(boolean value=true) {
        this.unique = value
        return this
    }

    DslIndex unaccent(boolean value=true) {
        this.unaccent = value
        return this
    }

    DslIndex text(boolean value=true) {
        this.text = value
        return this
    }

    DslIndex drop(boolean value=true) {
        this.drop = value
        return this
    }

    DslIndex applicationUniqueCheck(boolean value=true) {
        this.applicationUniqueCheck = value
        return this
    }

    DslIndex cache(boolean value=true) {
        this.cache = value
        return this
    }

    DslIndex fields(List<String> properties) {
        this.fields = properties.collectEntries(it ->[it, 1] )
        return this
    }

    DslIndex fields(Map<String,Integer> properties) {
        this.fields = properties
        return this
    }

    DslIndex filter(Bson filter) {
        this.filter = filter
        return this
    }

    DslIndex name(String name) {
        this.name = name
        return this
    }

    String getName() {
        return name==null?propertyId:name
    }

    Map saveModel() {
        Map result = [:]
        if ( name != null )
            result.name = name
        if ( unique )
            result.unique = unique
        if ( unaccent )
            result.unaccent = unaccent   
        if ( text )
            result.text = text
        if ( drop )
            result.drop = drop
        if ( cache )
            result.cache = cache
        if ( applicationUniqueCheck )
            result.applicationUniqueCheck = applicationUniqueCheck
        if ( filter != null )
            result.partialExpressionFilter = filter
        if ( this.fields != null )
            result.fields = this.fields

        return result
    }
    @Override
    Object value(MapExt o) {
        if ( this.fields == null )
            return null
        if ( fields.size() == 1 ) {
            return o.getAt(fields.keySet().first())
        } else
            return o.subMap(fields.keySet())
    }

    @Override
    Collection<Object> values(MapExt o) {
        Object retVal
        if ( this.fields != null ) {
            Object pathObject = o.getAt(path)
            if ( pathObject instanceof MapExt ) {
                if (fields.size() == 1)
                    retVal = pathObject.getAt(fields.keySet().first())
                else
                    retVal = pathObject.subMap(this.fields.keySet())
            } else if ( pathObject instanceof ListExt) {
                List<Object> retList = []
                for (item in pathObject ) {
                    if (fields.size() == 1)
                        retList.add(item.getAt(fields.keySet().first()))
                    else {
                        MapExt mapExt = (MapExt)item
                        Object val = mapExt.subMap(this.fields.keySet())
                        retList.add( val)
                    }
                }
                retVal = retList
            }
        } else
            retVal = o.getAt(path)

        if ( retVal == null )
            return null

        if ( retVal instanceof List )
            return retVal
        else
            return Collections.singletonList(retVal)
    }

    @Override
    boolean isUnique() {
        return unique
    }

    boolean isUnaccent() {
        return unaccent
    }

    boolean isApplicationUniqueCheck() {
        return applicationUniqueCheck
    }

    boolean isText() {
        return text
    }

    boolean isDrop() {
        return drop
    }

    Bson getFilter() {
        return filter
    }
}