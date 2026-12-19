package com.gratex.bl.mapper.serializers.write

import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.databind.JsonSerializer
import com.fasterxml.jackson.databind.SerializerProvider
import groovy.transform.CompileStatic

@CompileStatic
class SetValueSerializer<T> extends JsonSerializer<T> {

    @Override
    void serialize(T value, JsonGenerator gen, SerializerProvider serializers) throws IOException, JsonProcessingException {
        def g = (BsonObjectGenerator)gen
        g.setValue(value)
    }
}
