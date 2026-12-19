package com.gratex.bl.util.convert

import groovy.transform.CompileStatic
import org.springframework.stereotype.Component

import java.time.LocalDateTime

@Component
@CompileStatic
class LocalDateTimeConverter extends Converter<LocalDateTime> {

    LocalDateTimeConverter() {
        super(LocalDateTime)
    }

    @Override
    LocalDateTime convert(String v) {
        LocalDateTime.parse(v)
    }
}
