package com.gratex.bl.json.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.github.fge.jsonschema.SchemaVersion;
import com.github.fge.jsonschema.cfg.ValidationConfiguration;
import com.github.fge.jsonschema.cfg.ValidationConfigurationBuilder;
import com.github.fge.jsonschema.core.exceptions.InvalidSchemaException;
import com.github.fge.jsonschema.core.exceptions.ProcessingException;
import com.github.fge.jsonschema.core.load.configuration.LoadingConfiguration;
import com.github.fge.jsonschema.core.load.configuration.LoadingConfigurationBuilder;
import com.github.fge.jsonschema.core.ref.JsonRef;
import com.github.fge.jsonschema.core.report.ProcessingMessage;
import com.github.fge.jsonschema.core.report.ProcessingReport;
import com.github.fge.jsonschema.library.DraftV3Library;
import com.github.fge.jsonschema.library.DraftV4Library;
import com.github.fge.jsonschema.library.Library;
import com.github.fge.jsonschema.main.JsonSchema;
import com.github.fge.jsonschema.main.JsonSchemaFactory;
import com.github.fge.jsonschema.processors.data.FullData;
import com.github.fge.msgsimple.bundle.MessageBundle;
import com.gratex.bl.exception.FrameworkException;
import com.gratex.bl.exception.code.ValidationExceptions;
import com.gratex.bl.json.JsonSchemaValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.HashMap;
import java.util.Map;

public class FgeValidator implements ValidatorImpl{

    private static final Logger log = LoggerFactory.getLogger(JsonSchemaValidator.class);

    private final JsonSchemaFactory sf;

    public FgeValidator(int processorCacheSize) {
        LoadingConfigurationBuilder lcb = LoadingConfiguration.newBuilder().setCacheSize(0);

        DateTimeFormatAttribute atr = new DateTimeFormatAttribute(){

            private final DateTimeFormatter formatter = new DateTimeFormatterBuilder()
                    .appendPattern("yyyy-MM-dd'T'HH:mm:ss")
                    .appendOptional( DateTimeFormatter.ofPattern(".SSS") )
                    //.appendPattern("Z")
                    .toFormatter();

            @Override
            public void validate(ProcessingReport report, MessageBundle bundle, FullData data) throws ProcessingException {
                final JsonNode instance = data.getInstance().getNode();

                try {
                    formatter.parse(instance.textValue());
                } catch (IllegalArgumentException ignored) {
                    report.error(newMsg(data, bundle, "err.format.invalidDate").put("expected", "yyyy-MM-dd'T'HH:mm:ss, yyyy-MM-dd'T'HH:mm:ss.SSS"));
                }
            }
        };

        Library libraryV3 = DraftV3Library.get()
                .thaw()
                .addFormatAttribute("date-time", atr )
                .freeze();

        Library libraryV4 = DraftV4Library.get()
                .thaw()
                .addFormatAttribute("date-time", atr)
                .freeze();

        ValidationConfigurationBuilder builder = ValidationConfiguration.newBuilder().setCacheSize(processorCacheSize);
        log.info("Processor cache size:{}",processorCacheSize);
        try {
            Field libField = builder.getClass().getDeclaredField("libraries");
            libField.setAccessible(true);
            Map<JsonRef, Library> libraries = (Map<JsonRef, Library>) libField.get(builder);

            libraries.put(JsonRef.fromURI(SchemaVersion.DRAFTV3.getLocation()), libraryV3);
            libraries.put(JsonRef.fromURI(SchemaVersion.DRAFTV4.getLocation()), libraryV4);
        } catch (NoSuchFieldException | SecurityException | IllegalArgumentException | IllegalAccessException e) {
            throw new RuntimeException((e));
        }

        sf = JsonSchemaFactory.newBuilder().setLoadingConfiguration(lcb.freeze()).setValidationConfiguration(builder.freeze()).freeze();
    }

    @Override
    public Object build ( Object json) {
        try {
            return sf.getJsonSchema((JsonNode)json);
        } catch (ProcessingException e) {
            throw new RuntimeException("Schema build exception in schema content : " + json, e);
        }
    }


    @Override
    public void validate(String sch, Object schema, Object jsonNode, boolean input) {
        ProcessingReport res;
        try {
            res = ((JsonSchema)schema).validate((JsonNode)jsonNode);
        }catch (InvalidSchemaException e){
            throw new RuntimeException( "Schema exception in generated schema : " + sch + ", schema content : " + schema , e);
        } catch (ProcessingException e){
            throw new RuntimeException("Schema validation exception in schema : " + sch, e);
        }

        if (res != null && !res.isSuccess()){
            StringBuilder sb = new StringBuilder();
            for(ProcessingMessage it : res)
                sb.append(it);

            String reason = sb.toString();
            Map<String,Object> hints = new HashMap<>();
            hints.put("reason", reason);
            hints.put("content", jsonNode);
            hints.put("schema", sch);

            throw new FrameworkException(
                    input?ValidationExceptions.SCHEMA_VALIDATION_ERROR:ValidationExceptions.SCHEMA_SERVER_VALIDATION_ERROR,hints,null);
        }
    }
}
