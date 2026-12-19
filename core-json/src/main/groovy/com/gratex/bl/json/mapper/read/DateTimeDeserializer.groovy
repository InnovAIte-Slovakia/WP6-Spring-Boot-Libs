package com.gratex.bl.json.mapper.read

import com.fasterxml.jackson.core.JsonParser
import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.databind.DeserializationContext
import com.fasterxml.jackson.databind.JsonDeserializer

import java.time.ZonedDateTime

class DateTimeDeserializer  extends JsonDeserializer<ZonedDateTime> {

    @Override
    ZonedDateTime deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JsonProcessingException {
        return ZonedDateTime.parse(p.getValueAsString())
    }
}
