package com.gratex.bl.util.convert

import groovy.transform.CompileStatic
import org.springframework.stereotype.Component

@Component
@CompileStatic
class BigIntegerConverter extends Converter<BigInteger> {

    BigIntegerConverter() {
        super(BigInteger)
    }

    @Override
    BigInteger convert(String v) {
        new BigInteger(v)
    }
}
