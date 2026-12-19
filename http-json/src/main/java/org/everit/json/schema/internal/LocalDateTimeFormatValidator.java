
package org.everit.json.schema.internal;

import com.google.common.collect.ImmutableList;
import org.everit.json.schema.FormatValidator;

import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.List;
import java.util.Optional;

public class LocalDateTimeFormatValidator implements FormatValidator {
    private static final List<String> FORMATS_ACCEPTED = ImmutableList.of(
            "yyyy-MM-dd'T'HH:mm:ss",
            "yyyy-MM-dd'T'HH:mm:ss.[0-9]{1,9}" );

    private static final DateTimeFormatter FORMATTER;
    private final LocalDateTimeFormatValidator.Delegate delegate = new LocalDateTimeFormatValidator.Delegate();

    public LocalDateTimeFormatValidator() {
    }

    public Optional<String> validate(String subject) {
        return this.delegate.validate(subject);
    }

    public String formatName() {
        return "local-date-time";
    }

    static {
        DateTimeFormatterBuilder builder = (new DateTimeFormatterBuilder())
                .appendPattern("yyyy-MM-dd'T'HH:mm:ss")
                .appendOptional(TemporalFormatValidator.SECONDS_FRACTION_FORMATTER);
        FORMATTER = builder.toFormatter();
    }

    private static class Delegate extends TemporalFormatValidator {
        Delegate() {

            super(LocalDateTimeFormatValidator.FORMATTER,
                    LocalDateTimeFormatValidator.FORMATS_ACCEPTED.toString());
        }

        public String formatName() {
            return "local-date-time";
        }
    }
}
