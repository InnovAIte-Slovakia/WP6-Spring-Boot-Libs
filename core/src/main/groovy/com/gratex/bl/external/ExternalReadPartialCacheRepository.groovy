package com.gratex.bl.external

import com.gratex.bl.interfaces.cache.CacheIndex
import com.gratex.bl.model.EntityModel
import com.gratex.bl.object.MapExt
import com.gratex.bl.repository.AbstractEnumPartialCacheRepository
import groovy.transform.CompileStatic

@CompileStatic
abstract class ExternalReadPartialCacheRepository extends ExternalReadRepository implements AbstractEnumPartialCacheRepository {

    ExternalReadPartialCacheRepository(EntityModel modelBean) {
        super(modelBean)
    }
    @Override
    boolean isValid(MapExt entity) {
        return true
    }

    @Override
    List<CacheIndex<MapExt,Object>> indexes() {
        return model().cacheIndexes()
    }

}
