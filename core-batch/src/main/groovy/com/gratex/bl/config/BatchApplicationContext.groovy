package com.gratex.bl.config

import groovy.transform.CompileStatic
import org.springframework.beans.factory.config.RuntimeBeanReference


@CompileStatic
class BatchApplicationContext {

    def static config(args = null) {
        [
                batchInstance:[
                        repository : [ model : [ bean : new RuntimeBeanReference("batchInstance") ], collection : "batch.instance"],
                ],
                batchPageUncommitted:[
                        repository : [ model : [ bean : new RuntimeBeanReference("batchPageUncommitted") ], collection : "batch.page.uncommitted"],
                ]
        ]
    }
}