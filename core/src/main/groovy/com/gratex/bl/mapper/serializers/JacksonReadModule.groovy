package com.gratex.bl.mapper.serializers

import com.fasterxml.jackson.databind.MapperFeature
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.SerializationFeature
import com.fasterxml.jackson.databind.module.SimpleModule
import com.gratex.bl.interfaces.persistence.JsonAppSerializer
import com.gratex.bl.mapper.serializers.read.*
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
class JacksonReadModule implements JsonAppSerializer {

    final ObjectMapper objMapper = new ObjectMapper()

    ObjectMapper getMapper() {
        return objMapper
    }

    JacksonReadModule(){
        objMapper.disable(SerializationFeature.FAIL_ON_EMPTY_BEANS)
        objMapper.disable(
                MapperFeature.AUTO_DETECT_CREATORS,
                MapperFeature.AUTO_DETECT_FIELDS,
                MapperFeature.AUTO_DETECT_GETTERS,
                MapperFeature.AUTO_DETECT_IS_GETTERS
            )

        SimpleModule module = new SimpleModule()

        module.addSerializer(ObjectId.class, new ObjectIdSerializer())
        module.addDeserializer(ObjectId.class, new ObjectIdDeserializer())

        module.addSerializer(Binary.class, new BinarySerializer())
        module.addDeserializer(Binary.class, new BinaryDeserializer())

        module.addSerializer(LocalDateTime.class, new LocalDateTimeSerializer())
        module.addDeserializer(LocalDateTime.class, new LocalDateTimeDeserializer())

        module.addDeserializer(LocalDate.class, new LocalDateDeserializer())

        module.addDeserializer(LocalTime.class, new LocalTimeDeserializer())

        module.addDeserializer(Duration.class, new DurationDeserializer())

        objMapper.registerModule(module)
    }

}
