package com.gratex.bl.batch

import com.gratex.bl.interfaces.RuleContext
import com.gratex.bl.model.CoreEntity
import com.gratex.bl.model.EntityModel
import com.gratex.bl.model.ErrorModel
import com.gratex.bl.model.EventInterface
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@Component
@CompileStatic
class BatchInstance extends EntityModel {

    @Autowired
    CoreEntity coreEntity

    @Autowired
    ErrorModel errorModel

    @Autowired
    EventInterface eventInterface

    @Override
    def init() {
        from(coreEntity.model, eventInterface.model, object([
                batchId : string().required().name('Batch type').description('Batch type identifier'),
                started : dateTime().name('Batch start time').description('Batch start time'),
                finished: dateTime().name('Batch finished time').description('Batch finished time'),
                duration: duration().name('Batch duration').description('Batch execution duration'),
                status  : string().ref([
                        [code: "running", name: "Running"],
                        [code: "failed", name: "Failed"],
                        [code: "completed", name: "Completed"]
                ]).name('Batch status').description('Batch current status'),
                error   : from(errorModel.model),
                parent  : string().ref("batchInstanceRepository")
                        .name('Batch parent id').description('Batch parent id if it exists')
        ])).json(false).name('Batch execution instance').description('Batch execution instance')
                .initRule('generateId') {
                    RuleContext ctx ->
                        Map map = (Map) ctx.value
                        if (map.batchId == null)
                            return
                        if (map.code == null) {
                            def y = ctx.transactionContext.getTransactionDate().getYear() % 100
                            map.code = ctx.repository.getNextSequence( 'BI-%02d-%08d', y)
                        }
                }
    }
}