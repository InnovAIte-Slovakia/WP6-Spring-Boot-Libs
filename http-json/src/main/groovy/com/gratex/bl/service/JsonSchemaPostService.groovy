package com.gratex.bl.service

import com.fasterxml.jackson.databind.JsonNode
import com.gratex.bl.context.ReadContext
import com.gratex.bl.dsl.DslFactory
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.exception.FrameworkException
import com.gratex.bl.exception.code.ApplicationExceptions
import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.http.JsonSchemaGenerator
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.service.GetOptions
import com.gratex.bl.interfaces.service.PostOptions
import com.gratex.bl.model.SecurityModel
import com.gratex.bl.object.MapExt
import com.gratex.bl.util.PermissionEvaluator
import groovy.transform.CompileStatic
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.web.util.UriComponents
import org.springframework.web.util.UriComponentsBuilder

/**
 * Base entity service that supports collection of calculation methods
 * Most of the implementation logic is here but schema validation implementation is empty
 * This service class cannot be used with standard json controllers implemented in this module
 */
@CompileStatic
class JsonSchemaPostService extends JsonService {
    Map < String, PostOptions > postMethods


    String schemaFullNameRequest(String methodName) {
        return 'calculation-request/' + this.class.name + '/' + methodName + '.json'
    }

    String schemaFullNameResponse(String methodName) {
        return 'calculation-response/' + this.class.name + '/' + methodName + '.json'
    }

    Map schemaRequest( String methodName) {
        return (Map)getSchema ( schemaFullNameRequest(methodName), JsonSchemaGenerator.SchemaType.create,
                { String name -> modelRequest(methodName)} )
    }

    Map schemaResponse( String methodName) {
        return (Map)getSchema ( schemaFullNameResponse(methodName), JsonSchemaGenerator.SchemaType.get,
                { String name -> modelResponse(methodName)} )
    }

    Object jsonSchemaRequest(String methodName, HttpServletRequest req, HttpServletResponse res) {
        if (buildInfoETag.apply(req,res))
            return null

        return getJsonSchema ( schemaFullNameRequest(methodName), JsonSchemaGenerator.SchemaType.create,
                { String name -> modelRequest(methodName)} )
    }

    def jsonSchemaSwaggerRequest(String methodName, HttpServletRequest req, HttpServletResponse res) {
        if (buildInfoETag.apply(req,res))
            return null

        return getSwaggerJsonSchema ( schemaFullNameRequest(methodName), JsonSchemaGenerator.SchemaType.create,
                { String name -> modelRequest(methodName)} )
    }

    def jsonSchemaResponse(String methodName, HttpServletRequest req, HttpServletResponse res) {
        if (buildInfoETag.apply(req,res))
            return null

        return getJsonSchema ( schemaFullNameResponse(methodName), JsonSchemaGenerator.SchemaType.get,
                { String name -> modelResponse(methodName)} )
    }

    def jsonSchemaSwaggerResponse(String methodName, HttpServletRequest req, HttpServletResponse res) {
        if (buildInfoETag.apply(req,res))
            return null

        return getSwaggerJsonSchema ( schemaFullNameResponse(methodName), JsonSchemaGenerator.SchemaType.get,
                { String name -> modelResponse(methodName)} )
    }

    DslObject modelRequest(String methodName ) {
        postMethods[methodName].request
    }

    DslObject modelResponse( String methodName ) {
        postMethods[methodName].response
    }

    void validateRequestJson(def input, String methodName) {
        schemaValidator.validate(schemaFullNameRequest(methodName), input, { schemaRequest(methodName) }, true)
    }

    PostOptions getModelsByName (String methodName) {

        PostOptions models = postMethods.get(methodName)
        if (models == null)
            throw new FrameworkException(ApplicationExceptions.RESOURCE_NOT_FOUND,null, methodName)

        if (models.permissions) {
            permissionService.hasPrivilege(models.permissions[SecurityModel.PermissionType.execute.toString()])
        }
        return models

    }

    Object executeJson( JsonNode json, String methodName, String parentId = null, String rootEntityId = null) {
        PostOptions models = getModelsByName(methodName)
        TransactionContext transactionContext = tctx()
        MapExt input
        if (models.request != null) {
            validateRequestJson(json, methodName)
            input = deserializeEntity(json, models.request, transactionContext)
        } else {
            input = DslFactory.emptyMap() //avoid NPE
        }
        return executeInternal (input, models, transactionContext, parentId, rootEntityId )
    }

    Object execute ( MapExt input, String methodName, String parentId = null, String subEntityId = null) {
        PostOptions models = getModelsByName(methodName)
        TransactionContext transactionContext = tctx()
        return executeInternal (input, models, transactionContext, parentId, subEntityId )

    }

    MapExt applyOneEntity ( Map map, EnumResolverContext resolverCtx , PostOptions models, GetOptions options) {
        MapExt result = applyTransformation(resolverCtx, (EntityContext tx) -> {
            ReadContext ctx = (ReadContext) tx

            if (models.response != null) {
                ctx.model = models.response
                options.model = models.response
                ctx.entity.setModelRemove(models.response)
                if (map instanceof MapExt)
                    ctx.entity = map
                else if (map != null) {
                    ctx.entity = MapExt.create(models.response, map)
                }
            } else
                ctx.entity = null
        })
        return result
    }

    Object executeInternal(MapExt input, PostOptions models, TransactionContext transactionContext, String parentId, String rootEntityId ) {
        GetOptions options = new GetOptions()
        options.parentId = parentId
        options.rootEntityId = rootEntityId
        EntityRepository repo = getRepository()
        if ( rootEntityId != null && repo != null ) {
            options.rootEntity = repo.getByEntityId(rootEntityId)
            if ( options.rootEntity == null)
                throw new FrameworkException(ApplicationExceptions.RESOURCE_NOT_FOUND,null, rootEntityId)
        }

        options.model = models.request
        EnumResolverContext resolverCtx = createResolverContext(transactionContext, options, repo)
        //   evalPermissionRead(options.model)

        ReadContext readCtx = resolverCtx.ctx
        readCtx.entity = input
        readCtx.model = models.request

        new PermissionEvaluator(permissionService, readCtx, readCtx.model?.writePermissions, null ).evalWrite()

        applyModelClosures(resolverCtx.ctx)

        new PermissionEvaluator(permissionService, readCtx, readCtx.model?.readPermissions, null ).evalRead()

        Object result = models.closure.apply(resolverCtx.ctx)
        readCtx.throwIfErrors ()
        if ( result instanceof Map) {
            MapExt out = applyOneEntity(result, resolverCtx, models, options)
            resolverCtx.resolver.apply()
            return out
        } else if ( result instanceof List) {
            List list = ( List)result
            List<MapExt> out = []
            for ( item in list ) {
                Map map = (Map)item
                out << applyOneEntity(map, resolverCtx, models, options)
            }
            resolverCtx.resolver.apply()
            return out
        }

    }

    void setLocation( EntityContext ctx, String location){
        String contextPath = ctx.transactionContext.httpContext.request().getContextPath()
        UriComponents uri =  UriComponentsBuilder.fromPath(contextPath).path(location).build()

        ctx.transactionContext.httpContext.response().addHeader('Location', uri.toString() )
    }

    EntityRepository getRepository() {
        return null
    }


}
