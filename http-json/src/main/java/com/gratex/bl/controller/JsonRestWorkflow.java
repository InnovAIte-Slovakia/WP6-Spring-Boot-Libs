package com.gratex.bl.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.gratex.bl.generator.Description;
import com.gratex.bl.interfaces.http.JsonSchemaGenerator;
import com.gratex.bl.interfaces.service.GetOptions;
import com.gratex.bl.interfaces.service.UpdateOptions;
import com.gratex.bl.model.SecurityModel;
import com.gratex.bl.service.JsonSchemaWorkflowService;
import com.gratex.bl.util.ModelUtils;
import groovy.transform.CompileStatic;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@CompileStatic
@ResponseBody
public interface JsonRestWorkflow<T extends JsonSchemaWorkflowService> extends JsonRestUpdate<T> , JsonRestEntity<T> {

    String schemaActionUrl = "/{entityId}/action/{action}/schema/post/request";
    String swaggerSchemaActionUrl = "/{entityId}/action/{action}/schema-swagger/post/request";
    String modelActionUrl = "/{entityId}/action/{action}/model/post/request";

    @GetMapping(value = schemaActionUrl, produces =  MediaType.APPLICATION_JSON_VALUE)
    default Object schemaAction(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            HttpServletRequest req, HttpServletResponse res) {
        return schemaUpdate(parentId, rootEntityId,req,res );
    }

    @GetMapping(value = swaggerSchemaActionUrl, produces =  MediaType.APPLICATION_JSON_VALUE)
    default Object schemaSwaggerAction(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            HttpServletRequest req, HttpServletResponse res) {
        return schemaSwaggerUpdate(parentId, rootEntityId,req,res );
    }

    @GetMapping(value = modelActionUrl, produces =  MediaType.APPLICATION_JSON_VALUE)
    default Object modelAction(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId) {
        return ModelUtils.modelBySchema( modelUpdate(parentId, rootEntityId ), JsonSchemaGenerator.SchemaType.update);
    }

    /**
     * Override this method to provide specific business logic
     * @param entityId
     * @param node
     * @return updated entity
     */
    default Object update(String entityId, String action, JsonNode node,
                          UpdateOptions options) {

        return getService().updateJson(entityId, node, options );
    }


    /**
     * exposed controller method for REST updateJson with specific workflow action
     * @param entityId
     * @param node
     * @param request
     * @return
     */
    @Description( "REST workflow action method")
    @PostMapping(value="/{entityId}/action/{action}", consumes = MediaType.APPLICATION_JSON_VALUE,produces = MediaType.APPLICATION_JSON_VALUE)
    default ResponseEntity<Object> updateAction(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            @PathVariable(name = "entityId") String entityId,
            @PathVariable(name = "action") String action,
            @RequestBody JsonNode node,
            HttpServletRequest request) {
        return updateActionImpl ( parentId,rootEntityId, entityId, action ,node, request );
     }


    /**
     * This method exists just to provide compatibility between java8 interface and groovy when overriding controller method
     * @param parentId
     * @param rootEntityId
     * @param node
     * @param request
     * @return
     */
    default ResponseEntity<Object> updateActionImpl (String parentId,
                                               String rootEntityId,
                                               String entityId,
                                               String action,
                                               JsonNode node,
                                               HttpServletRequest request) {
        UpdateOptions options = new UpdateOptions();
        JsonRestUpdate.super.initOptions(parentId, rootEntityId, options);
        hasPermissions(SecurityModel.PermissionType.update, SecurityModel.PermissionType.write, SecurityModel.PermissionType.all);
        options.set("applyAction", action );
        Object result=update ( entityId, action ,node, options );

        String overrideEntityId = getService().tctx().getLocationEntityId();

        return JsonRestCreateUpdateResult.getResult(
                (Map)result,
                request,
                setLocation(false, overrideEntityId==null?entityId:overrideEntityId, request, 2),
                HttpStatus.CREATED );
    }
}
