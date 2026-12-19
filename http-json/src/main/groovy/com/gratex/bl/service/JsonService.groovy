package com.gratex.bl.service

import com.fasterxml.jackson.databind.JsonNode
import com.gratex.bl.application.ApplicationEnvironment
import com.gratex.bl.context.ReadContext
import com.gratex.bl.dsl.DslModelItem
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.dsl.DslProperty
import com.gratex.bl.dsl.DslRuleType
import com.gratex.bl.dsl.DslWorkflowItem
import com.gratex.bl.etag.BuildInfoETag
import com.gratex.bl.exception.FrameworkException
import com.gratex.bl.exception.code.ValidationExceptions
import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.RuleContext
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.doc.DocumentationModuleInfo
import com.gratex.bl.interfaces.http.JsonSchemaGenerator
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.security.PermissionService
import com.gratex.bl.interfaces.service.CoreEntityOptions
import com.gratex.bl.interfaces.service.EntityService
import com.gratex.bl.interfaces.service.FindOptions
import com.gratex.bl.interfaces.service.GetOptions
import com.gratex.bl.json.JsonSchemaValidator
import com.gratex.bl.json.mapper.JsonGenericReadMapper
import com.gratex.bl.object.MapExt
import com.gratex.bl.object.SetModelMode
import com.gratex.bl.util.*
import groovy.transform.CompileStatic
import org.springframework.beans.factory.BeanNameAware
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.ApplicationContext
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter

import java.util.function.Consumer
import java.util.function.Function

/**
 * Base entity service working with json input
 * Most of the implementation logic is here but schema validation implementation is empty
 * This service class cannot be used with standard json controllers implemented in this module
 */
@CompileStatic
class JsonService implements DocumentationModuleInfo, BeanNameAware {

    //TODO: rename to something meaningful
    @Autowired
    BuildInfoETag buildInfoETag

    @Autowired
    ApplicationContext applicationContext

    List<String> modules

    @Autowired
    MappingJackson2HttpMessageConverter mappingJackson2HttpMessageConverter

    @Autowired
    JsonSchemaGenerator schemaGenerator

    @Autowired
    JsonSchemaValidator schemaValidator

    @Autowired
    PermissionService permissionService

    @Autowired
    ApplicationEnvironment applicationEnvironment

    String beanName

    static class EnumResolverContext {
        EnumResolverContext() {}

        ReadContext ctx
        EnumResolver resolver
        ObjectTraverse resolveReferences
    }

    JsonService() {
    }

    TransactionContext tctx() {
        applicationContext.getBean(TransactionContext.class)
    }

    DslObject model() {
        return null
    }

    Map parseMap ( String jsonString ) {
        return mappingJackson2HttpMessageConverter.objectMapper.readValue(jsonString, Map)
    }


    Map deserializeMap(JsonNode json, DslObject contextModel, TransactionContext ctx = null) {
        JsonUtils.deserializeMap(json,
                contextModel,
                ctx?:tctx(),
                mappingJackson2HttpMessageConverter.objectMapper)
    }

    /**
     * Deserializes entity from json using dtoModel
     * @param json input json
     * @param dtoModel metadata model for input data
     * @return
     */
    MapExt deserializeEntity(JsonNode json, DslObject contextModel, TransactionContext ctx = null) {
        try {
            JsonUtils.deserializeEntity(json,
                contextModel,
                ctx?:tctx(),
                mappingJackson2HttpMessageConverter.objectMapper)
        } catch (RuntimeException ex){
            throw new FrameworkException( ValidationExceptions.MODEL_VALIDATION_ERROR, ex)
        }
    }

    Map deserializePatch(JsonNode json, DslObject contextModel, TransactionContext ctx = null) {
        try {
            JsonUtils.deserializePatch(json,
                    contextModel,
                    ctx ?: tctx(),
                    mappingJackson2HttpMessageConverter.objectMapper)
        } catch (RuntimeException ex){
            throw new FrameworkException( ValidationExceptions.MODEL_VALIDATION_ERROR, ex)
        }
    }

    /**
     * Deserializes entity from json using dtoModel
     * @param json input json
     * @param dtoModel metadata model for input data
     * @return
     */
    MapExt deserializeEntity(Map map, DslObject dtoModel, SetModelMode mode, TransactionContext ctx ) {
        if (map instanceof MapExt)
            return map

        JsonGenericReadMapper genericMapper = new JsonGenericReadMapper()
        genericMapper.preserveNullValues(true)
        genericMapper.apply(ctx, map, dtoModel)

        MapExt ret = MapExt.create(dtoModel,map,  mode, null)
        return ret
    }

    /**
     * validate entity after get. can be overriden
     * e.g. schema validation can be implemented here
     *
     * @return original entity or json node converted from entity (schema validator for optimization reason converts entity to json and returns
     */
    def validateOutputJsonGet(def entity, String schemaName, def model) {
        return entity
    }

    EnumResolverContext createResolverContext(TransactionContext tctx, GetOptions options, EntityRepository repository) {
        EnumResolverContext resolverCtx = new EnumResolverContext()

        resolverCtx.resolver = new EnumResolver(applicationEnvironment.schemaEnumMode, tctx)

        resolverCtx.resolveReferences = new ObjectTraverse(options.model).removeNull(true).closure ((RuleContext rctx)-> {
            resolverCtx.resolver.resolveEnum(rctx)
        })

        resolverCtx.resolveReferences.removeByModel = options ? options.removeByModel : true
        resolverCtx.resolveReferences.rqlMode = resolverCtx.resolveReferences.removeByModel

        resolverCtx.ctx = new ReadContext(
                transactionContext: tctx,
                options: options,
                rootEntity: options.rootEntity,
                model: options.model?:repository?.model(),
                repository: repository,
                service : this instanceof EntityService ? (EntityService)this : null
        )
        return resolverCtx
    }

    void addMeta(ReadContext ctx) {
    }

    MapExt applyTransformation(EnumResolverContext ectx, Consumer<EntityContext> transform = null) {

        TransactionContext tctx = ectx.ctx.transactionContext

        applyReadClosures( ectx.ctx)

        addMeta(ectx.ctx)

        if (transform != null ) {
            //code in closure can do whatever. Clone cached entities in all cases to prevent data modification by enum e.g. resolver.
            Boolean oldFlag
            if ( tctx.transactionScope) {
                oldFlag = (Boolean)tctx.cloneCachedEntity
                tctx.cloneCachedEntity = true
            }
            transform.accept(ectx.ctx)
            if ( tctx.transactionScope)
                tctx.cloneCachedEntity = oldFlag
        }

        MapExt result = ectx.ctx.entity
        ectx.resolveReferences.apply(ectx.ctx, result)

        return result

    }

    Object getJsonSchema(String schemaName, JsonSchemaGenerator.SchemaType schemaType, Function<String, DslModelItem> model ) {
        Object schema = schemaValidator.get(schemaName)
        if ( schema )
            return schema

        Object jsonSchema = getSchema ( schemaName, schemaType, model)
        if ( jsonSchema == null)
            return null

        schemaValidator.add( schemaName ,
                schemaValidator.fromMap(jsonSchema  ))

        return schemaValidator.get(schemaName)
    }

    Object getSwaggerJsonSchema(String schemaName, JsonSchemaGenerator.SchemaType schemaType, Function<String, DslModelItem> model, CoreEntityOptions options = null ) {
        schemaName = 'swagger-' + schemaName
        Object schema = schemaValidator.get(schemaName)
        if (schema)
            return schema

        Object jsonSchema = getSwaggerSchema(schemaName, schemaType, model, options)
        if (jsonSchema == null)
            return null

        // if options instanceof FindOptions -> transform to rql template
        if ( options instanceof FindOptions) {
            Map jsonMap = (Map)jsonSchema
            def modelDataObject = [
                    'type'                : 'object',
                    'properties'          : jsonMap.get('properties'),
                    'required'            : jsonMap.required,
                    'additionalProperties': jsonMap.additionalProperties
            ]

            jsonSchema = [
                    $schema    : jsonMap.$schema,
                    description: jsonMap.description,

                    definitions: ['model': modelDataObject],
                    oneOf      : [
                            ['$ref': '#/definitions/model'],
                            [
                                    'type' : 'array',
                                    'items': ['$ref': '#/definitions/model']
                            ],
                            ['type': 'number']
                    ],

            ]
        }

        schemaValidator.add(schemaName,
                schemaValidator.fromMap(jsonSchema))

        return schemaValidator.get(schemaName)
    }

    Object getSchema (String schemaName, JsonSchemaGenerator.SchemaType schemaType, Function<String, DslModelItem> model ) {
        DslModelItem map = model.apply(schemaName)
        try {
            Object schema = schemaGenerator.toSchema(map, schemaType)
            return schema
        } catch ( Exception ex ) {
            throw new RuntimeException( "Error while generating schema name: $schemaName", ex)
        }
    }

    Object getSwaggerSchema (String schemaName, JsonSchemaGenerator.SchemaType schemaType, Function<String, DslModelItem> model, CoreEntityOptions options ) {
        DslModelItem map = model.apply(schemaName)
        try {
            Object schema = schemaGenerator.toSwaggerSchema(map, schemaType, options)
            return schema
        } catch ( Exception ex ) {
            throw new RuntimeException( "Error while generating schema name: $schemaName", ex)
        }
    }

    void applyReadClosures(EntityContext ctx) {
        DslObject contextModel = ctx.model
        ApplyRulesTraverse applyRules = new ApplyRulesTraverse(contextModel, ctx.repository, DslRuleType.readRule, false, null )
        applyRules.apply(ctx, (MapExt) ctx.entity)
    }

    void applyModelClosures(EntityContext ctx ) {

        ApplyRulesTraverse applyRules = new ApplyRulesTraverse(ctx.model, ctx.repository, DslRuleType.inputRule, false,
                (RuleContext rctx) -> {
                DslModelItem meta = rctx.meta
                //           RuleUtils.removeNonPersistentProperties(rctx)
           //     if (validateModelPropertiesOnInit())
                ValidationUtils.validateRequired(rctx, rctx.repository, true)
                //Do not validate unchanged values

                //validate enums only for value types
                if ( !MapUtils.isValueType(rctx.value) || FastUtils.equal(rctx.value, rctx.originalValue))
                    return

                if ( meta != null && meta.additionalPropertiesRef != null )
                    ValidationUtils.validateAdditionalPropertyEnum (rctx, meta.additionalPropertiesRef ,true)

                if ( meta instanceof DslProperty)
                    ValidationUtils.validateEnum(rctx, meta.ref, true)

        })

        ApplyRulesTraverse applyValidations = new ApplyRulesTraverse(ctx.model, ctx.repository, DslRuleType.inputValidation, false, null)
        MapExt data = ctx.entity

        // in case of custom merge scenario, validate against request and custom model.
/*        if ( ctx.options instanceof UpdateOptions ) {
            UpdateOptions updateOptions = (UpdateOptions)ctx.options
            if ( updateOptions.validateRequest )
                data = ctx.request
        }*/

        applyRules.apply(ctx, data)

        if ( ctx.original != null && ctx instanceof UpdateContext) {
            ApplyRulesTraverse applyDelete = new ApplyRulesTraverse(ctx.model, ctx.repository, DslRuleType.deleteRule, false, null)
            //switch entity and original temporarily
            ctx.entity = ctx.original
            ctx.original = data
            applyDelete.apply(ctx, ctx.entity)
            ctx.original = ctx.entity
            ctx.entity = data
        }

        applyValidations.apply(ctx, data)

    }

    void applyModelInitClosures(EntityContext ctx) {
        DslObject contextModel = ctx.model

        //add block for default values
        ApplyRulesTraverse applyRules = new ApplyRulesTraverse(contextModel, ctx.repository, DslRuleType.initRule, true,
                (RuleContext rctx) -> {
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
                            }
                        }
                    }
        })
        applyRules.apply(ctx, (MapExt) ctx.entity)
    }

    void applyModelDeleteClosures(EntityContext ctx) {
        DslObject contextModel = ctx.model

        ApplyRulesTraverse applyRules = new ApplyRulesTraverse(contextModel, ctx.repository, DslRuleType.deleteRule, false, null)
        applyRules.apply(ctx, (MapExt) ctx.entity)
    }

/*    boolean validateModelPropertiesOnInit() {
        return true
    }*/
}
