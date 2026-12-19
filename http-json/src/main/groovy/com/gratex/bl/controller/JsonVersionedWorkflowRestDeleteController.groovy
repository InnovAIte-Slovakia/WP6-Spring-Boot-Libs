package com.gratex.bl.controller


import com.gratex.bl.service.JsonSchemaWorkflowService
import groovy.transform.CompileStatic
import org.springframework.web.bind.annotation.ResponseBody

/**
 * Default REST controller that supports read, crerate and updateJson.
 * Delete is by default not supported in businesses
 * @param <T>
 */
@CompileStatic
@ResponseBody
class JsonVersionedWorkflowRestDeleteController<T extends JsonSchemaWorkflowService>
        extends JsonWorkflowRestDeleteController<T>
        implements JsonRestVersioned<T> {


    /**
     * As @RestController is also @Component this constructor is created by Spring itself but should not be used by application
     * because jsonEntityService need to be initialized
     */
    JsonVersionedWorkflowRestDeleteController(T service) {
        super( service)
    }

}
