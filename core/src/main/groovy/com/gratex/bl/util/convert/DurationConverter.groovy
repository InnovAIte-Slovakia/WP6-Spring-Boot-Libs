package com.gratex.bl.util.convert

import groovy.transform.CompileStatic
import org.springframework.stereotype.Component

import java.time.Duration

@Component
@CompileStatic
class DurationConverter extends Converter<Duration> {

    DurationConverter() {
        super(Duration)
    }

    @Override
    Duration convert(String v) {
        Duration.parse(v)
    }
}
