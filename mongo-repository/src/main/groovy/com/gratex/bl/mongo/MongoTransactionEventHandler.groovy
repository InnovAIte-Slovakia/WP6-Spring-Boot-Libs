package com.gratex.bl.mongo
/**
 *
 */

/*
@Component
@CompileStatic
class MongoTransactionEventHandler implements RepositoryEventHandler{

   // private static FrameworkException staleUpdateException = new FrameworkException(ApplicationExceptions.STALE_CHECK_ERROR)

    @Autowired
    ApplicationContext applicationContext

    protected void beforePersist (EntityContext parentCtx, String entityId, MapExt entity, MapExt original,
                                  MongoEntityRepository repository, EntityManager manager) {
        CoreEventContext ctx = new CoreEventContext(
                transactionContext: parentCtx.transactionContext,
                entity: entity,
                entityId: entityId,
                original: original,
                meta: repository.model(),
                repository: repository,
                allBlocked: true
        )
        repository.beforePersist(ctx)
    }

    @Override
    void eval(MapExt event, EntityContext ctx) {

        Map params = (Map) event.parameters
        MongoEntityRepository repo = (MongoEntityRepository) applicationContext.getBean((String) params.repository)
        EntityManager manager = ctx.transactionContext.entityManager
        RepositoryManager repositoryManager = manager.repositoryManager(repo)
        String action = (String)params.action
        switch ( action ) {

            case 'create':
                //TODO: deserialize params by repo.model()

                Map paramsEntity = (Map) params.entity
                MapExt entity = paramsEntity instanceof MapExt ?
                        (MapExt) paramsEntity :
                        repo.convertByModel(paramsEntity, ctx.transactionContext)

                String entityId = repo.entityId(entity)

                beforePersist(ctx, entityId, entity, null, repo, manager)
                repo.setNewRevisionId(entity, ctx.transactionContext)
                repo.insertOne(entity, event.objectId('eventId'), ctx.transactionContext)
                //must be in bulk mode, no mongo exception is expected
                if (!params.containsKey('pending'))
                    repositoryManager.commitTracked(entityId)
                //             repo.addSubmitEvent(entity, ctx.transactionContext)
                break
            case 'update': //here is update
                String entityId = params.entityId
                MapExt entity = repo.findByEntityId(entityId)
                        .validityFilter(false)
                        .securityFilter(false)
                        .caching(true)
                        .trackChanges(true).first()
                if (entity == null)
                    return  // case entity was deleted

                Map diffParam = (Map) params.diff
                MapExt diff = repo.convertByModel(diffParam, ctx.transactionContext)

                //FIX: diff is changed in merge process, _keys are removed thus effecting entity in cache
                MapUtils.merge(entity, CloneUtils.clone(diff), repo.model())
                MapExt original = repo.original(entity,ctx.transactionContext)

                beforePersist(ctx, entityId, entity, original, repo, manager)

                if (entity.is(ctx.entity))
                    return //this is special case of recursive event, we should skip physical write. It will be handled by event service

                //Magic with revision Ids due to multiple updates on the same entity,
                // backup original , set the last revision Id from entity. set new revision Id, make update diff, restore original
                Map revision = (Map) original.'_revision'
                def originalRevisionId = revision.revisionId
                revision.revisionId = repo.revisionId(entity)

                repo.setNewRevisionId(entity, ctx.transactionContext)
                repo.updateOne(entity, original, event.objectId('eventId'),
                        RevisionUtils.isValid(entity), ctx.transactionContext)
                revision.revisionId = originalRevisionId
                if (!params.containsKey('pending'))
                    repositoryManager.commitTracked(entityId)
                break
            case 'delete':
                String entityId = (String) params.entityId
                MapExt entity = repo.findByEntityId(entityId)
                        .validityFilter(false)
                        .securityFilter(false)
                        .caching(true)
                        .trackChanges(true).first()
                if (entity == null)
                    return  // case entity was deleted

                repo.deleteOne(entity, event.objectId('eventId'), ctx.transactionContext)
                break
        }
    }

    @Override
    boolean isRealTime() {
        return true
    }
}
*/