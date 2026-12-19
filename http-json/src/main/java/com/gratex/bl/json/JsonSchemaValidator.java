package com.gratex.bl.json;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.gratex.bl.application.ApplicationEnvironment;
import com.gratex.bl.interfaces.cache.EnumCacheListener;
import com.gratex.bl.interfaces.http.JsonSchemaGenerator;
import com.gratex.bl.interfaces.http.SchemaValidator;
import com.gratex.bl.json.impl.EveritValidator;
import com.gratex.bl.json.impl.FgeValidator;
import com.gratex.bl.json.impl.ValidatorImpl;
import com.gratex.bl.mapper.serializers.read.WebMappingJackson2HttpMessageConverter;
import groovy.transform.CompileStatic;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

@Component
@CompileStatic
public class JsonSchemaValidator implements SchemaValidator, InitializingBean, EnumCacheListener {
    private static final Logger log = LoggerFactory.getLogger(JsonSchemaValidator.class);
    @Autowired
    MappingJackson2HttpMessageConverter mappingJackson2HttpMessageConverter;

    private final ConcurrentHashMap<String, Object> schemas = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Object> rawSchemas = new ConcurrentHashMap<>();

    ValidatorImpl validImpl;

    @Autowired
    ApplicationEnvironment applicationEnvironment;

    @Value("${json.schema.processor.cache.size:5000}")
    int cacheSize;

    @Override
    public void afterPropertiesSet() throws Exception {
        ((WebMappingJackson2HttpMessageConverter)mappingJackson2HttpMessageConverter).setSchemaValidator(this);

        JsonSchemaGenerator.SchemaVersion schemaVersion = applicationEnvironment.getSchemaVersion();

        switch (schemaVersion) {
            case V3:
                validImpl = new FgeValidator(cacheSize);
                break;
            case V5:
                validImpl = new FgeValidator(cacheSize);
                break;
            case V7:
                validImpl = new EveritValidator();
                break;
            default:
                throw new IllegalStateException("Json schema validation implementation ");
        }
    }

    protected boolean isJacksonImpl() {
        return validImpl instanceof FgeValidator;
    }

    public void releaseCache( String sch ) {
        schemas.remove(sch);
        rawSchemas.remove(sch);
    }

    @Override
    public void onReleaseAll(long time) {
        schemas.clear();
        rawSchemas.clear();
    }

    public Object get(String sch) {
        return rawSchemas.get(sch);
    }

    protected Object getSchema(String sch) {
        return schemas.get(sch);
    }

    @Override
    public Object add(String sch, Object node) {
        rawSchemas.put(sch,node);
        Object schema = validImpl.build(node);
        schemas.put(sch,schema);
        return schema;
    }

    @Override
    public Object fromMap ( Object node ) {
        ObjectMapper om = mappingJackson2HttpMessageConverter.getObjectMapper();
        if ( isJacksonImpl())
            return om.valueToTree(node);
        else
            return om.convertValue(node, JSONObject.class);
    }


    public Object fromStream ( InputStream stream ) throws IOException {
        ObjectMapper om = mappingJackson2HttpMessageConverter.getObjectMapper();
        if (isJacksonImpl())
            return om.readTree(stream);
        else
            return om.readValue(stream, JSONObject.class);
    }

    @Override
    public Object validate(String sch, Object any) {
        return validate ( sch, any, null, true);
    }

    @Value("${json.schema.validate.response.disable:true}")
    private boolean disable;

    @Override
    public Object validate(String sch, Object any, Function<String, Map> dynamicSchema, boolean input){
        ObjectMapper om = mappingJackson2HttpMessageConverter.getObjectMapper();
        Object jsonNode = isJacksonImpl()?om.convertValue(any, JsonNode.class): (
                any instanceof ArrayNode ? om.convertValue(any, JSONArray.class) : om.convertValue(any, JSONObject.class)
            );

        if (input || !disable) {
            Object schema = getSchema(sch);
            if(schema == null){
                Object schemaNode = null;
                if ( dynamicSchema != null ) {
                    schemaNode = fromMap( dynamicSchema.apply(sch));
                } else {
                    File f = new File(sch);
                    if (f.isFile()) {
                        try (InputStream in = new FileInputStream(f)) {
                            schemaNode = fromStream(in);
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    } else {
                        try (InputStream in = getClass().getResourceAsStream(sch)) {
                            schemaNode = fromStream(in);
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    }
                }
                schema = add(sch, schemaNode);
            }
            validImpl.validate(sch, schema, jsonNode, input);
        }
        return jsonNode;
    }

}
