package com.gratex.bl.repository

import com.gratex.bl.interfaces.persistence.EnumFullCacheVersionedRepository
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic

@CompileStatic
class CoreEnumFullCacheVersionedRepository extends CoreEnumFullCacheRepository
        implements AbstractEnumFullCacheVersionedRepository, EnumFullCacheVersionedRepository {

    CoreEnumFullCacheVersionedRepository() {
        this(null)
    }

    CoreEnumFullCacheVersionedRepository(EntityModel modelBean) {
        super(modelBean)
    }

    @Override
    void afterPropertiesSet() {
        super.afterPropertiesSet()
        initModel(model)
     }

/*    @Override
    String getTag(MapExt entity) {
        return null
    }*/

}
