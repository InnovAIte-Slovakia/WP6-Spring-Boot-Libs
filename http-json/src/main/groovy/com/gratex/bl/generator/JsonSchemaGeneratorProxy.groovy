// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.generator

import com.fasterxml.jackson.databind.JsonNode
import com.gratex.bl.application.ApplicationEnvironment
import com.gratex.bl.dsl.DslModelItem
import com.gratex.bl.interfaces.http.JsonSchemaGenerator
import com.gratex.bl.interfaces.service.CoreEntityOptions
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter
import org.springframework.stereotype.Component

@Component
@CompileStatic
class JsonSchemaGeneratorProxy implements JsonSchemaGenerator{

    @Autowired ApplicationEnvironment applicationEnvironment

    @Autowired
    MappingJackson2HttpMessageConverter mappingJackson2HttpMessageConverter

    @Autowired JsonSchemaGeneratorV3 jsonSchemaGeneratorV3
    //@Autowired JsonSchemaGeneratorV5 jsonSchemaGeneratorV5
    @Autowired JsonSchemaGeneratorV7 jsonSchemaGeneratorV7

    @Override
    Object toSchema(DslModelItem entityModel, SchemaType schemaType) {
        return entityModel == null ? null : toSchema ( applicationEnvironment.schemaVersion, entityModel, schemaType)
    }

    @Override
    Object toSwaggerSchema(DslModelItem entityModel, SchemaType schemaType, CoreEntityOptions options) {
        return toSwaggerSchema ( SchemaVersion.V7, entityModel, schemaType, options)
    }

    @Override
    Object toSchema(SchemaVersion version, DslModelItem entityModel, SchemaType schemaType) {
        switch ( version ) {
            case SchemaVersion.V3:
                return jsonSchemaGeneratorV3.toSchema(entityModel, schemaType)
//            case SchemaVersion.V5:
//                return jsonSchemaGeneratorV5.toSchema(entityModel, schemaType)
            case SchemaVersion.V7:
                return jsonSchemaGeneratorV7.toSchema(entityModel, schemaType)

        }
    }

    Map toSwaggerSchema(SchemaVersion version, DslModelItem entityModel, SchemaType schemaType, CoreEntityOptions options) {

        return entityModel == null ? null : jsonSchemaGeneratorV7.toSchema(entityModel, schemaType)
    }

    JsonNode fromMap (Map node ) {
        return mappingJackson2HttpMessageConverter.getObjectMapper().valueToTree(node)
    }

}
