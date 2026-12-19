package com.gratex.bl.json.mapper.write

import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.databind.JsonSerializer
import com.fasterxml.jackson.databind.SerializerProvider
import com.gratex.bl.repository.type.LocalizedString
import groovy.transform.CompileStatic

@CompileStatic
class LocalizedStringSerializer extends JsonSerializer<LocalizedString> {

    @Override
    void serialize(LocalizedString value, JsonGenerator gen, SerializerProvider serializers) throws IOException, JsonProcessingException {
        gen.writeString(value.toString())
    }

}
