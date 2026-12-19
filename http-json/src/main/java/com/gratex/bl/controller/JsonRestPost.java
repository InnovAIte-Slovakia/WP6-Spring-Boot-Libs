package com.gratex.bl.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.gratex.bl.controller.print.PrintProcess;
import com.gratex.bl.interfaces.http.JsonSchemaGenerator;
import com.gratex.bl.model.SecurityModel;
import com.gratex.bl.service.JsonSchemaPostService;
import com.gratex.bl.util.ModelUtils;
import groovy.transform.CompileStatic;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@CompileStatic
@ResponseBody
public interface JsonRestPost<T extends JsonSchemaPostService> extends JsonRest<T>, PrintProcess {
    String schemaResponse = "/{methodName}/schema/post/response";
    String swaggerSchemaResponse = "/{methodName}/schema-swagger/post/response";
    String schemaRequest = "/{methodName}/schema/post/request";
    String swaggerSchemaRequest = "/{methodName}/schema-swagger/post/request";

    String modelResponse = "/{methodName}/model/post/response";
    String modelRequest = "/{methodName}/model/post/request";

    @GetMapping(value = schemaResponse, produces =  MediaType.APPLICATION_JSON_VALUE)
    default Object schemaResponse(@PathVariable(name = "methodName") String methodName, HttpServletRequest req, HttpServletResponse res) {
        Object schema = getService().jsonSchemaResponse(methodName , req, res);
        if ( schema == null)
            res.setStatus(204);
        return schema;
    }

    @GetMapping(value = swaggerSchemaResponse, produces =  MediaType.APPLICATION_JSON_VALUE)
    default Object schemaSwaggerResponse(@PathVariable(name = "methodName") String methodName, HttpServletRequest req, HttpServletResponse res) {
        Object schema = getService().jsonSchemaSwaggerResponse(methodName , req, res);
        if ( schema == null)
            res.setStatus(204);
        return schema;
    }

    @GetMapping(value = schemaRequest, produces =  MediaType.APPLICATION_JSON_VALUE)
    default Object schemaRequest(@PathVariable(name = "methodName") String methodName, HttpServletRequest req, HttpServletResponse res) {
        Object schema = getService().jsonSchemaRequest(methodName, req, res);
        if ( schema == null)
            res.setStatus(204);
        return schema;
    }

    @GetMapping(value = swaggerSchemaRequest, produces =  MediaType.APPLICATION_JSON_VALUE)
    default Object schemaSwaggerRequest(@PathVariable(name = "methodName") String methodName, HttpServletRequest req, HttpServletResponse res) {
        Object schema = getService().jsonSchemaSwaggerRequest(methodName, req, res);
        if ( schema == null)
            res.setStatus(204);
        return schema;
    }

    @GetMapping(value = modelRequest, produces =  MediaType.APPLICATION_JSON_VALUE)
    default Object modelRequest(@PathVariable(name = "methodName") String methodName) {
        return ModelUtils.modelBySchema( getService().modelRequest(methodName), JsonSchemaGenerator.SchemaType.create);
    }

    @GetMapping(value = modelResponse, produces =  MediaType.APPLICATION_JSON_VALUE)
    default Object modelResponse(@PathVariable(name = "methodName") String methodName) {
        return ModelUtils.modelBySchema( getService().modelResponse(methodName), JsonSchemaGenerator.SchemaType.get);
    }

    @PostMapping(value = "/{methodName}", consumes =  MediaType.APPLICATION_JSON_VALUE, produces =  MediaType.APPLICATION_JSON_VALUE)
    default Object post(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            @PathVariable(name = "methodName") String methodName,
            @RequestBody JsonNode json) {

        hasPermissions(SecurityModel.PermissionType.execute);
        return getService().executeJson(json, methodName, parentId, rootEntityId);
    }
}
