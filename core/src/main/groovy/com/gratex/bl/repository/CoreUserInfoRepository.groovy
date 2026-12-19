package com.gratex.bl.repository

import com.gratex.bl.interfaces.security.UserInfoRepository
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic

@CompileStatic
class CoreUserInfoRepository extends CoreEnumFullCacheRepository implements UserInfoRepository {
    CoreUserInfoRepository(EntityModel modelBean) {
        super(modelBean)
    }
}
