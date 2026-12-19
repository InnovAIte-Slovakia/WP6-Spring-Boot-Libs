package com.gratex.bl.config

import com.gratex.bl.controller.*
import com.gratex.bl.mongo.*
import com.gratex.bl.repository.CoreEnumFullCacheRepository
import com.gratex.bl.repository.CoreEnumFullCacheVersionedRepository
import com.gratex.bl.service.JsonSchemaEntityService
import com.gratex.bl.service.JsonSchemaWorkflowService
import com.gratex.bl.util.Assert
import org.springframework.beans.factory.config.RuntimeBeanReference
import org.springframework.beans.factory.groovy.GroovyBeanDefinitionReader

class RestMongoConfigDsl {
    static RuntimeBeanReference ref ( String beanName ) {
        new RuntimeBeanReference(beanName)
    }

    static void apply (def mc, Map config , List<String> moduleList = null){
        GroovyBeanDefinitionReader reader = mc.beans.owner

        config.each { name, item ->

            def repository = item.repository
            def post = item.post

            Assert.isTrue(repository != null || post != null)?.message( "repository or post service is mandatory for config ${name}" )

            if (post != null) {
                Object[] args = [
                        JsonPostRestController,
                        post.service,
                        {
                            permissions = post.permissions
               //             doc = post.doc
                            modules = moduleList
                        }
                ]

                def beanName = post.url
                reader.invokeMethod(beanName, args )
            }
            if (repository == null)
                return

            def repoName = "${name}Repository"
            def repo

            Boolean versioned = repository.versioned
            Boolean view = repository.view

            // MongoDB Repository
            if (repository.collection) {
                repo = new RuntimeBeanReference(repoName)
                def repoClass // default
                if ( view)
                    repoClass = MongoViewRepository
                else if ( versioned ) {
                    repoClass = MongoEntityVersionedRepository
                    if (repository.cached) {
                        repoClass = repository.partial ? MongoEnumPartialCacheVersionedRepository
                                : MongoEnumFullCacheVersionedRepository
                    }
                } else {
                    repoClass = MongoEntityRepository
                    if (repository.cached) {
                        repoClass = repository.partial ? MongoEnumPartialCacheRepository
                                : MongoEnumFullCacheRepository
                    }
                }

                Object[] args = [
                        repoClass,
                        repository.model.bean,
                        {
                            collection = repository.collection; repositoryId = name
                            extensionBean = (repository.extensionBean) ?: (repository.extension?.bean)
                            resourceBundles = repository.resourceBundles
                            historyRetention = repository.historyRetention
                            connectionName = repository.connection
                            modelPath = repository.modelPath
                            requiredProjection = repository.requiredProjection

                            modules = moduleList
                            filter = repository.filter
                            if (repository.allowChanges)
                                allowChanges = true
                            if (repository.enableSchemaEnum)
                                enableSchemaEnum = true
                            if (repository.batchPageSize)
                                batchPageSize = repository.batchPageSize
                            if (repository.batchSkipHistory)
                                batchSkipHistory = repository.batchSkipHistory
                            if (repository.externalModel)
                                externalModel = repository.externalModel
                            if (repository.queryMaxLimit)
                                queryMaxLimit = repository.queryMaxLimit
                            if (repository.createIndexes == false )
                                createIndexes = false
                            if (repository.bulkInsertSize)
                                bulkInsertSize = repository.bulkInsertSize
                            if (repository.deleteAsInvalidate == true ) {
                                deleteAsInvalidate = repository.deleteAsInvalidate
                            }

                        }
                ]

                reader.invokeMethod(repoName , args )
            }
            // memory repository where data are defined in root or on enum path in model
            else if (repository.enumPath || repository.memory ) {
                repo = new RuntimeBeanReference(repoName)
                def repoClass = versioned ? CoreEnumFullCacheVersionedRepository
                        : CoreEnumFullCacheRepository // default

                Object[] args = [
                        repoClass,
                        repository.model?.bean,
                        {
                            enumPath = repository.enumPath
                            parentRepository =  repository.parent?
                               new RuntimeBeanReference( "${repository.parent}Repository"):null
                            extensionBean = (repository.extensionBean) ?: (repository.extension?.bean)
                            resourceBundles = repository.resourceBundles
                            exportData = !!repository.exportData
                            filter = repository?.filter
                            repositoryId = name
                            modules = moduleList
                        } // because of enum cache unique id
                ].findAll{it != null}

                reader.invokeMethod(repoName , args )

            }
            // external repository already created
            else if (repository.bean != null) {
                repo = repository.bean
            } else {
                throw new IllegalArgumentException("repository not defined correctly for: ${name}" )
            }

            def serviceClass = JsonSchemaEntityService
            def serviceName = "${name}Service"
            def svc = new RuntimeBeanReference(serviceName)
            def service = item.service

            // Service
            if (!service) {

                Object[] args = [
                        serviceClass,
                        repo, {
                            modules = moduleList
                        }
                        ]

                reader.invokeMethod(serviceName, args)
            } else {
                if (service.bean != null) {
                    svc = service.bean
                }
                else {
                    if (service.workflow) {
                        serviceClass = JsonSchemaWorkflowService
                    }
                    Object[] args = [
                            serviceClass,
                            repo,
                            {
                                modelCreateBean = service.create?.model?.bean
                                modelUpdateBean = service.update?.model?.bean
                                modelGetBean = service.get?.model?.bean
                                modelBean = service.model?.bean
                                modules = moduleList
                                if (service.subEntityProperty) {
                                    subEntityProperty = service.subEntityProperty
                                }
                                if (service.rqlMatchFields) {
                                    rqlMatchFields = service.rqlMatchFields
                                }
                                if (service.rqlDefaultProjection) {
                                    rqlDefaultSelect = service.rqlDefaultProjection
                                }
                                extensionBean = service.extensionBean
                                if (service.workflow) {
                                    workflowModelBeans = service.workflow
                                }
                                if (service.subWorkflows) {
                                    subWorkflowModelBeans = service.subWorkflows
                                }
                            }

                    ]
                    reader.invokeMethod(serviceName, args)
                }
            }
            // Controller if defined
            def controller = item.controller
            if (controller ) {
                def urls = controller.url
                Assert.notNull(urls)?.message( "urls is mandatory in controller config ${name}" )

                if (!!!(urls instanceof List)) {
                    urls = [urls]
                }

                urls.each { urlItem ->
                    String url = urlItem.toString().replaceAll(/^\/|\/$/, '')

                    def documentation = controller.doc
                    Class controllerClass = null

                    if (service?.workflow) {
                        if  (controller.delete )
                            controllerClass = versioned ?
                                    (Class) (controller.dms ? JsonVersionedWorkflowDmsRestDeleteController.class : JsonVersionedWorkflowRestDeleteController.class) :
                                    (Class) (controller.dms ? JsonWorkflowDmsRestDeleteController.class : JsonWorkflowRestDeleteController.class)
                        else
                            controllerClass =  versioned ?
                                    (Class) (controller.dms ? JsonVersionedWorkflowDmsRestController.class : JsonVersionedWorkflowRestController.class) :
                                    (Class) (controller.dms ? JsonWorkflowDmsRestController.class : JsonWorkflowRestController.class)
                    } else if (controller.write) {
                        if  (controller.delete )
                            controllerClass = versioned ?
                                    (Class) (controller.dms ? JsonVersionedEntityDmsRestDeleteController.class : JsonVersionedEntityRestDeleteController.class) :
                                    (Class) (controller.dms ? JsonEntityDmsRestDeleteController.class : JsonEntityRestDeleteController.class)
                        else
                            controllerClass = versioned ?
                                    (Class) (controller.dms ? JsonVersionedEntityDmsRestController.class : JsonVersionedEntityRestController.class):
                                    (Class) (controller.dms ? JsonEntityDmsRestController.class : JsonEntityRestController.class)
                    } else if (controller.updateOnly) {
                        controllerClass = JsonEntityRestUpdateController.class
                    } else {
                        controllerClass = versioned?
                                (Class) (controller.dms ? JsonVersionedEntityDmsRestReadController.class : JsonVersionedEntityRestReadController.class):
                                (Class) (controller.dms ? JsonEntityDmsRestReadController.class : JsonEntityRestReadController.class)
                    }

                    Object[] args = [
                            controllerClass,
                            svc,
                            {
                                permissions = controller.permissions
                                parentProperty = controller.parentProperty
                                doc = documentation
                                modules = moduleList
                            }
                    ]
                    reader.invokeMethod(url, args)

                }
            }
        }
    }
}
