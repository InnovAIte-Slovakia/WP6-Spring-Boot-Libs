package com.gratex.bl.filter


import com.gratex.bl.utils.filters.BsonPredicate
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

@CompileStatic
class FilterTest {

    @Test
    void testFind(){
        def data = [
                channel:'email',
                references:[
                        policy:[
                                quoteNumber:'QCS17J0000000020',
                                documentNumber:'DOC0000000003'
                        ]
                ],
                workflow:[
                        workflowId:'defaultDeliveryRequestWorkflow',
                        state:'draft',
                ],
                code:'DR000000000002'
            ]

        def p = new BsonPredicate().create([
                'workflow.state':'draft',
                'references.policy.quoteNumber' : 'QCS17J0000000020',
                'references.policy.documentNumber' : 'DOC0000000003'
            ])

        //Assertions.assertTrue(p.test( MapExt.create(new DslObject().additionalProperties(true), data, SetModelMode.create)))
    }

}
