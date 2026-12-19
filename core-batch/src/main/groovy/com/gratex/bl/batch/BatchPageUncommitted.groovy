package com.gratex.bl.batch


import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@Component
@CompileStatic
class BatchPageUncommitted extends EntityModel {

    @Override
    def init() {
        object([
                code : objectId().required().entityId().generated(),
                batchId : string().required().name('Batch type').description('Batch type identifier'),
                intervalFrom: string().required().name('Interval from value').description('Interval from value'),
                intervalTo: string().required().name('Interval to value').description('Interval to value'),
                transactionId : objectId().required().name ("Transaction id").description("Internal transaction id for bulk insert optimization")
        ]).json(false).name('Batch uncommitted page').description('Batch uncommitted page')
    }
}