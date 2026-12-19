package com.gratex.bl.mapper.serializers.read;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.gratex.bl.entity.RootEntity;
import com.gratex.bl.interfaces.http.SchemaValidator;
import com.gratex.bl.mapper.serializers.Validate;
import com.gratex.bl.utils.Pair;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;

import java.io.IOException;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Collection;

public abstract class WebMappingJackson2HttpMessageConverter extends MappingJackson2HttpMessageConverter {

    private static WebMappingJackson2HttpMessageConverter instance;

    private static final ThreadLocal<Pair<Type, WebMappingJackson2HttpMessageConverter>> tpe = new ThreadLocal<>();

    private static final ThreadLocal<Validate> validate = new ThreadLocal<>();

    private static SchemaValidator schemaValidator;

    public void setSchemaValidator(SchemaValidator v){
        schemaValidator = v;
    }

    public static void setValidate(Validate v){
        validate.set(v);
    }

    public static RootEntity deserialize(JsonNode n, Class<?> cls){
        Pair<Type, WebMappingJackson2HttpMessageConverter> controller = tpe.get();
        if(controller != null) {
            Validate v = validate.get();
            if (v != null) {
                validate.remove();
                if (controller.left() instanceof ParameterizedType pt && n instanceof ObjectNode on) {
                    if (pt.getRawType() instanceof Class && Collection.class.isAssignableFrom((Class) pt.getRawType())) {
                        ArrayNode an = on.arrayNode(1);
                        an.add(on);
                        schemaValidator.validate(v.value(), an);
                    } else {
                        schemaValidator.validate(v.value(), n);
                    }
                } else {
                    schemaValidator.validate(v.value(), n);
                }
            }
            if (controller.left() instanceof ParameterizedType pt && n instanceof ObjectNode) {
                if (pt.getRawType() instanceof Class && Collection.class.isAssignableFrom((Class) pt.getRawType())) {
                    Class gt = (Class) pt.getActualTypeArguments()[0];
                    return controller.right().convert(n, gt);
                }
            }
            return controller.right().convert(n, (Class) controller.left());
        }else{
            return instance.convert(n, cls);
        }
    }

    public abstract RootEntity convert(JsonNode n, Class t);

    public WebMappingJackson2HttpMessageConverter(ObjectMapper objectMapper) {
        super(objectMapper);
        instance = this;
    }

    @Override
    public Object read(Type type, Class<?> contextClass, HttpInputMessage inputMessage) throws IOException, HttpMessageNotReadableException {
        try {
            tpe.set(new Pair<>(type, this));
            return super.read(type, contextClass, inputMessage);
        }finally {
            tpe.remove();
        }
    }
}
