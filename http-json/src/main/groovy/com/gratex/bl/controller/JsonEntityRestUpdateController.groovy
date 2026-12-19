package com.gratex.bl.controller

import com.gratex.bl.service.JsonSchemaEntityService
import groovy.transform.CompileStatic
import org.springframework.web.bind.annotation.ResponseBody

/**
 * REST controller that supports all operations read and updateJson.
 * Create is not supported, that means entity was already created ( e.g. by batch process)
 * @param <T>
 */
@CompileStatic
@ResponseBody
class JsonEntityRestUpdateController<T extends JsonSchemaEntityService>
    extends JsonBaseEntityRestController<T>
    implements JsonRestUpdate<T>, JsonRestRead<T> {

    /**
     * As @RestController is also @Component this constructor is created by Spring itself but should not be used by application
     * because jsonEntityService need to be initialized
     */
    JsonEntityRestUpdateController(T jsonEntityService) {
        super(jsonEntityService)
    }

}
