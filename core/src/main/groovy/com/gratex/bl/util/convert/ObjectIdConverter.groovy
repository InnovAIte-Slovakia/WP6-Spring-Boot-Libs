package com.gratex.bl.util.convert

import groovy.transform.CompileStatic
import org.bson.types.ObjectId
import org.springframework.stereotype.Component

@Component
@CompileStatic
class ObjectIdConverter extends Converter<ObjectId> {

    ObjectIdConverter() {
        super(ObjectId)
    }

    @Override
    ObjectId convert(String v) {
        new ObjectId(v)
    }

}
