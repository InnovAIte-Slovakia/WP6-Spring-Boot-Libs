package com.gratex.bl.dsl

import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.RuleContext
import com.gratex.bl.util.StringUtils
import com.gratex.bl.utils.Pair
import groovy.transform.CompileStatic

import java.util.function.Consumer
import java.util.function.Function
import java.util.function.Predicate

@CompileStatic
abstract class DslBase {

    boolean alreadyBuilt
    List<DslPermission> readPermissions
    List<DslPermission> writePermissions

    /**
     * Path pattern syntax :
     *
     * object.property - single property from object properties
     * object.$.property - single property from additional properties
     * object.array - array property
     * object.array.  - array property items
     * object.array.property - property inside array
     *
     * if object or array contains oneOf types
     * array.*.property - property from all one of choices where property exists
     * array.person.property - property from one of choice person ( person is one of Id value )
     *
     * wildcard syntax is available everywhere. In wildcard pattern * represents set of any chars and ? stands for one char
     *
     * object.prop*  - all object props starting with prop
     * object.??Prop - all props with arbitrary 2 char prefix and suffix Prop
     *
     * Workflow paths have the following syntax (path starts from workflow root)
     * state
     * state.action
     * state.action.component
     * state.action.component.component
     * event
     * event.component
     * start
     * start.component
     *
     * where component can be currently only gatewayExclusive or followUp
     * start is constant representing start workflow action.
     * other path parts represent arbitrary name of state, action, component
     * @param paths
     * @return
     */
    Map<String,Map> propertyTree ( Collection<String> paths, boolean applySelf ){
        Map<String,Map> result = [:]
        for ( prop in paths ) {
            String[] dotSplit = prop.split('\\.')
            Map<String,Map> current = result
            for ( int i = 0 ; i < dotSplit.length ; i++ ) {
                String part = dotSplit[i]
                Map<String,Map> map = (Map<String,Map> )current.get(part)
                if ( map == null )
                    if ( i + 1 == dotSplit.length )
                        current.put(part,applySelf ? [ '^' : null ] : null )
                    else {
                        map = [:]
                        current.put(part, map)
                    }

                current = map

            }

        }
        return result
    }

    void treeToPaths ( Collection<String> result ,  Map<String,Map> tree , String path = null) {

        for ( entry in tree ) {
            String innerPath = path == null ? entry.key : path + '.' + entry.key
            if ( entry.value != null )
                treeToPaths ( result, entry.value , innerPath )
            else
                result.add( innerPath )
        }

    }

    abstract DslBase copy(DslCopyFlag... flags)

    DslBase copyEmpty( DslCopyFlag ... flags ) {
        copy (flags)
    }

    static <T extends EntityContext> Map<String, Function<T,Map>> loadFunctions(Map functions) {

        Map<String, Function<T, Map>> result = [:]
        for (entry in (Map) functions) {
            Object val = entry.value
            if (val instanceof Function)
                result.put(entry.key.toString(), val)
            else if (val instanceof Closure)
                result.put(entry.key.toString(), (Function) val)
        }
        return result
    }


    static Map<String, Pair<DslFunction, Consumer<RuleContext>>> loadRules(Map rules) {

        Map<String, Pair<DslFunction, Consumer<RuleContext>>> result = [:]
        for (entry in (Map) rules) {
            Object val = entry.value
            String name = entry.key.toString()
            if ( val instanceof Pair )
                result.put( name, val )
            else if (val instanceof Consumer)
                result.put(name, new Pair<> (new DslFunction().name(name), val))
            else if (val instanceof Closure)
                result.put(name, new Pair<> (new DslFunction().name(name), (Consumer)val))

        }
        return result
    }

    static Map<String, Pair<DslFunction, Consumer<EntityContext>>> loadEntityRules(Map rules) {

        Map<String, Pair<DslFunction, Consumer<EntityContext>>> result = [:]
        for (entry in (Map) rules) {
            Object val = entry.value
            String name = entry.key.toString()
            if ( val instanceof Pair )
                result.put( name, val )
            else if (val instanceof Consumer)
                result.put(name, new Pair<> (new DslFunction().name(name), val))
            else if (val instanceof Closure)
                result.put(name, new Pair<> (new DslFunction().name(name), (Consumer)val))

        }
        return result
    }

    static Map<String, Pair<DslFunction, Predicate<RuleContext>>> loadPredicates(Map predicates) {

        Map<String, Pair<DslFunction, Predicate<RuleContext>>> result = [:]
            for ( entry in (Map)predicates ) {
                Object val = entry.value
                String name = entry.key.toString()
                if ( val instanceof Pair )
                    result.put( name, val )
                else if ( val instanceof Predicate)
                    result.put(name,new Pair<> (new DslFunction().name(name), val))
                else if ( val instanceof Closure )
                    result.put(name, new Pair<> (new DslFunction().name(name), (Predicate)val))
            }
            return result
    }

    static Map<String, Pair<DslFunction, Predicate<EntityContext>>> loadEntityPredicates(Map predicates) {

        Map<String, Pair<DslFunction, Predicate<EntityContext>>> result = [:]
        for ( entry in (Map)predicates ) {
            Object val = entry.value
            String name = entry.key.toString()
            if ( val instanceof Pair )
                result.put( name, val )
            else if ( val instanceof Predicate)
                result.put(name,new Pair<> (new DslFunction().name(name), val))
            else if ( val instanceof Closure )
                result.put(name, new Pair<> (new DslFunction().name(name), (Predicate)val))
        }
        return result
    }


    void toMapPermissions(Map map, String subGroup, List<DslPermission> permissions) {
        if (permissions == null)
            return
        Map mapGroup = (Map) map.get('permissions')
        if (mapGroup == null) {
            mapGroup = [:]
            map.put('permissions', mapGroup)
        }
        List listPerm = (List) mapGroup.get(subGroup)
        if (listPerm == null) {
            listPerm = []
            mapGroup.put(subGroup, listPerm)
        }
        for (perm in permissions) {
            if (perm.objectProperties == null && perm.nodePermissions == null) {
                if (perm.tokens != null)
                    listPerm.add(perm.tokens)
            } else {
                Map perMap = [:]
                if (perm.tokens != null)
                    perMap.tokens = perm.tokens
                if (perm.objectProperties != null)
                    perMap.put('properties', perm.objectProperties)
                if (perm.deny)
                    perMap.deny = perm.deny
                if (perm.nodePermissions != null)
                    perMap.items = perm.nodePermissions.collect (item -> item.toString() )
                listPerm.add(perMap)
            }

        }

    }

    List<DslPermission> loadPermissions(Object permissions) {
        if (permissions instanceof List) {
            List<DslPermission> result = []
            for (perm in permissions) {
                if (perm instanceof List) {
                    result.add(new DslPermission(tokens: (List<String>) perm))
                } else if (perm instanceof Map) {
                    Map map = (Map) perm
                    List tokens = (List) map.tokens
                    for (tokenItem in tokens) {
                        List<DslNodePermission> nodePermissions = null
                        List<String> items = (List<String>) map.items
                        if (items != null) {
                            nodePermissions = items.collect (item-> DslNodePermission.valueOf(item) )
                        }
                        if (tokenItem instanceof List) {
                            result.add(new DslPermission(tokens: (List<String>) tokenItem, objectProperties: (List<String>) map.properties,
                                    deny: (Boolean) map.deny, nodePermissions: nodePermissions))
                        }
                    }
                }
            }
            return result
        }
        return null
    }

    DslCopyFlag[] defaultCopyFlags(DslCopyFlag[] flags) {
        if (flags != null && flags.length != 0)
            return flags

        DslCopyFlag[] defaultFlags = new DslCopyFlag[1]
        defaultFlags[0] = DslCopyFlag.All
        return defaultFlags
    }

    DslBase build() {
        alreadyBuilt = true
        return this
    }

    protected boolean isEmpty() { false }
    DslBase selectOne(String pathPart) { return null }
    protected Map<String,DslBase> selectAll(Collection<String> pathParts ) { return null }
    protected void removeAll(Collection<String> pathParts ) {}
    protected void setPath ( String pathPart, DslBase item) {}


    protected void pathPutSpecific (Map<String,DslBase> result, String key, DslBase value ) {

/*        if ( value instanceof DslArray && value.items != null )
            result.put ( '#', value.items )
        else if ( value instanceof DslOneOf && value.types != null )
            for ( int i = 0 ; i < value.types.size() ; i++ )
                result.put('#'+i.toString(),value.types[i])
        else*/
            result.put ( key, value )
    }

    protected void findWildcardInMap ( Map<String,DslBase> source , Map<String,DslBase> result , String pathPart) {

        if (source == null )
            return

        if (pathPart.contains('*') || pathPart.contains('?')) {
            for ( entry in source ) {
                if ( StringUtils.wildcardMatch(entry.key,pathPart))
                    pathPutSpecific(result,entry.key,entry.value)
            }
        } else {
            DslBase item = source.get(pathPart)
            if (item != null)
                pathPutSpecific(result,pathPart,item)

        }
    }

    protected void applyPathPart(String pathPart, Function<DslBase,DslBase> closure) {
        Map<String, DslBase> items = selectAll([pathPart])
        if ( items == null )
            return
        for (entry in items) {
            //may be null in special case additionalProperties:true
            setPath(entry.key, entry.value?closure.apply(entry.value):null)
        }
    }

    DslBase overrideTraverse(DslBase current, Map<String,Map> propertyTree, Consumer<DslBase> closure, DslCopyFlag... copyFlags) {

        DslBase result = current.copy(copyFlags)

        for ( entry in propertyTree ) {
            if ( entry.key == '^' )
                continue

            if (entry.value.containsKey('^'))
                result.applyPathPart(entry.key ,(DslBase item) -> {
                    DslBase clone = item.copy( DslCopyFlag.All)
                    closure.accept(clone)
                    return clone
                })

            result.applyPathPart(entry.key, item->
                overrideTraverse(item, (Map<String,Map>)entry.value, closure, copyFlags)
            )
        }

        return result

    }

    /**
     * optimizes select path method for finding one model item by single path
     * @param path
     * @return
     */
    DslBase path (String singlePath ) {

        int index = 0
        DslBase current = this
        for(;;) {
            int newIndex = singlePath.indexOf('.',index)
            int toIndex = newIndex == -1?singlePath.length():newIndex
            String split = singlePath.substring(index, toIndex)
            if ( current instanceof DslOneOf ) {
                DslOneOf oneOf = current
                DslObject part = oneOf.trySpecificPart( split)
                if ( part != null )
                    current = part
                else {
                    //try to find path recursively in each one of type, return the first match
                    String subPath = singlePath.substring(index)
                    if (oneOf.types != null)
                        for (obj in oneOf.types) {
                            DslModelItem result = obj.path(subPath)
                            if (result != null)
                                return result
                        }
                    return null
                }
            } else {
                current = current.selectOne(split)
            }

            if (current == null)
                return null
            if ( newIndex == -1 )
                break

            index = newIndex + 1
        }
        return current
    }

    DslBase extractTraverse (DslBase current, Map<String,Map> propertyTree, boolean exclude, DslCopyFlag... copyFlags) {

        if ( exclude ) {
            DslBase result = current.copy(copyFlags)
            if ( result instanceof DslObject) {
                List<String> toRemove = []
                for (entry in propertyTree) {
                    if (entry.value == null)
                        toRemove.add(entry.key)
                }

                result.removeAll(toRemove)

                for ( entry in propertyTree ) {
                    if ( entry.value != null ) {
                        Map<String,DslBase> children = current.selectAll( [entry.key])
                        if ( children != null)
                            for ( child in children) {
                                //                       if ( child.value != null)
                                result.setPath(child.key, extractTraverse(child.value, entry.value, true, copyFlags))
                            }
                    }
                }
            } else if ( result instanceof DslArray ) {
                result.setPath('#', extractTraverse(result.items, propertyTree, true, copyFlags))
            } else if ( result instanceof DslOneOf ) {
                int i = 0
                for ( type in result.types) {
                    result.setPath('#' + i, extractTraverse(type, propertyTree, true, copyFlags))
                    i++
                }
            }

            return result
        } else {
            //copy empty result

            if ( current instanceof DslProperty)
                return current.copy(copyFlags)

            DslBase result = current.copyEmpty( copyFlags)
            for ( entry in propertyTree ) {
                Map<String,DslBase> items = current.selectAll( [entry.key])
                if ( items != null )
                    for ( item in items ) {
                        boolean leaf = entry.value == null
                        DslBase itemVal =  item.value
                        if ( itemVal instanceof DslModelItem && !entry.key.equals(item.key))
                            leaf = false

                        DslBase extracted = leaf ?
                                itemVal.copy(copyFlags):
                                extractTraverse(itemVal,
                                        item.key.startsWith('#')?propertyTree:entry.value,false, copyFlags )
                        result.setPath(item.key, extracted)
                    }
            }
            return result
        }



    }

    DslBase include(Collection<String> propertyList , DslCopyFlag... copyFlags){
      //  build()
        Map<String,Map> tree = propertyTree(propertyList, false)
        DslBase result = extractTraverse ( this, tree, false, copyFlags )
        return result
    }

    DslBase exclude(Collection<String> propertyList , DslCopyFlag... copyFlags){
      //  build()
        Map<String,Map> tree = propertyTree(propertyList,false)
        DslBase result = extractTraverse ( this, tree, true, copyFlags )
        return result

    }

    DslBase overrideInternal(Collection<String> propertyList, Consumer<? extends DslBase> closure){
    //    build()
        Map<String,Map> tree = propertyTree(propertyList,true)
        DslObject result = (DslObject)overrideTraverse(this, tree, closure, DslCopyFlag.All)
        return result
    }

    void addWritePermission(Collection<String> tokens, Collection<String> properties, List<DslNodePermission> arrayPermissions, boolean deny) {
        if (writePermissions == null)
            writePermissions = []
        writePermissions.add(new DslPermission(tokens: tokens, objectProperties: properties, nodePermissions: arrayPermissions, deny: deny))
    }

    void addReadPermission(Collection<String> tokens, Collection<String> properties, boolean deny) {
        if (readPermissions == null)
            readPermissions = []
        readPermissions.add(new DslPermission(tokens: tokens, objectProperties: properties, deny: deny))
    }

    static void toMapPredicates(Map map, String group, Map<String, Pair<DslFunction, Predicate<RuleContext>>> predicates) {
        if (predicates == null)
            return
        Map mapGroup = (Map) map.get(group)
        if (mapGroup == null) {
            mapGroup = [:]
            map.put(group, mapGroup)
        }
        for (entry in predicates) {
            mapGroup.put(entry.key, entry.value)
        }
    }

    static void toMapEntityPredicates(Map map, String group, Map<String, Pair<DslFunction, Predicate<EntityContext>>> predicates) {
        if (predicates == null)
            return
        Map mapGroup = (Map) map.get(group)
        if (mapGroup == null) {
            mapGroup = [:]
            map.put(group, mapGroup)
        }
        for (entry in predicates) {
            mapGroup.put(entry.key, entry.value)
        }
    }


    void clearPermissions() {
        writePermissions = null
        readPermissions = null
    }

}







