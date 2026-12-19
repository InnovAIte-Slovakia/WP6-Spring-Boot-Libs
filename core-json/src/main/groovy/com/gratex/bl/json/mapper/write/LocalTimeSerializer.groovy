package com.gratex.bl.json.mapper.write

import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.databind.JsonSerializer
import com.fasterxml.jackson.databind.SerializerProvider
import groovy.transform.CompileStatic

import java.time.LocalTime
import java.time.format.DateTimeFormatter

@CompileStatic
class LocalTimeSerializer extends JsonSerializer<LocalTime> {

    private static final DateTimeFormatter SECONDS = DateTimeFormatter.ofPattern('HH:mm:ss')
    private static final DateTimeFormatter MILLIS = DateTimeFormatter.ofPattern('HH:mm:ss.SSS')

    @Override
    void serialize(LocalTime value, JsonGenerator gen, SerializerProvider serializers) throws IOException, JsonProcessingException {
        gen.writeString(value.nano == 0 ? value.format(SECONDS) : value.format(MILLIS))
    }

}
