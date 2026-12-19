package com.gratex.bl.mapper.serializers.read

import com.fasterxml.jackson.core.JsonParser
import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.databind.DeserializationContext
import com.fasterxml.jackson.databind.JsonDeserializer
import groovy.transform.CompileStatic

import java.time.LocalDateTime
import java.time.ZoneOffset

@CompileStatic
class LocalDateTimeDeserializer extends JsonDeserializer<LocalDateTime> {

    @Override
    LocalDateTime deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JsonProcessingException {
        return LocalDateTime.ofEpochSecond(p.getValueAsLong(), 0, ZoneOffset.UTC )
    }
}
