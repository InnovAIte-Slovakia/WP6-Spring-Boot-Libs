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
class JsonEntityRestDeleteController<T extends JsonSchemaEntityService>
        extends JsonBaseEntityRestWriteController<T>
        implements JsonRestCreate<T>, JsonRestUpdate<T>, JsonRestDelete<T> {

    /**
     * As @RestController is also @Component this constructor is created by Spring itself but should not be used by application
     * because jsonEntityService need to be initialized
     */
    JsonEntityRestDeleteController(T service) {
        super( service)
    }
}
