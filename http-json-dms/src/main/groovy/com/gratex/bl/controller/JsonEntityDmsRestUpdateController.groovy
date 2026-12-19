package com.gratex.bl.controller

import com.gratex.bl.interfaces.persistence.dms.DmsService
import com.gratex.bl.service.JsonSchemaEntityService
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.web.bind.annotation.ResponseBody

@CompileStatic
@ResponseBody
class JsonEntityDmsRestUpdateController<T extends JsonSchemaEntityService>
        extends JsonEntityRestUpdateController<T>
        implements JsonRestDms<T> {

    @Autowired
    DmsService dmsService
    /**
     * As @RestController is also @Component this constructor is created by Spring itself but should not be used by application
     * because jsonEntityService need to be initialized
     */
    JsonEntityDmsRestUpdateController(T jsonEntityService) {
        super( jsonEntityService)
    }

}
