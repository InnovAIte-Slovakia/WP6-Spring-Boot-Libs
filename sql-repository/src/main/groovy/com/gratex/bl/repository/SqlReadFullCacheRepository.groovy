package com.gratex.bl.repository

import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.cache.EnumCacheService
import com.gratex.bl.interfaces.persistence.EntityFinder
import com.gratex.bl.interfaces.service.FindOptions
import com.gratex.bl.model.EntityModel
import com.gratex.bl.object.MapExt
import com.gratex.bl.utils.Traversable
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired

import java.util.function.Consumer

@CompileStatic
class SqlReadFullCacheRepository extends SqlReadRepository implements AbstractEnumFullCacheRepository {

    @Autowired
    EnumCacheService enumCacheService

    SqlReadFullCacheRepository(EntityModel modelBean) {
        super(modelBean)
    }

    @Override
    EntityFinder findDb() {
        return super.find()
    }

    @Override
    Traversable<MapExt> load() {
        return new Traversable<MapExt>(){
            @Override
            void forEach(Consumer<? super MapExt> block) {
                TransactionContext tctx = tctx()
                doLoad().forEach(row -> {
                    applyReadRules(row, new FindOptions(), tctx)
                    block.accept(row)
                })
            }
        }
    }

    @Override
    boolean loadAfterRelease() {
        return false
    }

    @Override
    boolean transactionContextLookup() {
        return false
    }

    @Override
    void afterPropertiesSet() {
        super.afterPropertiesSet()
        typedEnumCache = enumCacheService.register(this)
    }
}
