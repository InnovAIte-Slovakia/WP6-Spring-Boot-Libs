package com.gratex.bl.controller;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;


@FunctionalInterface
public interface CsvTransform {
    /** return types : String, Boolean, Number */
    Object convert(List<String> path, String value);

    static BigDecimal defaultLocaleDecimal(String num, Locale locale) {
        try {
            NumberFormat nf = NumberFormat.getInstance(locale);
            DecimalFormat df = (DecimalFormat) nf;
            df.setParseBigDecimal(true);
            return (BigDecimal) df.parse(num);
        } catch (Exception e) {
            throw new RuntimeException("decimal value cannot be parsed: " + num , e);
        }
    }

    static BigDecimal safeConvertDecimal(String num, Locale locale) {
        try {
            if ( num == null || num.trim().isEmpty() )
                return BigDecimal.ZERO;

            return defaultLocaleDecimal(num, locale);
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

    static LocalDate toIsoDate(String date, List<DateTimeFormatter> patternFrom ){
        //skip everything after space, many csv contains time even if it is date
        int spaceIndex = date.indexOf(' ');
        if ( spaceIndex > 0)
            date = date.substring(0,spaceIndex);

        for(DateTimeFormatter p : patternFrom) {
            try { return LocalDate.parse(date, p); }
            catch (Exception exception) {}
        }
        throw new RuntimeException("Failed to convert date: " + date);
    }

    static LocalTime toIsoTime(String date, List<DateTimeFormatter> patternFrom ){
        for(DateTimeFormatter p : patternFrom) {
            try { return LocalTime.parse(date, p); }
            catch (Exception exception) {}
        }
        throw new RuntimeException("Failed to convert time: " + date);
    }

    static LocalDateTime toIsoDateTime(String date, List<DateTimeFormatter> patternFrom){
        for(DateTimeFormatter p : patternFrom) {
            try { return LocalDateTime.parse(date, p); }
            catch (Exception exception) {}
        }
        throw new RuntimeException("Failed to convert date time: " + date);
    }

    static Boolean defaultLocaleBoolean(String value, List<String> booleanTrueStrings){
        //TODO: xls will probably save boolean in local translated value, like 'ANO'
        return booleanTrueStrings.contains( value.toLowerCase());
    }


}