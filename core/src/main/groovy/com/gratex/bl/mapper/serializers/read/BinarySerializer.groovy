package com.gratex.bl.mapper.serializers.read

import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.databind.JsonSerializer
import com.fasterxml.jackson.databind.SerializerProvider
import groovy.transform.CompileStatic
import org.bson.types.Binary

@CompileStatic
class BinarySerializer extends JsonSerializer<Binary> {

    @Override
    void serialize(Binary value, JsonGenerator gen, SerializerProvider serializers) throws IOException, JsonProcessingException {
        gen.writeString(Base64.encoder.encodeToString(value.getData()))
    }
}

