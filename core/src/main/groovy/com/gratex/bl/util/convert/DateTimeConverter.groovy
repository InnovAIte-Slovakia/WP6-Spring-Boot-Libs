package com.gratex.bl.util.convert

import groovy.transform.CompileStatic
import org.springframework.stereotype.Component

import java.time.ZonedDateTime

@Component
@CompileStatic
class DateTimeConverter extends Converter<ZonedDateTime> {

    DateTimeConverter() {
        super(ZonedDateTime)
    }

    @Override
    ZonedDateTime convert(String v) {
        ZonedDateTime.parse(v)
    }
}
