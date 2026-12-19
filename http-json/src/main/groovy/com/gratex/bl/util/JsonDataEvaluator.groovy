// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.util

import com.gratex.bl.dsl.DslObject
import com.gratex.bl.exception.FrameworkException
import com.gratex.bl.exception.InlineExceptionCode
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.persistence.BulkOptions
import com.gratex.bl.interfaces.persistence.CoreClientFactory
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.persistence.EntityVersionedRepository
import com.gratex.bl.json.mapper.JsonGenericReadMapper
import com.gratex.bl.object.MapExt
import com.gratex.bl.service.JsonEntityService
import com.gratex.bl.sql.SpecificSqlQueryUtils
import com.mongodb.client.MongoCollection
import com.mongodb.client.model.Filters
import com.mongodb.client.model.Sorts
import groovy.json.JsonSlurper
import groovy.transform.CompileStatic
import org.bson.BsonDocument
import org.springframework.context.ApplicationContext
import org.springframework.context.ApplicationContextAware
import org.springframework.stereotype.Component

@CompileStatic
@Component
class JsonDataEvaluator implements ApplicationContextAware {
    ApplicationContext applicationContext



    void evalJsonDataResource(String path ) {
        // this try catch is need since validation rule/db persist may throw an exception and
        // we need the information on which resource we have failed
        try {
            def object = this.class.getResourceAsStream(path).withCloseable { InputStream inputStream ->

                JsonSlurper jsonSlurper = new JsonSlurper()
                jsonSlurper.parse(inputStream, 'UTF-8')
            }

            Assert.isInstanceOf(Map, object)?.message('Json data file must contain object')
            Map map = (Map) object
            def dataField = map.data

            //TODO: implement after import query execution

            Assert.notNull(dataField)?.message('Json data file must contain data field')
            Assert.isInstanceOf(List, dataField)?.message('Json data file must contain data array')

            List data = (List) dataField

            def serviceField = map.service
            Assert.isInstanceOf(String, serviceField)?.message('Json data file must contain repository field with bean name')

            JsonEntityService service = applicationContext.getBean((String) serviceField, JsonEntityService)
            CoreClientFactory coreClientFactory = applicationContext.getBean(CoreClientFactory)
            TransactionContext tctx = service.tctx()
            EntityRepository repository = service.repository

            JsonGenericReadMapper genericMapper = new JsonGenericReadMapper()

            tctx.bulk(new BulkOptions().bulkSize(100000), () -> {

                def flags = map.flags
                String asUser = map.asUser
                if (asUser != null)
                    tctx.currentUser = asUser

                def importedOnly = false
                if (flags instanceof Map) {
                    Map flagsMap = (Map) flags
                    if (flagsMap.initialOnly == true) {
                        long count = repository.find().count()
                        if (count > 0)
                            return
                    }

                    if (flagsMap.force == true) {
                        DslObject repoModel = repository.model()
                        MongoCollection col = coreClientFactory.getCollection(repository.collectionName, repoModel)
                        if (repoModel.json)
                            col.deleteMany(new BsonDocument())
                        else {
                            SpecificSqlQueryUtils.dropCreate(col)
                            repository.processIndexes()
                        }
                        for (item in data) {
                            if (item instanceof Map) {
                                genericMapper.apply(tctx, item, repository.model())
                                MapExt mapExt = MapExt.create(repository.model(), item)

                                String entityId = repository.entityId(mapExt)
                                String entityIdField = repository.entityIdField()
                                item.remove(entityIdField)

                                service.create(mapExt, ctx -> {
                                    MapExt ent = ctx.entity
                                    if (entityId != null)
                                        ent.put(entityIdField, entityId)
                                    ent
                                })

                            }
                        }

                        return
                    }

                    if (flagsMap.importedOnly == true) {
                        importedOnly = true
                    }
                }

                data.each ( item -> {
                    if (item instanceof Map) {
                        genericMapper.apply(tctx, item, repository.model())
                        MapExt mapExt = MapExt.create(repository.model(), item)

                        String entityId = repository.entityId(mapExt)
                        String entityIdField = repository.entityIdField()
                        item.remove(entityIdField)

                        MapExt entity

                        if ( entityId == null ) {
                            if ( repository instanceof EntityVersionedRepository) {
                                def repo = (EntityVersionedRepository)repository

                                String groupCode = repo.versionGroupId(mapExt)
                                Assert.notNull( groupCode)?.message('Json data file [' + path + '] must contain group ID in data items: ' + item.toString())

                                entity = repo.find(
                                        Filters.and(Filters.eq(repo.versionGroupIdField(), groupCode ),
                                                Filters.exists('_revision.modified.user', false ))
                                ).sort ( Sorts.descending(repo.versionIntervalField() + '.from' )).first()
                                if ( entity != null) {
                                    entityId = repo.entityId(entity)
                                    Assert.notNull( entityId)?.message('Json data file [' + path + '] must contain entity ID in data items: ' + item.toString())
                                } else {
                                    if ( repo.find(Filters.eq(repo.versionGroupIdField(), groupCode )).count () > 0 )
                                        return
                                }
                            } else
                                Assert.notNull( entityId)?.message('Json data file [' + path + '] must contain entity ID in data items: ' + item.toString())
                        } else
                            entity = repository.getByEntityId(entityId)

                        String modifiedUser = ((Map) ((Map) entity?._revision)?.modified)?.user
                        if (entity != null && (!importedOnly || modifiedUser == null)) {
                            service.update(entityId, mapExt)
                        } else if (entity == null) {
                            service.create(mapExt, ctx -> {
                                MapExt ent = ctx.entity
                                if (entityId != null)
                                    ent.put(entityIdField, entityId)
                                ent
                            })
                        }
                    }
                })
            })
        } catch (Exception ex) {
            throw new FrameworkException(InlineExceptionCode.exceptionCode("Failed to evaluate json data resource on path: {0}"), ex, path)
        }
    }
}
