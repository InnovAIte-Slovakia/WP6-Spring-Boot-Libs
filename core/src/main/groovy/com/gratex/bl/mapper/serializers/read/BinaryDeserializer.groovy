package com.gratex.bl.mapper.serializers.read

import com.fasterxml.jackson.core.JsonParser
import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.databind.DeserializationContext
import com.fasterxml.jackson.databind.JsonDeserializer
import groovy.transform.CompileStatic
import org.bson.types.Binary

@CompileStatic
class BinaryDeserializer extends JsonDeserializer<Binary> {

    @Override
    Binary deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JsonProcessingException {
        return new Binary(Base64.decoder.decode(p.getValueAsString()))
    }
}
