package com.gratex.bl.model


import com.gratex.bl.dsl.DslObject
import groovy.transform.CompileStatic

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
class BaseEventStructure {

    DslObject eventStructure() {
        object([
                eventId : objectId().required().itemId().generated()
                        .name('Event generated id')
                        .description("Event id generated automatically by framework."),
                //      eventType : [ type : 'string', required : true, enum : ['data','bean'] ],
                priority :  int32().required()  .name('Event priority')
                        .description("Event priority, highest priority is processed as the first"),
                runAs : string().name ('Run as user').description('Run in context of specific user'),
                executionTime : dateTime().required().name ('Execution time')
                        .description('The original time when event is to be executed'),
                disabled : bool().name('Disabled').description('Event is disabled when set to true'),
                blocked :  bool().name('Blocked').description('Event is blocked when set to true'),
                maxRetryCount : int32().required().name('Max retry count')
                        .description('Max number of event execution retries before event is blocked'),
                retryCount : int32().required().name('Retry count').description('Count how many times event was already executed with error'),
                nextRetryTime : dateTime().required().name('Next planned retry time, initial value is executionTime'),
                nextRetryDelay  : duration().required().name('Delay time when next retry will be planner. This time is increased with number of retries'),
                beanName : string().required().name('Bean name/id').description('Identification of handler bean'),
                // in case there are more repositories on the same collection and hence
                //the same source of entities this field is checked in event query
                repository : string().name('Repository').description('Identification of repository bean'),
                transactionId : objectId().required().internal().name('Transaction id')
                    .description('Transaction id of the last retry'),

                spanContext: object().additionalProperties().name('Span context').
                    description('Observability span context containing free attributes'),
                parameters :   object().additionalProperties().name('Parameters').
                        description('Free event parameters, can contain complex json structures'),
                server : string().name('Server').description('Specific identification of server that will process event, used for debugging events'),
                lastErrorStack : string().internal().name('Last error stack trace')
                        .maxLength(32768)
                        .description('Error stack trace from the last retry'),
                errors : array( object([
                        transactionId : objectId().required().itemId()
                            .name('Transaction id').description('Transaction id where error was created'),
                        message : string().required().name ('Error message')
                            .description('Error message'),
                        payload : string().name ('Error payload')
                                .description('Error payload'),
                        traceId : string(),
                        spanId : string(),
                        created : dateTime().required().name ('Error entry date created')
                                .description('Date time when error was created')
                ]).name('Event errors').
                        description('Array of errors from last (max 10) retries')
                ).internal()
                        .name('Entity events')
                        .description("Events registered on entity.")
        ])

    }
}
