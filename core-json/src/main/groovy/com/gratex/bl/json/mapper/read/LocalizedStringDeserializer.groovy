package com.gratex.bl.json.mapper.read

import com.fasterxml.jackson.core.JsonParser
import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.core.TreeNode
import com.fasterxml.jackson.databind.DeserializationContext
import com.fasterxml.jackson.databind.JsonDeserializer
import com.gratex.bl.repository.type.LocalizedString
import groovy.transform.CompileStatic

@CompileStatic
class LocalizedStringDeserializer extends JsonDeserializer<LocalizedString> {

    @Override
    LocalizedString deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JsonProcessingException {
        if ( p.isExpectedStartObjectToken()) {
            Map<String, String> values = [:]
            TreeNode tree = p.readValueAsTree()
            tree.fieldNames().each {
                String field ->
                values[field] = tree.get(field).traverse().getValueAsString()
            }
            return new LocalizedString(values)
        } else {
            return new LocalizedString(p.getValueAsString())
        }
    }
}
