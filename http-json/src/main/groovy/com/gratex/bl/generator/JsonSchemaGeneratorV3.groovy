package com.gratex.bl.generator

import com.gratex.bl.context.CoreRuleContext
import com.gratex.bl.dsl.DslModelItem
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.dsl.DslOneOf
import com.gratex.bl.dsl.DslProperty
import com.gratex.bl.interfaces.http.JsonSchemaGenerator
import groovy.transform.CompileStatic
import org.springframework.stereotype.Component


@Component
@CompileStatic
class JsonSchemaGeneratorV3 extends JsonSchemaGeneratorBase {

    @Override
    protected Map transformInt (Map jsonSchemaType, DslProperty prop, String propName, Map resolve, JsonSchemaGenerator.SchemaType schemaType, CoreRuleContext rctx) {
        super.transformInt ( jsonSchemaType, prop,propName, resolve, schemaType, rctx) <<
                transformMinMaxV5 (prop, Integer.MIN_VALUE, Integer.MAX_VALUE )
    }

    @Override
    protected Map transformLong ( Map jsonSchemaType, DslProperty prop, String propName, Map resolve, JsonSchemaGenerator.SchemaType schemaType, CoreRuleContext rctx) {
        super.transformLong ( jsonSchemaType, prop,propName, resolve, schemaType, rctx) <<
                transformMinMaxV5 (prop, Long.MIN_VALUE, Long.MAX_VALUE )
    }

    @Override
    protected Map transformCurrency ( Map jsonSchemaType, DslProperty prop, JsonSchemaGenerator.SchemaType schemaType) {
        super.transformCurrency( jsonSchemaType, prop,schemaType) <<
                transformMinMaxV5 ( prop ) <<
                transformPrecisionV3( prop , CURRENCY_PRECISION)
    }

    @Override
    Map transformDecimal ( Map jsonSchemaType, DslProperty prop, JsonSchemaGenerator.SchemaType schemaType) {
        super.transformDecimal( jsonSchemaType, prop,schemaType) <<
                transformMinMaxV5 ( prop ) <<
                transformPrecisionV3( prop , DECIMAL_PRECISION)
    }

    @Override
    Map transformDouble ( Map jsonSchemaType, DslProperty prop, JsonSchemaGenerator.SchemaType schemaType) {
        super.transformDouble ( jsonSchemaType, prop,schemaType) <<
                transformMinMaxV5 ( prop ) <<
                transformPrecisionV3( prop , DECIMAL_PRECISION)
    }

    Map toSchema(DslModelItem entityModel, JsonSchemaGenerator.SchemaType schemaType) {
        def schema = [
                "\$schema": "http://json-schema.org/draft-03/schema"
        ]

        transformRoot( entityModel, schema, schemaType)
    }

    @Override
    protected Map transformList (Map jsonSchemaType, DslOneOf prop, String propName, Map resolve, JsonSchemaGenerator.SchemaType schemaType, boolean forceSchemaType, CoreRuleContext rctx) {
        jsonSchemaType << [
                type: prop.types.collect {
                    transformed(it, propName, resolve, schemaType, forceSchemaType,rctx)
                }
        ]
    }

    protected Object additionalPropertiesAny() {
        return true
    }

    protected Map transformChoice (List items , boolean anyOf ) {
        return [type : items]
    }

    protected Map transformUpdateObject(Map jsonSchemaType, DslObject prop, String propName, Map resolve, CoreRuleContext rctx) {
        return transformObject(jsonSchemaType, prop, propName, resolve, JsonSchemaGenerator.SchemaType.update, true, rctx)
    }

}
