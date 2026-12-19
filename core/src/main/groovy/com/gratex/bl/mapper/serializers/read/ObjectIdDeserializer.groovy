package com.gratex.bl.mapper.serializers.read

import com.fasterxml.jackson.core.JsonParser
import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.databind.DeserializationContext
import com.fasterxml.jackson.databind.JsonDeserializer
import groovy.transform.CompileStatic
import org.bson.types.ObjectId

@CompileStatic
class ObjectIdDeserializer extends JsonDeserializer<ObjectId> {

    @Override
    ObjectId deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JsonProcessingException {
        return new ObjectId(p.getValueAsString())
    }
}
