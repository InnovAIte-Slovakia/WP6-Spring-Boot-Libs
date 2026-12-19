package com.gratex.bl.json.impl;


import com.fasterxml.jackson.databind.JsonNode;
import com.github.fge.jackson.NodeType;
import com.github.fge.jsonschema.core.exceptions.ProcessingException;
import com.github.fge.jsonschema.core.report.ProcessingReport;
import com.github.fge.jsonschema.format.AbstractFormatAttribute;
import com.github.fge.jsonschema.processors.data.FullData;
import com.github.fge.msgsimple.bundle.MessageBundle;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;

public class DateTimeFormatAttribute extends AbstractFormatAttribute {

    private final DateTimeFormatter formatter = new DateTimeFormatterBuilder()
            .appendPattern("yyyy-MM-dd'T'HH:mm:ss")
            .appendOptional(new DateTimeFormatterBuilder().appendPattern(".SSS").toFormatter())
//            .appendOptional(new DateTimeFormatterBuilder()
//                    .appendLiteral('.')
//                    .appendFractionOfSecond(0, 3)
//                    .toParser())
            .appendPattern("Z")
            .toFormatter();

    public DateTimeFormatAttribute() {
        super("date-time", NodeType.STRING);
    }

    @Override
    public void validate(ProcessingReport report, MessageBundle bundle, FullData data) throws ProcessingException {
        final JsonNode instance = data.getInstance().getNode();

        try {
            formatter.parse(instance.textValue());
        } catch (IllegalArgumentException ignored) { // NO-SONAR copied code from original source
            report.error(newMsg(data, bundle, "err.format.invalidDate").put("expected", "yyyy-MM-dd'T'HH:mm:ssZ, yyyy-MM-dd'T'HH:mm:ss.SSSZ"));
        }
    }

}
