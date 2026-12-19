package com.gratex.bl.mapper.serializers.read

import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.databind.JsonSerializer
import com.fasterxml.jackson.databind.SerializerProvider
import groovy.transform.CompileStatic

import java.time.LocalDateTime
import java.time.ZoneOffset

@CompileStatic
class LocalDateTimeSerializer extends JsonSerializer<LocalDateTime> {

    @Override
    void serialize(LocalDateTime value, JsonGenerator gen, SerializerProvider serializers) throws IOException, JsonProcessingException {
        gen.writeNumber( value.toEpochSecond(ZoneOffset.UTC) )
    }
}
