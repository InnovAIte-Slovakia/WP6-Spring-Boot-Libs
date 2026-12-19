package com.gratex.bl.mapper.serializers.read;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.deser.ContextualDeserializer;
import com.gratex.bl.entity.RootEntity;

import java.io.IOException;

public class RootEntityDeserializer extends JsonDeserializer<RootEntity> implements ContextualDeserializer {

    private Class<?> targetType;

    public RootEntityDeserializer(Class<?> targetType) {
        this.targetType = targetType;
    }

    public RootEntityDeserializer() {
    }

    @Override
    public RootEntity deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        JsonNode n = p.readValueAsTree();
        return WebMappingJackson2HttpMessageConverter.deserialize(n, targetType);
    }

    @Override
    public JsonDeserializer<?> createContextual(DeserializationContext deserializationContext, BeanProperty beanProperty) throws JsonMappingException {
        return new RootEntityDeserializer(deserializationContext.getContextualType().getRawClass());
    }
}
