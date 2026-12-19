package com.gratex.bl.controller


import com.gratex.bl.service.JsonSchemaEntityService
import groovy.transform.CompileStatic
import org.springframework.web.bind.annotation.ResponseBody

/**
 * Default REST controller that supports read, crerate and updateJson.
 * Delete is by default not supported in businesses
 * @param <T>
 */
@CompileStatic
@ResponseBody
class JsonEntityRestController<T extends JsonSchemaEntityService>
        extends JsonBaseEntityRestWriteController<T>
        implements JsonRestCreate<T>, JsonRestUpdate<T> {

    /**
     * As @RestController is also @Component this constructor is created by Spring itself but should not be used by application
     * because jsonEntityService need to be initialized
     */
    JsonEntityRestController(T service) {
        super( service)
    }


}
