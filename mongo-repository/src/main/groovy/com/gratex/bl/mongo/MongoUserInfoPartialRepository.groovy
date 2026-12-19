package com.gratex.bl.mongo

import com.gratex.bl.interfaces.security.LoginCode
import com.gratex.bl.interfaces.security.UserInfoRepository
import com.gratex.bl.model.EntityModel
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic

@CompileStatic
class MongoUserInfoPartialRepository extends MongoEnumPartialCacheRepository implements UserInfoRepository {
    MongoUserInfoPartialRepository(EntityModel modelBean) {
        super(modelBean)
    }

    @Override
    void onDataChanged (PersistAction action, MapExt entity) {
        super.onDataChanged(action,entity)
        //explicitly release derived login code cache
        enumCacheService.release(LoginCode.class.simpleName)
    }
}