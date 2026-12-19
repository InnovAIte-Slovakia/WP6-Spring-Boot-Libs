package com.gratex.bl.mongo


import com.gratex.bl.model.EntityModel
import com.gratex.bl.repository.AbstractEnumPartialCacheRepository
import groovy.transform.CompileStatic

@CompileStatic
class MongoEnumPartialCacheRepository extends MongoEnumCacheRepository implements AbstractEnumPartialCacheRepository {

    MongoEnumPartialCacheRepository(EntityModel modelBean) {
        super(modelBean)
    }

}
