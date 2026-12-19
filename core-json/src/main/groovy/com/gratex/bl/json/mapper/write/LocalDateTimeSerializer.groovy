// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash
package com.gratex.bl.json.mapper.write

import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.databind.SerializerProvider
import com.gratex.bl.interfaces.TransactionContext
import groovy.transform.CompileStatic
import org.springframework.context.ApplicationContext

import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@CompileStatic
class LocalDateTimeSerializer extends ContextJsonSerializer<LocalDateTime> {

    private static final DateTimeFormatter SECONDS = DateTimeFormatter.ofPattern('yyyy-MM-dd\'T\'HH:mm:ss')
    private static final DateTimeFormatter MILLIS = DateTimeFormatter.ofPattern('yyyy-MM-dd\'T\'HH:mm:ss.SSS')

    LocalDateTimeSerializer(ApplicationContext context) {
        super(context)
    }

    @Override
    void serialize(LocalDateTime value, JsonGenerator gen, SerializerProvider serializers) throws IOException, JsonProcessingException {
        TransactionContext ctx = getTransactionContext()
        LocalDateTime local = ctx != null
                ? value.atZone(ZoneId.of("UTC").normalized()).withZoneSameInstant(ctx.getTimeZone()).toLocalDateTime()
                : value
        gen.writeString(local.nano == 0 ? local.format(SECONDS) : local.format(MILLIS))
    }

}
