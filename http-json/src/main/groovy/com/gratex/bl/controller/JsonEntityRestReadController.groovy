package com.gratex.bl.controller

import com.gratex.bl.service.JsonSchemaEntityService
import groovy.transform.CompileStatic
import org.springframework.web.bind.annotation.ResponseBody

@CompileStatic
@ResponseBody
class JsonEntityRestReadController<T extends JsonSchemaEntityService>
        extends JsonBaseEntityRestController<T>
        implements JsonRestRead<T> {

    /**
     * As @RestController is also @Component this constructor is created by Spring itself but should not be used by application
     * because jsonEntityService need to be initialized
     */
    JsonEntityRestReadController(T jsonEntityService) {
        super( jsonEntityService)
    }

}
