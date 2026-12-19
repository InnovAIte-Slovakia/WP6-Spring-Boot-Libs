package com.gratex.bl.mapper.serializers

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.databind.MapperFeature
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.SerializationFeature
import com.fasterxml.jackson.databind.module.SimpleModule
import com.gratex.bl.mapper.serializers.write.SetValueSerializer
import groovy.transform.CompileStatic
import org.bson.types.Binary
import org.bson.types.ObjectId
import org.springframework.stereotype.Component

import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

@CompileStatic
@Component
class JacksonWriteModule {

    final ObjectMapper objMapper = new ObjectMapper()

    JacksonWriteModule(){
        objMapper.disable(SerializationFeature.FAIL_ON_EMPTY_BEANS)
        objMapper.disable(
                MapperFeature.AUTO_DETECT_CREATORS,
                MapperFeature.AUTO_DETECT_FIELDS,
                MapperFeature.AUTO_DETECT_GETTERS,
                MapperFeature.AUTO_DETECT_IS_GETTERS
            )

        SimpleModule module = new SimpleModule()

        module.addSerializer(ObjectId.class, new SetValueSerializer<ObjectId>())
        module.addSerializer(Binary.class, new SetValueSerializer<Binary>())

        module.addSerializer(Duration.class, new SetValueSerializer<Duration>())
        module.addSerializer(LocalTime.class, new SetValueSerializer<LocalTime>())
        module.addSerializer(LocalDate.class, new SetValueSerializer<LocalDate>())
        module.addSerializer(LocalDateTime.class, new SetValueSerializer<LocalDateTime>())

        objMapper.registerModule(module).setSerializationInclusion(JsonInclude.Include.NON_NULL)
    }

}
