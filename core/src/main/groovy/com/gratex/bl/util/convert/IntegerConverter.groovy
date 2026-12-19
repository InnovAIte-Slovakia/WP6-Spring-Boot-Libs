package com.gratex.bl.util.convert

import groovy.transform.CompileStatic
import org.springframework.stereotype.Component

@Component
@CompileStatic
class IntegerConverter extends Converter<Integer> {

    IntegerConverter() {
        super(Integer)
    }

    @Override
    Integer convert(String v) {
        Integer.parseInt(v)
    }
}