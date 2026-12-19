package com.gratex.bl.util.convert

import groovy.transform.CompileStatic

@CompileStatic
abstract class Converter<T> {
    final Class<T> cls

    Converter(Class<T> cls) {
        this.cls = cls
    }

    abstract T convert(String v)
}
