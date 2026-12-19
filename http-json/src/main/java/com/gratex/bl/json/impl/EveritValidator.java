package com.gratex.bl.json.impl;

import com.gratex.bl.exception.FrameworkException;
import com.gratex.bl.exception.code.ValidationExceptions;
import groovy.transform.CompileStatic;
import org.everit.json.schema.Schema;
import org.everit.json.schema.ValidationException;
import org.everit.json.schema.internal.LocalDateTimeFormatValidator;
import org.everit.json.schema.loader.SchemaLoader;

import java.util.HashMap;
import java.util.Map;

@CompileStatic
public class EveritValidator implements ValidatorImpl{

    @Override
    public Object build ( Object rawSchema) {

        Schema schema = SchemaLoader.builder()
                .draftV7Support()
                .useDefaults(true)
                .schemaJson(rawSchema)
                .addFormatValidator( new LocalDateTimeFormatValidator())
                .build().load().build();
        return schema;
    }

    @Override
    public void validate(String sch, Object schema, Object data, boolean input) {

        try {
            ((Schema)schema).validate(data);
        }catch (ValidationException exc){

            Map<String,Object> hints = new HashMap<>();
            hints.put("reason",  exc.toJSON());
            hints.put("content", data);
            hints.put("schema", sch);

            throw new FrameworkException(
                    input?ValidationExceptions.SCHEMA_VALIDATION_ERROR:ValidationExceptions.SCHEMA_SERVER_VALIDATION_ERROR,
                    hints, exc);
        }

    }


}
