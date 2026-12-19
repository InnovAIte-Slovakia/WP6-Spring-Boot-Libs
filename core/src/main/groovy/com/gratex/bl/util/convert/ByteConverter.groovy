package com.gratex.bl.util.convert

import groovy.transform.CompileStatic
import org.springframework.stereotype.Component

@Component
@CompileStatic
class ByteConverter extends Converter<Byte> {

    ByteConverter() {
        super(Byte)
    }

    @Override
    Byte convert(String v) {
        Byte.parseByte(v)
    }
}
