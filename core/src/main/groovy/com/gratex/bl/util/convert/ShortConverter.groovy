package com.gratex.bl.util.convert

import groovy.transform.CompileStatic
import org.springframework.stereotype.Component

@Component
@CompileStatic
class ShortConverter extends Converter<Short> {

    ShortConverter ( ) {
        super(Short)
    }

    @Override
    Short convert(String v) {
        Short.parseShort(v)
    }
}