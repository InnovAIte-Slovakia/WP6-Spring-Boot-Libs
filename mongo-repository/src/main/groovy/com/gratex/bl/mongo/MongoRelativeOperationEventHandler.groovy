package com.gratex.bl.mongo
/**
 *
 */
/*
@Component
@CompileStatic
class MongoRelativeOperationEventHandler implements RepositoryEventHandler{

    private static FrameworkException staleUpdateException = new FrameworkException(ApplicationExceptions.STALE_CHECK_ERROR)

    @Override
    void eval(MapExt event, EntityContext ctx) {

        Map params = (Map) event.parameters
        // process inc, mul and remove event in one write

        //TODO: relative operation optimization, squeeze inc operations. Take bulkOptions merge relative operations, create command only in flush method
        UpdateResult updateResult = ((MongoEntityRepository) ctx.repository).relativeOperationOne(
                (String) params.operation,
                ctx.entity, event,
                (Map) params.data, ctx.transactionContext)

        RepositoryManager repoMan = ctx.transactionContext.entityManager.repositoryManager(ctx.repository)
        if (updateResult != null && updateResult.modifiedCount < 1) {
            //stale update error is common in multi-threading environment, so skip error from exception log
            repoMan.rollbackTracked(ctx.entityId)
            throw staleUpdateException
        } else {
            repoMan.commitTracked(ctx.entityId)
            ctx.set('eventsProcessed', true)
        }
    }

    @Override
    boolean isOrdered() {
        return false
    }

    @Override
    boolean isEager() {
        return false
    }

    @Override
    boolean isRealTime() {
        return false
    }

}
*/
