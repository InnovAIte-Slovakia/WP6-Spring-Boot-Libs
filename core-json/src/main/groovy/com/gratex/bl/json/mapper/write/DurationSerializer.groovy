package com.gratex.bl.json.mapper.write

import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.databind.JsonSerializer
import com.fasterxml.jackson.databind.SerializerProvider
import com.gratex.bl.util.JsonUtils
import groovy.transform.CompileStatic

import java.time.Duration

@CompileStatic
class DurationSerializer extends JsonSerializer<Duration> {

    @Override
    void serialize( Duration value, JsonGenerator jgen, SerializerProvider provider) throws IOException {
        jgen.writeString(JsonUtils.serializeDuration(value))
    }

}
