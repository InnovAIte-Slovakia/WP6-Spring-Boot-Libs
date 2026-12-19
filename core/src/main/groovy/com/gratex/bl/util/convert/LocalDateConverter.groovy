package com.gratex.bl.util.convert

import groovy.transform.CompileStatic
import org.springframework.stereotype.Component

import java.time.LocalDate

@Component
@CompileStatic
class LocalDateConverter extends Converter<LocalDate> {

    LocalDateConverter() {
        super(LocalDate)
    }

    @Override
    LocalDate convert(String v) {
        LocalDate.parse(v)
    }
}
