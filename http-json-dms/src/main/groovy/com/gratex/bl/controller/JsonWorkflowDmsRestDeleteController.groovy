package com.gratex.bl.controller

import com.gratex.bl.interfaces.persistence.dms.DmsService
import com.gratex.bl.service.JsonSchemaWorkflowService
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.web.bind.annotation.ResponseBody

/**
 * Default REST controller that supports read, crerate and updateJson.
 * Delete is by default not supported in businesses
 * @param <T>
 */
@CompileStatic
@ResponseBody
class JsonWorkflowDmsRestDeleteController<T extends JsonSchemaWorkflowService>
        extends JsonWorkflowRestDeleteController<T>
        implements JsonRestDms<T> {

    @Autowired
    DmsService dmsService
    /**
     * As @RestController is also @Component this constructor is created by Spring itself but should not be used by application
     * because jsonEntityService need to be initialized
     */
    JsonWorkflowDmsRestDeleteController(T service) {
        super( service)
    }
}
