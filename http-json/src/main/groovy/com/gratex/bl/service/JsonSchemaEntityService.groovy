package com.gratex.bl.service

import com.fasterxml.jackson.databind.JsonNode
import com.gratex.bl.context.ReadContext
import com.gratex.bl.dsl.DslArray
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.interfaces.workflow.WorkflowEngine
import com.gratex.bl.interfaces.workflow.WorkflowInstance
import com.gratex.bl.object.MapExt
import com.gratex.bl.util.ModelUtils
import com.gratex.bl.util.PermissionEvaluator
import org.springframework.beans.factory.annotation.Autowired

import static com.gratex.bl.dsl.DslFactory.*
import com.gratex.bl.interfaces.http.JsonSchemaGenerator
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.service.*
import groovy.transform.CompileStatic
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse

/**
 * Base entity service working with json input that implements json schema lazy generation and validation
 * This service class should be used with standard json controllers implemented in this module
 */
@CompileStatic
class JsonSchemaEntityService extends JsonEntityService {
    @Autowired
    WorkflowEngine workflowEngine

    JsonSchemaEntityService(EntityRepository repository) {
        super(repository)
    }

    String applySubEntitySchemaName (String schemaName, CoreEntityOptions options ) {

        if ( subEntityProperty)
            schemaName += '.' + subEntityProperty
        return schemaName
    }
    /**
     * Override this method to provide custom schema name
     * Schema name should contain context of all properties that have impact on schema model
     * If schema model is dependent on current user rights e.g. role (or roles) membership then schema name must contain all current user roles.
     * If schema content is dependent on some property (or properties) from entity identified by entity id then
     * this method have to load entity by id and schema name must contains values of all those properties
     * @return schema unique context name without postfix .json. schema createJson type is also added by caller (some controller)
     */
    String schemaNameCreate() {
        modelCreateBean?modelCreateBean.beanName:repository.getName()
    }

    String schemaFullNameCreatePattern(String schemaName) {
        return 'createJson/' + schemaName + '.json'
    }

    @Override
    String schemaFullNameCreate(CreateOptions options) {
        schemaFullNameCreatePattern( applySubEntitySchemaName( options?.schemaName?:schemaNameCreate(), options ))
    }

    Object schemaCreate( CreateOptions options , HttpServletRequest req, HttpServletResponse res) {
        if (buildInfoETag.apply(req,res))
            return null

        DslObject model = options?.model?:modelCreate
        return getJsonSchema ( schemaFullNameCreate(options), JsonSchemaGenerator.SchemaType.create, name -> model )
    }

    Object schemaSwaggerCreate( CreateOptions options , HttpServletRequest req, HttpServletResponse res) {
        if (buildInfoETag.apply(req,res))
            return null

        DslObject model = options?.model?:modelCreate
        return getSwaggerJsonSchema ( schemaFullNameCreate(options), JsonSchemaGenerator.SchemaType.create, name -> model )
    }

    Map schemaCreate( String schemaName, def model )  {
        return (Map)getSchema ( schemaName, JsonSchemaGenerator.SchemaType.create, name -> (DslObject) model  )
    }

    @Override
    void validateInputJsonCreate(JsonNode input, String schemaName, def model) {
        schemaValidator.validate(schemaName, input,  name -> schemaCreate(name, model), true)
    }

    /**
     * Override this method to provide custom schema name
     * Schema name should contain context of all properties that have impact on schema model
     * If schema model is dependent on current user rights e.g. role (or roles) membership then schema name must contain all current user roles.
     * If schema content is dependent on some property (or properties) from entity identified by entity id then
     * this method have to load entity by id and schema name must contains values of all those properties
     * @return schema unique context name without postfix .json. schema createJson type is also added by caller (some controller)
     */
    String schemaNameUpdate() {
        return modelUpdateBean?modelUpdateBean.beanName:repository.getName()
    }

    String schemaFullNameUpdatePattern(String schemaName) {
        return 'updateJson/' + schemaName + '.json'
    }

    String schemaFullNameMultiPattern(String schemaName) {
        return 'multiJson/' + schemaName + '.json'
    }

    @Override
    void addMeta(ReadContext ctx) {
        if ( ctx.options.meta && ctx.model.updateInfo) {
            MapExt entity = ctx.valueMap
            MapExt meta = entity.makeMap('_meta')

            if ( entity.containsKey('workflow')) {
                workflowEngine.addMeta(ctx)
            } else {
                PermissionEvaluator evaluator = new PermissionEvaluator(permissionService, ctx, ctx.model.writePermissions, null).calculateAllow()
                Map result = evaluator.toMap()

                if (result != null)
                    meta.updateInfo = result
            }
        }

    }

    DslArray multiModel(UpdateOptions options) {

        DslObject createModel = from(options?.model?:modelCreate)
        DslObject updateModel = from (options?.model?:modelUpdate).schemaType(JsonSchemaGenerator.SchemaType.update)
        DslArray multi = array(
                oneOf([
                        object([
                                op: string().oneOfId(['update']).required(),
                                id: string().required(),
                                action: string(),
                                data : updateModel.required()
                        ]),
                        object([
                                op: string().oneOfId(['create']).required(),
                                data : createModel.required()
                        ]),
                        object([
                                op: string().oneOfId(['delete']).required(),
                                id: string().required(),
                        ])

                ]) )
    }


    @Override
    String schemaFullNameUpdate(UpdateOptions options) {
        schemaFullNameUpdatePattern(applySubEntitySchemaName(options?.schemaName?:schemaNameUpdate(),options))
    }

    @Override
    String schemaFullNameMulti(UpdateOptions options) {
        schemaFullNameMultiPattern(applySubEntitySchemaName(options?.schemaName?:schemaNameUpdate(),options))
    }

    Object schemaUpdate(UpdateOptions options, HttpServletRequest req, HttpServletResponse res) {
        if (buildInfoETag.apply(req,res))
            return null

        DslObject model = options?.model?:modelUpdate
        return getJsonSchema ( schemaFullNameUpdate(options), JsonSchemaGenerator.SchemaType.update, name -> model )
    }

    Object schemaMulti(UpdateOptions options, HttpServletRequest req, HttpServletResponse res) {
        if (buildInfoETag.apply(req,res))
            return null

        return getJsonSchema ( schemaFullNameMulti(options), JsonSchemaGenerator.SchemaType.create, name -> multiModel(options) )
    }

    Object swaggerSchemaUpdate(UpdateOptions options, HttpServletRequest req, HttpServletResponse res) {
        if (buildInfoETag.apply(req,res))
            return null

        DslObject model = options?.model?:modelUpdate
        return getSwaggerJsonSchema ( schemaFullNameUpdate(options), JsonSchemaGenerator.SchemaType.update, name -> model)
    }

    Object swaggerSchemaMulti(UpdateOptions options, HttpServletRequest req, HttpServletResponse res) {
        if (buildInfoETag.apply(req,res))
            return null

        return getSwaggerJsonSchema ( schemaFullNameMulti(options), JsonSchemaGenerator.SchemaType.create, name -> multiModel(options), options )
    }

    Map schemaUpdate(String schemaName, def model) {
        return (Map)getSchema ( schemaName, JsonSchemaGenerator.SchemaType.update,  name -> (DslObject)model )
    }

    void releaseServiceSchemas() {
        schemaValidator.releaseCache(schemaFullNameUpdatePattern(schemaNameUpdate()))
        schemaValidator.releaseCache(schemaFullNameCreatePattern(schemaNameCreate()))
        schemaValidator.releaseCache(schemaFullNameGetPattern(schemaNameGet()))
    }

    void releaseSchemaByName ( String schemaName ) {
        schemaValidator.releaseCache(schemaName)
    }

    @Override
    void validateInputJsonUpdate(JsonNode input,String schemaName, def model) {
        if ( input != null )
            schemaValidator.validate(schemaName, input, name -> schemaUpdate(name,model) , true)
    }


    /**
     * Override this method to provide custom schema name
     * Schema name should contain context of all properties that have impact on schema model
     * If schema model is dependent on current user rights e.g. role (or roles) membership then schema name must contain all current user roles.
     * If schema content is dependent on some property (or properties) from entity identified by entity id then
     * this method have to load entity by id and schema name must contains values of all those properties
     * @return schema unique context name without postfix .json. schema createJson type is also added by caller (some controller)
     */
    String schemaNameGet() {
        return modelGetBean?modelGetBean.beanName:repository.getName()
    }

    String schemaFullNameGetPattern(String schemaName) {
        return 'get/' + schemaName + '.json'
    }

    String schemaFullNameRqlPattern(String schemaName) {
        return 'rql/' + schemaName + '.json'
    }


    @Override
    String schemaFullNameGet(GetOptions options) {
        if ( options instanceof FindOptions)
            schemaFullNameRqlPattern(applySubEntitySchemaName(schemaNameGet(),options))
        else
            schemaFullNameGetPattern(applySubEntitySchemaName(schemaNameGet(),options))
    }

    Object schemaGet( GetOptions options, HttpServletRequest req, HttpServletResponse res ) {
        if (buildInfoETag.apply(req,res))
            return null

        DslObject model = options?.model?:modelGet
        return getJsonSchema ( schemaFullNameGet(options), JsonSchemaGenerator.SchemaType.get,  name -> model )
    }

    Object schemaSwaggerGet( GetOptions options, HttpServletRequest req, HttpServletResponse res ) {
        if (buildInfoETag.apply(req,res))
            return null

        DslObject model = options?.model?:modelGet
        return getSwaggerJsonSchema ( schemaFullNameGet(options), JsonSchemaGenerator.SchemaType.get,  name -> model )
    }

    Object schemaSwaggerRqlGet( GetOptions options, HttpServletRequest req, HttpServletResponse res ) {
        if (buildInfoETag.apply(req,res))
            return null

        DslObject model = options?.model?:modelGet
        return getSwaggerJsonSchema ( schemaFullNameGet(options), JsonSchemaGenerator.SchemaType.get,  name -> model, options )
    }

    Map schemaGet(String schemaName, def model) {
        return (Map)getSchema ( schemaName, JsonSchemaGenerator.SchemaType.get, name -> (DslObject)model )
    }

    @Override
    Object validateOutputJsonGet(def entity, String schemaName, def model) {
        if ( entity )
            schemaValidator.validate(schemaName, entity,  name -> schemaGet(name,model), false)
    }
    
}
