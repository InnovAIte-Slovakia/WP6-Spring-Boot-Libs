package com.gratex.bl.json.mapper

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.databind.MapperFeature
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.SerializationFeature
import com.fasterxml.jackson.databind.ser.FilterProvider
import com.fasterxml.jackson.databind.ser.impl.SimpleBeanPropertyFilter
import com.fasterxml.jackson.databind.ser.impl.SimpleFilterProvider
import com.fasterxml.jackson.datatype.jsonorg.JsonOrgModule
import com.gratex.bl.json.mapper.read.*
import com.gratex.bl.json.mapper.write.*
import com.gratex.bl.repository.type.LocalizedString
import groovy.transform.CompileStatic
import org.bson.types.Binary
import org.bson.types.ObjectId
import org.springframework.context.ApplicationContext

import java.time.*

@CompileStatic
class WebObjectMapper {

    private static WebObjectMapper instance

    static ObjectMapper INSTANCE(){
        return instance.mapper()
    }

    final ObjectMapper objMapper = new ObjectMapper()

    protected String[] ignoreFields

    ObjectMapper mapper(){
        return objMapper
    }

    WebObjectMapper(ApplicationContext context, String[] ignoreFields){
        instance = this

        this.ignoreFields = ignoreFields
        objMapper.disable(SerializationFeature.FAIL_ON_EMPTY_BEANS)
        objMapper.disable(
                //MapperFeature.AUTO_DETECT_CREATORS,
                MapperFeature.AUTO_DETECT_FIELDS,
//                MapperFeature.AUTO_DETECT_GETTERS,
//                MapperFeature.AUTO_DETECT_IS_GETTERS
        )
        objMapper.enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS,
                DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT,
                DeserializationFeature.ACCEPT_EMPTY_ARRAY_AS_NULL_OBJECT)

        SimpleBeanPropertyFilter systemFieldsFilter = SimpleBeanPropertyFilter
                .serializeAllExcept(ignoreFields)
        FilterProvider filterProvider = new SimpleFilterProvider()
                .addFilter("ignoreFieldsFilter", systemFieldsFilter)

        JsonOrgModule jsonModule = new JsonOrgModule()

        jsonModule.addSerializer(ObjectId.class, new ObjectIdSerializer())
        jsonModule.addDeserializer(ObjectId.class, new ObjectIdDeserializer())

        jsonModule.addSerializer(Binary.class, new BinarySerializer())
        jsonModule.addDeserializer(Binary.class, new BinaryDeserializer())

        jsonModule.addSerializer(LocalDate.class, new LocalDateSerializer())
        jsonModule.addDeserializer(LocalDate.class, new LocalDateDeserializer())

        jsonModule.addSerializer(LocalDateTime.class, new LocalDateTimeSerializer(context))
        jsonModule.addDeserializer(LocalDateTime.class, new LocalDateTimeDeserializer(context))

        jsonModule.addSerializer(LocalTime.class, new LocalTimeSerializer())
        jsonModule.addDeserializer(LocalTime.class, new LocalTimeDeserializer())

        jsonModule.addSerializer(ZonedDateTime.class, new DateTimeSerializer())
        jsonModule.addDeserializer(ZonedDateTime.class, new DateTimeDeserializer())

        jsonModule.addSerializer(Duration.class, new DurationSerializer())
        jsonModule.addDeserializer(Duration.class, new DurationDeserializer())

        jsonModule.addSerializer(LocalizedString.class, new LocalizedStringSerializer())
        jsonModule.addDeserializer(LocalizedString.class, new LocalizedStringDeserializer())

        objMapper.registerModule(jsonModule)
                .setFilterProvider(filterProvider)
                .setSerializationInclusion(JsonInclude.Include.NON_NULL)
    }
}
