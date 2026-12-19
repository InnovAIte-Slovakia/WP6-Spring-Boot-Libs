package com.gratex.bl.batch

import com.gratex.bl.interfaces.service.EntityService
import groovy.transform.CompileStatic

@CompileStatic
abstract class BatchSimpleQueryProcessor extends BatchSimpleTaskProcessor {
    /**
     *
     * @return repository bean
     */
    abstract EntityService getEntityService()

}
