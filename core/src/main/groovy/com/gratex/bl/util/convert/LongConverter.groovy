package com.gratex.bl.util.convert

import groovy.transform.CompileStatic
import org.springframework.stereotype.Component

@Component
@CompileStatic
class LongConverter extends Converter<Long>{

    LongConverter() {
        super(Long)
    }

    @Override
    Long convert(String v) {
        Long.parseLong(v)
    }
}
