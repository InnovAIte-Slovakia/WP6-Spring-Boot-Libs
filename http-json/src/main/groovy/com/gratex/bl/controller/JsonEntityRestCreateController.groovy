package com.gratex.bl.controller


import com.gratex.bl.service.JsonSchemaEntityService
import groovy.transform.CompileStatic
import org.springframework.web.bind.annotation.ResponseBody

/**
 * REST controller that supports all operations read and createJson.
 * Update is not supported
 * @param <T>
 */
@CompileStatic
@ResponseBody
class JsonEntityRestCreateController<T extends JsonSchemaEntityService>
        extends JsonBaseEntityRestController<T>
        implements JsonRestCreate<T>, JsonRestRead<T> {

    /**
     * As @RestController is also @Component this constructor is created by Spring itself but should not be used by application
     * because jsonEntityService need to be initialized
     */
    JsonEntityRestCreateController(T jsonEntityService) {
        super( jsonEntityService)
    }

}
