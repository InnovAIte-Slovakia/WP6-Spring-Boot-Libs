// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.generator


import com.gratex.bl.context.CoreRuleContext
import com.gratex.bl.dsl.DslModelItem
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.dsl.DslProperty
import com.gratex.bl.interfaces.http.JsonSchemaGenerator
import groovy.transform.CompileStatic
import org.springframework.stereotype.Component


@Component
@CompileStatic
class JsonSchemaGeneratorV7 extends JsonSchemaGeneratorBase {

    @Override
    protected Map transformInt ( Map jsonSchemaType, DslProperty prop, String propName, Map resolve, JsonSchemaGenerator.SchemaType schemaType, CoreRuleContext rctx) {
        super.transformInt ( jsonSchemaType, prop, propName, resolve, schemaType, rctx) <<
                transformMinMaxV6 (prop, Integer.MIN_VALUE, Integer.MAX_VALUE )
    }

    @Override
    protected Map transformLong ( Map jsonSchemaType, DslProperty prop, String propName, Map resolve, JsonSchemaGenerator.SchemaType schemaType, CoreRuleContext rctx) {
        super.transformLong ( jsonSchemaType, prop, propName, resolve, schemaType, rctx) <<
                transformMinMaxV6 (prop, Long.MIN_VALUE, Long.MAX_VALUE )
    }

    @Override
    protected Map transformCurrency ( Map jsonSchemaType, DslProperty prop, JsonSchemaGenerator.SchemaType schemaType) {
        super.transformCurrency(jsonSchemaType, prop, schemaType) <<
                transformMinMaxV5(prop) <<
                transformPrecisionV4(prop, CURRENCY_PRECISION)
    }

    @Override
    protected Map transformDecimal ( Map jsonSchemaType, DslProperty prop, JsonSchemaGenerator.SchemaType schemaType) {
        super.transformDecimal( jsonSchemaType, prop,schemaType) <<
                transformMinMaxV5 ( prop ) <<
            transformPrecisionV4( prop , DECIMAL_PRECISION)

    }

    @Override
    protected Map transformDouble ( Map jsonSchemaType, DslProperty prop, JsonSchemaGenerator.SchemaType schemaType) {
        super.transformDouble(jsonSchemaType, prop, schemaType) <<
                transformMinMaxV5(prop) <<
                transformPrecisionV4(prop, DECIMAL_PRECISION)
    }

    @Override
    protected Map transformDateTime (Map jsonSchemaType, DslProperty prop, JsonSchemaGenerator.SchemaType schemaType) {
        jsonSchemaType << transformJsonType([
                type  : transformSchemaType("string", schemaType, (Boolean)jsonSchemaType.required),
                format: "local-date-time"
        ])
    }

    @Override
    protected Map transformObject ( Map jsonSchemaType, DslObject prop, String propName, Map resolve, JsonSchemaGenerator.SchemaType schemaType,  boolean forceSchemaType, CoreRuleContext rctx) {
        super.  transformObject ( jsonSchemaType, prop, propName, resolve, schemaType, forceSchemaType, rctx)
        // extract required properties to array
        return transformObjectRequired (jsonSchemaType, schemaType, prop)
    }

    @Override
    protected Map transformObjectRequired(Map jsonSchemaType, JsonSchemaGenerator.SchemaType schemaType, DslObject dslObject) {
        Map<String,Map> props = (Map<String,Map>)jsonSchemaType.get('properties')
        jsonSchemaType.required = props.findResults (
                (k, v) -> {
                    if ( v.required instanceof Boolean)
                        v.remove('required')
                    return isRequiredProperty(schemaType,dslObject,k)? k : null
        })

        if (jsonSchemaType.required instanceof List && ((List) jsonSchemaType.required).empty)
            jsonSchemaType.remove('required')

        jsonSchemaType
    }


    @Override
    protected Map transformItems (DslModelItem items, JsonSchemaGenerator.SchemaType schemaType, boolean forceSchemaType, Map children) {
        if ( items instanceof DslProperty ) {
            children.remove('required')
        }

        return super.transformItems(items,schemaType,forceSchemaType, children)
    }

    protected transformEnumValues ( Map jsonSchemaType, DslProperty prop) {
        if ( prop.enumValues != null ) {
            prop.enumValues.size() == 1 ?
                    jsonSchemaType.put ('const', prop.enumValues.first() ) :
                    jsonSchemaType.put ('enum', prop.enumValues )

            if (prop.oneOfId ) {
                jsonSchemaType.required = true
            }
        }
    }

    @Override
    protected Map transformChoice (List items , boolean anyOf ) {
        if ( items.contains('null')) {
            items.remove('null')
            items.each { item ->
                Map inner = (Map) item
                def propertyType = inner.type
                if (propertyType instanceof List) {
                    if ( !propertyType.contains('null'))
                        propertyType.add("null")
                } else
                    inner.type = [propertyType, "null"]
            }
            if ( items.size() == 1)
                return (Map)items.first()
        }

        return [(anyOf?'anyOf':'oneOf'):items]
    }


    Map toSchema(DslModelItem entityModel, JsonSchemaGenerator.SchemaType schemaType) {
        def schema = [
                "\$schema": "http://json-schema.org/draft-07/schema"
        ]
        transformRoot( entityModel, schema, schemaType)

    }


}
