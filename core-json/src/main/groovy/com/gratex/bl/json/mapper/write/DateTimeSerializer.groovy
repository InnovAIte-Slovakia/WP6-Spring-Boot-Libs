package com.gratex.bl.json.mapper.write

import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.databind.JsonSerializer
import com.fasterxml.jackson.databind.SerializerProvider

import java.time.ZonedDateTime

class DateTimeSerializer extends JsonSerializer<ZonedDateTime> {

    @Override
    void serialize(ZonedDateTime value, JsonGenerator gen, SerializerProvider serializers) throws IOException, JsonProcessingException {
        gen.writeString(value.toString())
    }

}
