package com.gratex.bl.util.convert

import groovy.transform.CompileStatic
import org.springframework.stereotype.Component

@Component
@CompileStatic
class BooleanConverter extends Converter<Boolean> {

    BooleanConverter() {
        super(Boolean)
    }

    @Override
    Boolean convert(String v) {
        Boolean.parseBoolean(v)
    }
}
