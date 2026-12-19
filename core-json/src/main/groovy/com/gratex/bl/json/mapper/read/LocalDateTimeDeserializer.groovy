package com.gratex.bl.json.mapper.read

import com.fasterxml.jackson.core.JsonParser
import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.databind.DeserializationContext
import com.gratex.bl.interfaces.TransactionContext
import groovy.transform.CompileStatic
import org.springframework.context.ApplicationContext

import java.time.LocalDateTime
import java.time.ZoneId

@CompileStatic
class LocalDateTimeDeserializer extends ContextJsonDeserializer<LocalDateTime> {

    LocalDateTimeDeserializer(ApplicationContext context) {
        super(context)
    }

    @Override
    LocalDateTime deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JsonProcessingException {
        TransactionContext ctx = getTransactionContext()
        if ( ctx != null )
            return LocalDateTime.parse(p.getValueAsString()).atZone(ctx.getTimeZone()).withZoneSameInstant( ZoneId.of("UTC").normalized() ).toLocalDateTime()
        else
            return LocalDateTime.parse(p.getValueAsString())
    }
}
