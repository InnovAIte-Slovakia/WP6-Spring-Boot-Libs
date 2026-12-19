package com.gratex.bl.json.mapper.read

import com.fasterxml.jackson.core.JsonParser
import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.databind.DeserializationContext
import com.fasterxml.jackson.databind.JsonDeserializer
import groovy.transform.CompileStatic

import java.time.LocalDateTime
import java.time.LocalTime

@CompileStatic
class LocalTimeDeserializer extends JsonDeserializer<LocalTime> {

    @Override
    LocalTime deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JsonProcessingException {
        return LocalDateTime.parse( '1970-01-01T' + p.getValueAsString() ).toLocalTime()
    }
}
