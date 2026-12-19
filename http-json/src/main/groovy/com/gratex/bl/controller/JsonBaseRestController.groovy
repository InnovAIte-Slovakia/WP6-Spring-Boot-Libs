package com.gratex.bl.controller

import com.gratex.bl.service.JsonService
import groovy.transform.CompileStatic
import org.springframework.web.bind.annotation.ResponseBody

/**
 * Default REST controller that supports read, crerate and updateJson.
 * Delete is by default not supported in businesses
 * @param <T>
 */
@CompileStatic
@ResponseBody
class JsonBaseRestController<T extends JsonService> implements JsonRest<T> {

    private final T service

    List<String> modules

    String beanName

    @Override
    T getService(){
        return service
    }

    String parentProperty

    def typeInfo

    Map<String,List<String>> permissions

    JsonBaseRestController (T service) {
        this.service = service
    }

}
