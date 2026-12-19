package com.gratex.bl.json.mapper.write

import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.databind.JsonSerializer
import com.fasterxml.jackson.databind.SerializerProvider
import groovy.transform.CompileStatic

import java.time.LocalDate

@CompileStatic
class LocalDateSerializer extends JsonSerializer<LocalDate> {

    @Override
    void serialize(LocalDate value, JsonGenerator gen, SerializerProvider serializers) throws IOException, JsonProcessingException {
        gen.writeString(value.toString())
    }

}
