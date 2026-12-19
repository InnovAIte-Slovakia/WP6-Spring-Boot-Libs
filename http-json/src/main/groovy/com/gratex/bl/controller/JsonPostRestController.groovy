package com.gratex.bl.controller

import com.gratex.bl.controller.print.PrintDto
import com.gratex.bl.interfaces.http.JsonSchemaGenerator
import com.gratex.bl.interfaces.service.PostOptions
import com.gratex.bl.service.JsonSchemaPostService
import groovy.transform.CompileStatic
import org.springframework.web.bind.annotation.RequestMethod
import org.springframework.web.bind.annotation.ResponseBody

@CompileStatic
@ResponseBody
class JsonPostRestController<T extends JsonSchemaPostService>
        extends JsonBaseRestController<T>
        implements JsonRestPost<T> {

    static String schemaUrl = "/schema/post/response"
    static String modelUrl = "/model/post/response"
    /**
     * As @RestController is also @Component this constructor is created by Spring itself but should not be used by application
     * because jsonEntityService need to be initialized
     */
    JsonPostRestController(T jsonEntityService) {
        super(jsonEntityService)
    }

    @Override
    Set<PrintDto> process(Set<PrintDto> endpoints, boolean includeModels) {
        Set<PrintDto> result = new HashSet<>()
        //calculation service can have only one post method
        PrintDto postMethod = endpoints.find ( u -> RequestMethod.POST == u.method )

        ((JsonSchemaPostService) service).postMethods.each(
                (String k, PostOptions v) -> {
                    PrintDto postOptions = postMethod.clone()
                    postOptions.url = postOptions.url.replace('{methodName}', k)
                    postOptions.description = v.description
                    postOptions.references = v.references as String[]
                    postOptions.clients = v.clients as String[]
                    postOptions.schemaTypeIn = JsonSchemaGenerator.SchemaType.create
                    postOptions.schemaTypeOut = JsonSchemaGenerator.SchemaType.get
                    postOptions.useSchemaIn(JsonRestCreate.schemaUrl)
                    postOptions.useSchemaOut(schemaUrl)
                    postOptions.useModelIn(JsonRestCreate.schemaUrl)
                    postOptions.useModelOut(schemaUrl)
                    result.add(postOptions)
                })

        result
    }


}
