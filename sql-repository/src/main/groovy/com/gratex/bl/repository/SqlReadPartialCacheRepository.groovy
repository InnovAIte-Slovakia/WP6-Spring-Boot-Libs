package com.gratex.bl.repository


import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic

@CompileStatic
class SqlReadPartialCacheRepository extends SqlReadRepository implements AbstractEnumPartialCacheRepository {

    SqlReadPartialCacheRepository(EntityModel modelBean) {
        super(modelBean)
    }

}
