package com.gratex.bl.controller

import com.gratex.bl.service.JsonSchemaEntityService
import groovy.transform.CompileStatic
import org.springframework.web.bind.annotation.ResponseBody

/**
 * REST controller that supports all operations read, crerate, delete and updateJson.
 * Delete is by default not supported in businesses
 * @param <T>
 */
@CompileStatic
@ResponseBody
class JsonVersionedEntityRestDeleteController<T extends JsonSchemaEntityService>
        extends JsonEntityRestDeleteController<T>
        implements JsonRestVersioned<T> {

    /**
     * As @RestController is also @Component this constructor is created by Spring itself but should not be used by application
     * because jsonEntityService need to be initialized
     */
    JsonVersionedEntityRestDeleteController(T service) {
        super( service)
    }
}
