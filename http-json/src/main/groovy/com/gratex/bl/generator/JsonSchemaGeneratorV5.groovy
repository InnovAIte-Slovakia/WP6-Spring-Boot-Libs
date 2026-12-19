//package com.gratex.bl.generator
//
//import com.gratex.bl.context.CoreRuleContext
//import com.gratex.bl.dsl.DslModelItem
//import com.gratex.bl.dsl.DslObject
//import com.gratex.bl.dsl.DslOneOf
//import com.gratex.bl.dsl.DslProperty
//import com.gratex.bl.interfaces.http.JsonSchemaGenerator
//import com.gratex.bl.interfaces.service.CoreEntityOptions
//import com.gratex.bl.interfaces.service.GetOptions
//import com.gratex.bl.interfaces.service.UpdateOptions
//import groovy.transform.CompileStatic
//import org.springframework.stereotype.Component
//
//
//@Component
//@CompileStatic
//class JsonSchemaGeneratorV5 extends JsonSchemaGeneratorBase {
//
//    @Override
//    protected Map transformInt ( Map jsonSchemaType, DslProperty prop, String propName, Map resolve, JsonSchemaGenerator.SchemaType schemaType, CoreRuleContext rctx) {
//        super.transformInt ( jsonSchemaType, prop,propName, resolve, schemaType, rctx) <<
//                transformMinMaxV6 (prop, Integer.MIN_VALUE, Integer.MAX_VALUE )
//    }
//
//    @Override
//    protected Map transformLong ( Map jsonSchemaType, DslProperty prop, String propName, Map resolve, JsonSchemaGenerator.SchemaType schemaType,  CoreRuleContext rctx) {
//        super.transformLong ( jsonSchemaType, prop,propName, resolve, schemaType, rctx) <<
//                transformMinMaxV6 (prop, Long.MIN_VALUE, Long.MAX_VALUE )
//    }
//
//    @Override
//    protected Map transformCurrency ( Map jsonSchemaType, DslProperty prop, JsonSchemaGenerator.SchemaType schemaType) {
//        super.transformCurrency(jsonSchemaType, prop, schemaType) <<
//                transformMinMaxV5(prop) <<
//                transformPrecisionV4(prop, CURRENCY_PRECISION)
//    }
//
//    @Override
//    protected Map transformDecimal ( Map jsonSchemaType, DslProperty prop, JsonSchemaGenerator.SchemaType schemaType) {
//        super.transformDecimal( jsonSchemaType, prop,schemaType) <<
//                transformMinMaxV5 ( prop ) <<
//                transformPrecisionV4( prop , DECIMAL_PRECISION)
//
//    }
//
//    @Override
//    protected Map transformDouble ( Map jsonSchemaType, DslProperty prop, JsonSchemaGenerator.SchemaType schemaType) {
//        super.transformDouble(jsonSchemaType, prop, schemaType) <<
//                transformMinMaxV5(prop) <<
//                transformPrecisionV4(prop, DECIMAL_PRECISION)
//    }
//
//    @Override
//    protected Map transformDateTime (Map jsonSchemaType, DslProperty prop, JsonSchemaGenerator.SchemaType schemaType) {
//        jsonSchemaType << transformJsonType([
//                type  : transformSchemaType("string", schemaType, (Boolean)jsonSchemaType.required),
//                format: "local-date-time"
//        ])
//    }
//
//    @Override
//    protected Map transformObject ( Map jsonSchemaType, DslObject prop, String propName, Map resolve, JsonSchemaGenerator.SchemaType schemaType,  boolean forceSchemaType, CoreRuleContext rctx) {
//        super.transformObject ( jsonSchemaType, prop, propName, resolve, schemaType, forceSchemaType, rctx)
//        // extract required properties to array
//        return transformObjectRequired (jsonSchemaType, schemaType, prop)
//    }
//
//    @Override
//    protected Map transformObjectRequired(Map jsonSchemaType, JsonSchemaGenerator.SchemaType schemaType, DslObject dslObject) {
//        jsonSchemaType.required = ((Map<String,Map>)jsonSchemaType.get('properties')).findResults (
//                (k, v) -> {
//                    if ( v.required instanceof Boolean)
//                        v.remove('required')
//                    return isRequiredProperty(schemaType,dslObject,k)? k : null
//                })
//
//        if(jsonSchemaType.required != null && ((List) jsonSchemaType.required).isEmpty())
//            jsonSchemaType.remove("required")
//
//        jsonSchemaType
//    }
//
//    @Override
//    protected Map transformList ( Map jsonSchemaType, DslOneOf prop, String propName, Map resolve, JsonSchemaGenerator.SchemaType schemaType,  boolean forceSchemaType,CoreRuleContext rctx) {
//        jsonSchemaType << [ oneOf : prop.types.collect {
//            transformed(it, propName, resolve, schemaType,forceSchemaType, rctx)
//        }
//        ]
//    }
//
//
//    @Override
//    protected Map transformItems (DslModelItem items, JsonSchemaGenerator.SchemaType schemaType,  boolean forceSchemaType,Map children) {
//        if ( items instanceof DslProperty ) {
//            children.remove('required')
//        }
//
//        return super.transformItems(items,schemaType, forceSchemaType,children)
//    }
//
//
//    @Override
//    protected Map transformChoice (List items , boolean anyOf ) {
//        if ( items.contains('null')) {
//            items.remove('null')
//            items.each { item ->
//                Map inner = (Map) item
//                def propertyType = inner.type
//                if (propertyType instanceof List) {
//                    if ( !propertyType.contains('null'))
//                        propertyType.add("null")
//                } else
//                    inner.type = [propertyType, "null"]
//            }
//            if ( items.size() == 1)
//                return (Map)items.first()
//        }
//
//        return [(anyOf?'anyOf':'oneOf'):items]
//    }
//
//
//    Map toSchema(DslObject entityModel, JsonSchemaGenerator.SchemaType schemaType, CoreEntityOptions options = null) {
//        def schema = [
//                "\$schema": "http://json-schema.org/draft-05/schema"
//        ]
//
//        if(options) {
//            if(options instanceof GetOptions) {
//                ((Map) schema) << [type : "array", items : transformRoot( entityModel, [:], schemaType)]
//            }
//
//            if(options instanceof UpdateOptions) {
//                ((Map) schema) << [
//                        type : "array",
//                        items : [
//                                oneOf : [
//                                        [
//                                                //create
//                                                type: 'object',
//                                                properties : [
//                                                    op : [type : 'string'],
//                                                    data : transformRoot(entityModel, [:], JsonSchemaGenerator.SchemaType.create)
//                                                ]
//                                        ],
//                                        [
//                                                //update
//                                                type: 'object',
//                                                properties : [
//                                                    op : [type : 'string'],
//                                                    id : [type : 'string'],
//                                                    data : transformRoot(entityModel, [:], JsonSchemaGenerator.SchemaType.update)
//                                                ]
//                                        ],
//                                        [
//                                                //delete
//                                                type: 'object',
//                                                properties : [
//                                                    op : [type : 'string'],
//                                                    id : [type : 'string']
//                                                ]
//                                        ]
//                                ]
//                        ]
//                ]
//            }
//        } else {
//            transformRoot( entityModel, schema, schemaType)
//        }
//
//        schema
//
//    }
//
///*
//    @Override
//    protected Map transformJsonType(Map jsonSchemaType ) {
//        Object types = jsonSchemaType.get('type')
//        if ( types instanceof List && types.contains('null')) {
//            types.remove('null')
//            jsonSchemaType.nullable = true
//            jsonSchemaType.type = types.first()
//        }
//
//        return jsonSchemaType
//    }
//
//*/
//
///*
//    @Override
//    protected transformSchemaType(Object propertyType, JsonSchemaGenerator.SchemaType schemaType, boolean required) {
//
//        if (schemaType == JsonSchemaGenerator.SchemaType.get) {
//            return propertyType
//        }
//
//        return propertyType
//    }
//
//
//
//    @Override
//    protected void resolveEnumUnderscore(DslProperty prop, String propName, Map res, CoreRuleContext rctx) {
//        super.resolveEnumUnderscore(prop, propName, res, rctx)
//        res.each{if(((Map) it.value).type == "array" && ((Map) it.value).items instanceof List) {((Map) it.value).items = ((List) ((Map) it.value).items)[0]}}
//    }
//
//    @Override
//    protected Map resolveEnum(DslProperty prop, String propName, Map resolve, CoreRuleContext rctx, Map jsonSchemaType, JsonSchemaGenerator.SchemaType schemaType) {
//        super.resolveEnum(prop, propName, resolve, rctx, jsonSchemaType, schemaType)
//
//        if(jsonSchemaType.enum != null && ((Collection) jsonSchemaType.enum).contains(null))
//            ((Collection) jsonSchemaType.enum).removeAll([null])
//
//        return jsonSchemaType
//
//
//    }
//
// */
//}
