package com.gratex.bl.util.convert

import groovy.transform.CompileStatic
import org.springframework.stereotype.Component

@Component
@CompileStatic
class BigDecimalConverter extends Converter<BigDecimal> {

    BigDecimalConverter() {
        super(BigDecimal)
    }

    @Override
    BigDecimal convert(String v) {
        new BigDecimal(v)
    }
}
