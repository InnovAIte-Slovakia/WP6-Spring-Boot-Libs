package com.gratex.bl.dsl

import com.gratex.bl.interfaces.http.JsonSchemaGenerator
import groovy.transform.CompileStatic

@CompileStatic
class DslModelContext<T extends DslModelItem> {

    T item
    List<String> path  = []
    List<DslModelItem> itemPath
    Class<T> cls
    JsonSchemaGenerator.SchemaType schemaType

}
