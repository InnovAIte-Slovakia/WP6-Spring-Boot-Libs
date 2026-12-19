package com.gratex.bl.controller

import com.gratex.bl.dsl.DslModelItem
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.dsl.DslProperty
import com.gratex.bl.dsl.DslType
import groovy.transform.CompileStatic

import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@CompileStatic
class CsvModelTransform implements CsvTransform {
    DslObject model
    Locale locale
    Locale numberLocale

    List<DateTimeFormatter> datePattern
    List<DateTimeFormatter> dateTimePattern
    List<DateTimeFormatter> timePattern

    List<String> booleanTrueStrings = ['true']
    boolean treatUnknownValuesAsNull

    CsvModelTransform(DslObject model, Locale locale) {
        this.model = model
        this.locale = locale

        this.datePattern = [
                DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT).withLocale(locale),
                DateTimeFormatter.ISO_DATE,
        ]
        this.dateTimePattern = [
                DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT, FormatStyle.SHORT).withLocale(locale),
                DateTimeFormatter.ISO_DATE_TIME,
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSSSSS")
        ]
        this.timePattern = [
                DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale),
                DateTimeFormatter.ISO_TIME,
        ]
    }

    static boolean isBlank(CharSequence self) {
        if (null == self) {
            return true
        }

        return self.toString().matches("\\s*")
    }

    /** return types : String, Boolean, Number */
    Object convert(List<String> path, String value) {
        if ( isBlank(value))
            return null

        value = value.trim()

        DslModelItem meta = model.path( path.join('.'))
        try {
            if (meta instanceof DslProperty) {
                switch (meta.type) {
                    case DslType.Int:
                        return Integer.parseInt(value)
                    case DslType.Long:
                        return Long.parseLong(value)
                    case DslType.Currency:
                    case DslType.Decimal:
                        return CsvTransform.defaultLocaleDecimal(value, numberLocale?:locale)
                    case DslType.Date:
                        return CsvTransform.toIsoDate(value, datePattern)
                    case DslType.Datetime:
                        return CsvTransform.toIsoDateTime(value, dateTimePattern)
                    case DslType.DatetimeOffset:
                        return CsvTransform.toIsoDateTime(value, dateTimePattern)
                    case DslType.Time:
                        return CsvTransform.toIsoTime(value,timePattern)
                    case DslType.Boolean:
                        return CsvTransform.defaultLocaleBoolean(value, booleanTrueStrings)
                }
            }
        } catch ( Exception ex) {
            if ( treatUnknownValuesAsNull)
                return null
            else
                throw ex
        }
        return value
    }

}