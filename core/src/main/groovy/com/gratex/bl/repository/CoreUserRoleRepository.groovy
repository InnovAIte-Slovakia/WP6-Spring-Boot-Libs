package com.gratex.bl.repository


import com.gratex.bl.interfaces.security.UserRoleRepository
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic

@CompileStatic
class CoreUserRoleRepository extends CoreEnumFullCacheRepository implements UserRoleRepository {
    CoreUserRoleRepository(EntityModel modelBean) {
        super(modelBean)
    }
}
