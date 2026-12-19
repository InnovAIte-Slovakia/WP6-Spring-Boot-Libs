package com.gratex.bl.mongo

import com.gratex.bl.interfaces.cache.CacheIndex
import com.gratex.bl.interfaces.cache.EnumCacheService
import com.gratex.bl.model.EntityModel
import com.gratex.bl.object.MapExt
import com.gratex.bl.repository.AbstractEnumCacheRepository
import groovy.transform.CompileStatic
import org.springframework.beans.factory.InitializingBean
import org.springframework.beans.factory.annotation.Autowired


@CompileStatic
abstract class MongoEnumCacheRepository extends MongoEntityRepository implements AbstractEnumCacheRepository, InitializingBean {

    @Autowired
    EnumCacheService enumCacheService

    MongoEnumCacheRepository(EntityModel modelBean )  {
        super(modelBean)
    }

    @Override
    void afterPropertiesSet() {
        super.afterPropertiesSet()
        typedEnumCache = enumCacheService.register(this)
    }

    @Override
    List<CacheIndex<MapExt,Object>> indexes() {
        return model().cacheIndexes()
    }

    @Override
    void onDataChanged ( PersistAction action , MapExt entity) {
        super.onDataChanged(action, entity)
        typedEnumCache.release()
    }

}
