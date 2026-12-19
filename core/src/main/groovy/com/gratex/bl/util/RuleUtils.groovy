// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.util

import com.gratex.bl.dsl.DslFunction
import com.gratex.bl.dsl.DslModelItem
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.dsl.DslProperty
import com.gratex.bl.interfaces.RuleContext
import com.gratex.bl.interfaces.RuleResult
import com.gratex.bl.object.MapExt
import com.gratex.bl.utils.Pair
import groovy.transform.CompileStatic

//import com.gratex.opentracing.TracerX

import java.util.function.Consumer
import java.util.function.Function
import java.util.function.Predicate
import java.util.regex.Pattern

@CompileStatic
class RuleUtils {

    static Pattern arrayPath = ~/\[\d+]/
    static String replaceArrays(String path) {
        path.replaceAll(arrayPath, "[*]")
    }

    private static boolean applyPredicate(Predicate<RuleContext> predicate, String name, RuleContext context, Function logger) {
        boolean result = predicate.test(context)
        //boolean result = TracerX.get('rules').with(spanName(context,name),span-> predicate.test(context))
        if (logger != null) {
            context.ruleResult = new RuleResult(name: name, value: result)
            logger.apply(context)
        }
        result
    }

    static String applyPredicates(RuleContext context, Map<String, Pair< DslFunction, Predicate<RuleContext>>> predicates, Function logger = null) {
        if ( predicates == null )
            return null

        for ( entry in predicates) {
            String ruleName = (String) entry.key
            Pair< DslFunction, Predicate<RuleContext>> pair =  entry.value
            if ( !applyPredicate(pair.right(), ruleName, context, logger))
                return ruleName
        }

        return null
    }
/*

    static boolean hasPermissions (CoreExecutionContext context, Iterable<String> tokens, PermissionService permissionService, Function logger = null ) {
        if (!permissionService.hasPrivilege(context, tokens)) {
            if (logger)
                logger.apply(context)
            return false
        }
        return true
    }

    static void applyPermissions (CoreExecutionContext context, Iterable<String> tokens, PermissionService permissionService, Function logger = null ) {

        if ( !permissionService.hasPrivilege(context, tokens)) {
            Map hints = ['tokens': (Object)tokens]
            if ( context.errors ) {
                hints.reasons = context.errors
                if ( logger )
                    logger.apply ( context)
            }

            throw new FrameworkException(ApplicationExceptions.INSUFFICIENT_PRIVILEGES, hints)
        }
    }
*/

    static void applyRules (RuleContext context, Map<String, Pair<DslFunction, Consumer<RuleContext>>> ruleMap ) {
        for (entry in ruleMap) {
            Pair<DslFunction, Consumer<RuleContext>> pair =  entry.value
            pair.right().accept(context)
        }
    }

    static void applySaveRulesProperties(RuleContext rctx) {
        Object value = rctx.value
        DslModelItem meta = rctx.meta
        if ( value instanceof MapExt && meta instanceof DslObject) {
            //remove non persistent properties before save
            Map<String,DslModelItem> props = meta.asObject().objectProperties
            if ( props != null ) {
                MapExt valueMap = (MapExt)value

                for ( entry in props ) {
                    DslModelItem prop = entry.value
                    if ( prop instanceof DslProperty && prop.defaultValue != null && valueMap.get(entry.key) == null )
                        valueMap.put(entry.key,prop.defaultValue)
                    if ( !prop.persistent )
                        valueMap.remove(entry.key)
                }
            }
        }
    }
/*
    static protected getByEntityId(EntityRepository repo, String val, DslReference ref) {
        repo.findByEntityId(val).trackChanges(true).validityFilter(!ref.allowDeleted).first()
    }

    static MapExt getRefEntity(DslProperty meta, String val, String path, TransactionContext ctx) {
        if ( meta == null )
            return null

         if ( meta.ref != null ) {
             DslReference ref = meta.ref
             ListExt<MapExt>data = ref.data
             MapExt resultEntity = null

            if (ref.repository != null ) {
                EntityRepository repo = ref.repository

                DslObject repoModel = repo.model()
                if (ref.selectEntityId != null) {
                    Map selectMap = (Map) selectRules
                    def baseEntity
                    if ( repo instanceof EntityVersionedRepository ) {
                        baseEntity = repo.findEntityByGroupId (val, ctx.transactionDate)
                    }
                    def entityId = selectMap.entityId
                    if (entityId != null) {

                        if (baseEntity == null)
                            return null

                        def pathDef = selectMap.path

                        if ( pathDef == null ) {
                            resultEntity = baseEntity
                        } else {
                            Assert.isTrue(pathDef instanceof String)?.message("Select path in ref.select.path must be of type String, path: $path")
                            String selectPath = (String) pathDef

                            def pathModel = ModelUtils.selectType(repoModel, selectPath)
                            Assert.isTrue(pathModel instanceof Map)?.message("Model is not type Map for ref.select.path , path: $path")

                            Map pathModelMap = (Map) pathModel


                            def pathEntity = MapUtils.get((Map) baseEntity, selectPath)
                            if (pathEntity instanceof Map) {
                                resultEntity = ((Map) pathEntity).get(val)
                            } else if (pathEntity instanceof Collection) {
                                def resultModel = pathModelMap
                                Assert.notNull(resultModel)?.message("Model does not contain items for ref.select.path , path: $path")

                                resultEntity = MapUtils.findByItemId(val, (Collection) pathEntity, resultModel)
                            }
                        }
                    }

                    if ( resultEntity == null)
                        return null

                    return resultEntity

                } else {
                    //internally uses cache if it is cached
                    resultEntity = getByEntityId(repo,val,ref)
                    if ( resultEntity == null)
                        return null

                    return resultEntity
                }

            } else if ( data ) {
                return data.find { def row ->
                    Map map = (Map) row
                    return map.code == val
                }
            }

        }
        return null

    }*/

}
