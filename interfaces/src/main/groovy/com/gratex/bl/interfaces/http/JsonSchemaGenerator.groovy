// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.http

import com.gratex.bl.dsl.DslModelItem
import com.gratex.bl.interfaces.service.CoreEntityOptions

interface JsonSchemaGenerator {
    enum SchemaType {
        create,
        update,
        get
    }

    enum SchemaVersion {
        V3,
        V5,
        V7
    }

    Object toSchema(DslModelItem entityModel, SchemaType schemaType)

    Object toSwaggerSchema(DslModelItem entityModel, SchemaType schemaType, CoreEntityOptions options)

    Object toSchema( SchemaVersion version, DslModelItem entityModel, SchemaType schemaType)

}