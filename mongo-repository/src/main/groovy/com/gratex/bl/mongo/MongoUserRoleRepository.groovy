package com.gratex.bl.mongo

import com.gratex.bl.interfaces.security.SecurityPrivilege
import com.gratex.bl.interfaces.security.UserRoleRepository
import com.gratex.bl.model.EntityModel
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic


@CompileStatic
class MongoUserRoleRepository extends MongoEnumFullCacheRepository implements UserRoleRepository {

    MongoUserRoleRepository(EntityModel modelBean) {
        super(modelBean)
    }

    @Override
    void onDataChanged (PersistAction action, MapExt entity) {
        super.onDataChanged(action,entity)
        //explicitly release derived security privilege cache
        enumCacheService.release(SecurityPrivilege.class.simpleName)
    }
}