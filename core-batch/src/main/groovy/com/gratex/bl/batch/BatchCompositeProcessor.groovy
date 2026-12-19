package com.gratex.bl.batch

import com.gratex.bl.events.graph.IStage
import com.gratex.bl.events.graph.IStageProcessor
import com.gratex.bl.util.CloneUtils
import com.gratex.bl.utils.Pair
import groovy.transform.CompileStatic

import java.util.concurrent.CompletableFuture

@CompileStatic
abstract class BatchCompositeProcessor extends BatchProcessor implements IStageProcessor {

    /**
     * executes business logic per entity id
     * @param context contains entityId (provided by framework) and other job params provided when job started
     *
     */
    CompletableFuture compose(Map ctx) {
        graph(ctx).start(ctx)
    }

    IStage graph(Map ctx) {
        IStage stage = graph()
        if ( stage != null )
            return stage
        return null
    }

    IStage graph() {
        return null
    }

    @Override
    Runnable startInternal(Map context) {
  //      Lock lock = lockManager.getLock(beanName)

        //test if night batch is already running
        runTask( () -> {
            try {
                SkipReason skipReason = handleCanBatchBegin(context)

                if ( skipReason != null ) {
                    return
                }

                skipReason = createBatchInstance(context)
                if ( skipReason != null ) {
                    return
                }
                Map contextChildren = CloneUtils.clone(context)
                contextChildren.parentInstanceId = context.batchInstanceId
                contextChildren.batchId = this.beanName
                contextChildren.remove('batchInstanceId')

                CompletableFuture cf = this.compose( (Map) contextChildren)
                cf.get() //waits for execution
                finalizeBatch(context, null)
            } catch (Throwable failure) {
                if(isNonFatal(failure)) {
                    finalizeBatch(context, failure)
                }
                throw failure
            }


        })

    }

    /**
     * executes business logic per entity id
     * @param context contains entityId (provided by framework) and other job params provided when job started
     *
     */
    void handle(Map context) {}

    @Override
    void stop() {
        IStage stage = graph()
        if ( stage != null ) {
            List<Pair<String, IStage<?>>> beans = stage.flattenWithName()
            for (pair in beans) {
                cronCoordinator.stop(pair.left())
                log.warn("Batch composite processor $beanName stop child bean ${pair.left()}")
            }
        }
        super.stop()
        log.warn("Batch composite processor $beanName stopped all beans")
    }

}
