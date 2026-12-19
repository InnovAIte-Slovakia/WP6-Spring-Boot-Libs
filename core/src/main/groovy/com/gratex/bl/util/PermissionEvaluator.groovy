package com.gratex.bl.util

import com.gratex.bl.dsl.*
import com.gratex.bl.exception.FrameworkException
import com.gratex.bl.exception.code.ApplicationExceptions
import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.security.PermissionService
import com.gratex.bl.object.ListExt
import com.gratex.bl.object.MapExt
import com.gratex.bl.utils.Pair
import groovy.transform.CompileStatic

import java.util.function.Predicate

@CompileStatic
class PermissionEvaluator {

    PermissionService permissionService
    List<DslPermission> permissions
    Set<String> allow
    Set<String> deny
    Map< DslNodePermission, Set<String>> nodePaths

    Map<String, Map> denyTree
    Map<String, Map> allowTree

    Map< DslNodePermission, Map<String, Map>> nodeTree

    EntityContext ctx
    Map<String, Pair<DslFunction, Predicate<EntityContext>>> predicates

    PermissionEvaluator(PermissionService permissionService, EntityContext ctx , List<DslPermission> permissionList, DslWorkflow wf) {
        this.ctx = ctx
        if ( permissionList == null )
            return

        this.permissionService = permissionService
        this.permissions = permissionList
        predicates = wf != null? wf.predicates : ctx.model?.predicates
    }

    void evalRead() {
        if ( permissions == null)
            return
        build(false)
        removePermissionsProperties ()
    }

    void evalWrite() {
        if ( permissions == null)
            return
        build(false)
        evalPermissionsProperties()

    }


    PermissionEvaluator calculateAllow() {
        if ( permissions != null) {
            build(true)
            buildAllowComplement()
        } else {
            allow = new HashSet<>()
            allow.addAll(ctx.model.getEditableProperties())
            allowTree = ctx.model.propertyTree(allow,false)
        }

        return this
    }

    void buildAllowComplement() {
        if ( denyTree == null)
            return

        DslObject model = ctx.getModel()

        calculateComplement ( model, allowTree, denyTree )
        //model.treeToPaths ( denyContext.paths, allowMap , null)

    }

    void calculateComplement (DslModelItem modelItem, Map<String, Map> allowMap, Map<String, Map> denyMap ) {
        if (modelItem instanceof DslArray) {
            if (modelItem.items instanceof DslObject || modelItem.items instanceof DslOneOf)
                calculateComplement(modelItem.items, allowMap, denyMap)
        } else if (modelItem instanceof DslOneOf) {
            for (type in modelItem.types)
                calculateComplement(type, allowMap, denyMap)
        } else if (modelItem instanceof DslObject) {
            if ( allowMap.isEmpty()) {
                for (prop in modelItem.getEditableProperties())
                    allowMap.put(prop, null)
            }
            for (denyEntry in denyMap) {
                if (denyEntry.value == null)
                    allowMap.remove(denyEntry.key)
                else {
                    DslModelItem innerItem = modelItem.path(denyEntry.key)
                    Map innerAllow = allowMap.get(denyEntry.key)
                    if (innerAllow == null) {
                        innerAllow = [:]
                        allowMap.put(denyEntry.key, innerAllow)
                    }
                    calculateComplement(innerItem, innerAllow, denyEntry.value)
                }
            }

        }

    }

    Set<String> toPaths(Map<String,Map> tree, List<String> path) {
        Set<String> result = new HashSet<>()
        for ( entry in tree ) {
            path.add(entry.key)
            if (entry.value == null)
                result.add(path.join('.'))
            else
                result.addAll( toPaths(entry.value, path))
            path.removeLast()
        }
        return result
    }

    Map toMap() {
        Map result = [:]
        result.put('allow', toPaths(allowTree, []))
        if ( nodeTree != null )
            for ( entry in nodeTree)
                result.put(entry.key,  toPaths(entry.value, []))

//        if ( deny != null) {
//            if ( deny.paths != null )
//                result.deny = deny.paths
//            if ( deny.nodePaths != null ) {
//                Map denyMap = [:]
//                result.denyNode = denyMap
//                for ( entry in deny.nodePaths )
//                    denyMap[entry.key.toString()] = entry.value
//            }
//
//        }
        return result
    }

    PermissionEvaluator build (boolean complement) {

        for ( permission in permissions) {
            if ( permission.nodePermissions != null ) {
                buildNodePermission(permission)
            } else {
                if (permission.deny) {
                    buildDenyPermission(permission)
                } else {
                    buildAllowPermission(permission)
                }
            }
        }

        if ( nodePaths != null ) {
            for ( entry in nodePaths )
                optimizePaths(entry.value)
        }

        if ( allow != null ) {
            optimizePaths(allow)
        }

        if ( deny != null ) {
            optimizePaths(deny)
        }

        subtractDenyPaths()

        denyTree = deny!=null?ctx.model.propertyTree(deny,false):null
        allowTree = allow!=null?
                ctx.model.propertyTree(allow,false):
                null

        if ( complement && allowTree == null)
            allowTree = [:]

        if ( nodePaths != null) {
            nodeTree = [:]
            for (entry in nodePaths)
                nodeTree.put(entry.key, ctx.model.propertyTree(entry.value, false))
        }
        return this
    }


    void optimizePaths(Set<String> paths) {
        if ( paths == null)
            return

        Set<String> optimized = paths.findAll( item -> {
            List<String> list = StringUtils.split(item,'.')
            for ( int i = 1 ; i < list.size() ; i++ ) {
                String subPath = list.subList(0,i).join('.')
                if ( paths.contains(subPath) )
                    return false
            }

            return true

        } )
        paths.clear()
        paths.addAll(optimized)
    }

    void subtractDenyPaths() {
        if ( deny != null && allow != null ) {
            for ( denyPath in deny ) {
                allow.removeAll( allowPath -> allowPath.startsWith(denyPath))
            }
        }
    }

    boolean fastStartsWith ( Map<String,Map> current, List<String> path , boolean denyMode ) {

        for ( item in path) {
            if ( current.containsKey(item)) {
                current = current.get(item)
                if ( current == null)
                    return true
            } else
                return false
        }
        return denyMode
    }

    boolean fastExclude ( List<String> path ) {

        if ( allowTree != null ) {
            if ( !fastStartsWith( allowTree, path ,false))
                return false
        }

        if ( denyTree != null ) {
            if ( fastStartsWith( denyTree, path, true ))
                return false
        }

        if ( nodeTree != null ) {
           for ( item in nodeTree.values() ) {
               if ( fastStartsWith( item, path, true ))
                   return false
           }
        }

        return true
    }

    void evalPermissionsProperties() {
        evalPropertiesRecursive ( ctx.model, ctx.entity , ctx.original, [] )
    }

    boolean evalPropertiesRecursive( DslObject model, MapExt entity, MapExt original, List<String> path) {
        boolean changeAny = false
        Set<String> editableProps = model?model.getEditableProperties():null
        for (entry in entity) {
            if ( editableProps != null && !editableProps.contains(entry.key))
                continue
            path.add((String) entry.key)

            if ( fastExclude( path ))
                continue
            boolean change = false
            Set<DslNodePermission> nodeChange = new HashSet<>()

            Object entityVal = entry.value
            Object originalVal = original == null ? null : original.get(entry.key)
            if (entityVal == null && originalVal == null)
                continue
            //recursive call

            if (entityVal instanceof MapExt) {

                boolean innerChange = evalPropertiesRecursive(model.pathOneOf(entry.key, entityVal),entityVal, (MapExt) originalVal, path)
                if ( originalVal == null) {
                    nodeChange.add(DslNodePermission.create)
                } else if ( innerChange )
                    nodeChange.add(DslNodePermission.update)

            } else if (entityVal instanceof ListExt) {
                if ( originalVal) {
                    for (item in entityVal) {
                        MapExt entityItem = (MapExt) item
                        MapExt originalItem = ((ListExt)originalVal).lookupId(entityItem.getItemId())
                        boolean innerChange = evalPropertiesRecursive(model.pathOneOf(entry.key, entityItem), entityItem, originalItem, path)

                        if ( originalVal == null) {
                            nodeChange.add(DslNodePermission.create)
                        } else if ( innerChange )
                            nodeChange.add(DslNodePermission.update)

                    }
                } else {
                    if ( !entityVal.isEmpty())
                        nodeChange.add(DslNodePermission.create)
                }
            } else {
                if (!FastUtils.equal(entityVal, originalVal))
                    change = true
            }

            if ( !nodeChange.isEmpty() ) {
                change = true
                checkNodePermission( path, nodeChange)
            }

            if ( change )
                checkPropertyPermission( path )

            path.removeLast()
        }

        if ( original ) {
            for (entry in original) {
                if ( entity.containsKey(entry.key))
                    continue

                path.add((String) entry.key)

                if (fastExclude(path))
                    continue

                boolean change = false
                Set<DslNodePermission> nodeChange = new HashSet<>()

                Object originalVal = entry.value

                //recursive call
                if (originalVal instanceof Map) {
                    nodeChange.add(DslNodePermission.delete)
                } else if (originalVal instanceof ListExt) {
                    if ( !originalVal.isEmpty())
                            nodeChange.add(DslNodePermission.delete)
                } else {
                    change = true
                }

                if (!nodeChange.isEmpty()) {
                    change = true
                    checkNodePermission(path, nodeChange)
                }

                if (change)
                    checkPropertyPermission(path)

                path.removeLast()
            }
        }

        return changeAny
    }


    void checkNodePermission( List<String> path, Set<DslNodePermission> type) {

        if ( nodeTree == null)
            return

        for( entry in nodeTree) {
            if ( !type.contains(entry.key))
                continue

            //special exact match of array path.
            Map<String, Map> tree = entry.value
            boolean contains = true
            for ( item in path){
                if ( tree == null || !tree.containsKey(item)) {
                    contains = false
                    break
                }
                tree = tree.get(item)

            }

            if ( contains && tree == null)
                reportAccessDenied(path, type.toString() )
        }

    }

    void checkPropertyPermission( List<String> path) {

        if ( allowTree != null) {
            if ( !fastStartsWith( allowTree, path , false))
                reportAccessDenied ( path, 'deny')
        }
        if ( denyTree != null) {
            if ( fastStartsWith( denyTree, path, true ))
                reportAccessDenied ( path, 'deny')
        }
    }

    void reportAccessDenied ( List<String>  path, String type) {
        throw new FrameworkException(ApplicationExceptions.INSUFFICIENT_PRIVILEGES,[
                                    repository: ctx.repository.beanName,
                                    entityId  : ctx.repository.entityId((MapExt) ctx.entity),
                                    permission: type,
                                    path  : path.join('.')

                            ], null, path)
    }


    void removePermissionsProperties() {
        removePermissionsProperties ( true, allowTree, ctx.entityMap , [] )
        removePermissionsProperties ( false, denyTree, ctx.entityMap , [] )
    }

    boolean removePermissionsProperties( boolean allowOp, Map<String,Map> tree, MapExt entity, List<String> path) {

        entity.removeAll ( entry -> {
            if ( allowOp ) {
                return !tree.containsKey(entry.key)
            } else {
                return tree.containsKey(entry.key) && tree.get(entry.key) == null
            }
        })

        //go recursive for all inner properties
        for ( entry in tree ) {
            if ( entry.value != null ) {
                Object propVal = entity.get(entry.key)
                path.add(entry.key)
                if ( propVal instanceof MapExt) {
                    removePermissionsProperties( allowOp, entry.value, propVal, path)
                } else if ( propVal instanceof ListExt ) {
                    for ( item in propVal )
                        removePermissionsProperties( allowOp, entry.value,(MapExt) item, path)
                }

                path.removeLast()
            }
        }

    }

    boolean evalPredicate(String token) {
        Boolean permissionResult = ctx.transactionContext.getPermissionResult(token)
        if ( permissionResult != null )
            return permissionResult
        Pair<DslFunction, Predicate<EntityContext>> pair = predicates.get(token)
        Assert.notNull(pair)?.message("Predicate $token not found")
        permissionResult = pair.right().test(ctx)
        ctx.transactionContext.putPermissionResult(token, permissionResult)
        return permissionResult

    }

    boolean hasPermission( DslPermission permission) {
        if (permission.objectProperties == null || permission.tokens == null)
            return false

        // if token is in predicate list, eval it as predicate, otherwise it is static token
        Collection<String> staticTokens = permission.tokens
        Set<String> predicateTokens = new HashSet<>()
        boolean result = false
        if ( this.predicates != null) {
            staticTokens = []

            for (token in permission.tokens) {
                if (predicates.containsKey(token)) {
                    predicateTokens.add(token)
                } else
                    staticTokens.add(token)
            }
        }

        result = result || permissionService.hasPrivilege(ctx, staticTokens)

        if ( !result ) {
            for ( token in predicateTokens) {
                if ( evalPredicate(token)) {
                    result = true
                    break
                }
            }
        }

        return result
    }



    void buildNodePermission( DslPermission permission) {
        if ( !hasPermission(permission))
            return

        List<DslNodePermission> nodePermissions

        if (permission.deny) {
            nodePermissions = permission.nodePermissions
        } else
            return //allow permissions on arrays were disabled (make no sense)

        if (nodePaths == null)
            nodePaths = [:]

        for (nodePermission in nodePermissions) {
            Set<String> paths = nodePaths.get(nodePermission)
            if (paths == null) {
                paths = new HashSet<>()
                nodePaths.put(nodePermission, paths)
            }
            paths.addAll(permission.objectProperties)
        }

    }

    void buildDenyPermission(DslPermission permission) {

        if ( hasPermission(permission) ) {
            if ( deny == null)
                deny = new HashSet<>()

            if ( permission.objectProperties.contains('*'))
                deny.addAll(ctx.model.getEditableProperties())
            else
                deny.addAll(permission.objectProperties)
        } //else no op
    }

    void buildAllowPermission(DslPermission permission) {
        if ( allow == null)
            allow = new HashSet<>()
        if ( hasPermission(permission) ) {
            if ( permission.objectProperties.contains('*'))
                allow.addAll(ctx.model.getEditableProperties())
            else
                allow.addAll(permission.objectProperties)
        } //else no property is allowed as a default because allow is initialized as empty

    }

}
