package com.gratex.bl.mapper.serializers.read

import com.fasterxml.jackson.core.JsonParser
import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.databind.DeserializationContext
import com.fasterxml.jackson.databind.JsonDeserializer
import groovy.transform.CompileStatic

import java.time.LocalTime

@CompileStatic
class LocalTimeDeserializer extends JsonDeserializer<LocalTime> {

    @Override
    LocalTime deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JsonProcessingException {
        return LocalTime.ofSecondOfDay(p.getValueAsLong())
    }

}
