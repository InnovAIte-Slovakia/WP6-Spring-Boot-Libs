package com.gratex.bl.json.mapper.write

import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.databind.JsonSerializer
import com.fasterxml.jackson.databind.SerializerProvider
import groovy.transform.CompileStatic
import org.bson.types.ObjectId

@CompileStatic
class ObjectIdSerializer extends JsonSerializer<ObjectId> {

    @Override
    void serialize(ObjectId value, JsonGenerator gen, SerializerProvider serializers) throws IOException, JsonProcessingException {
        gen.writeString(value.toHexString())
    }
}
