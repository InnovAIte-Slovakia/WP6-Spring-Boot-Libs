package com.gratex.bl.httpreport.configuration

import groovy.transform.CompileStatic

import static com.gratex.bl.config.RestMongoConfigDsl.ref

@CompileStatic
class HttpReportApplicationContext {

    def static config(args = null) {
        [

                httpReportCategory : [
                        repository : [
                                cached:true,
                                collection:'report.category',
                                model: [bean: ref('httpReportCategory')]
                        ],
                        controller: [
                                url : 'report/category'
                        ]
                ],


                httpReportRequest : [
                    repository : [
                            collection:'report.request',
                            model: [bean: ref('httpReportRequest')]
                    ],
                    service: [
                            workflow : ['httpReportRequestWorkflow']
                    ],
                    controller: [
                            url : 'report/request',
                            dms:true,
                            delete:true,
                            permissions : [
                                    read : [ 'report#read' ],
                                    create : [ 'report#create' ],
                                    delete : [ 'report#delete' ]
                            ]
                    ]
                ],

                httpReportState : [
                        repository : [
                                enumPath : 'workflow.state',
                                model: [bean: ref('httpReportRequest')]
                        ],
                        controller: [
                                url : 'report/request-state',
                                permissions : [
                                        read : [ 'report#read' ]
                                ]
                        ]
                ],

                httpReportType : [
                        repository : [
                                cached:true,
                                enumPath : 'categorization.report',
                                model: [bean: ref('httpReportRequest')]
                        ],
                        controller: [
                                url : 'report/type'
                        ]
                ]

        ]

    }
}
