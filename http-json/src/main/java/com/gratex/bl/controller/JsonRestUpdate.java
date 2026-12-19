package com.gratex.bl.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.gratex.bl.dsl.DslObject;
import com.gratex.bl.generator.Description;
import com.gratex.bl.interfaces.http.JsonSchemaGenerator;
import com.gratex.bl.interfaces.service.UpdateOptions;
import com.gratex.bl.interfaces.service.FindOptions;
import com.gratex.bl.model.SecurityModel;
import com.gratex.bl.service.JsonSchemaEntityService;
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
public interface JsonRestUpdate<T extends JsonSchemaEntityService> extends JsonRestSetLocation , JsonRestEntity<T> {
    String schemaUrl = "/{entityId}/schema/post/request";
    String swaggerSchemaUrl = "/{entityId}/schema-swagger/post/request";
    String modelUrl = "/{entityId}/model/post/request";

    @GetMapping(value = schemaUrl, produces =  MediaType.APPLICATION_JSON_VALUE)
    default Object schemaUpdate(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            HttpServletRequest req, HttpServletResponse res) {
        UpdateOptions options = new UpdateOptions();
        JsonRestEntity.super.initOptions(parentId, rootEntityId, options);
        return getService().schemaUpdate(options,req,res);
    }

    @GetMapping(value = swaggerSchemaUrl, produces =  MediaType.APPLICATION_JSON_VALUE)
    default Object schemaSwaggerUpdate(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            HttpServletRequest req, HttpServletResponse res) {
        UpdateOptions options = new UpdateOptions();
        JsonRestEntity.super.initOptions(parentId, rootEntityId, options);
        return getService().swaggerSchemaUpdate(options,req,res);
    }

    @GetMapping(value = modelUrl, produces =  MediaType.APPLICATION_JSON_VALUE)
    default DslObject modelUpdate(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId) {
        UpdateOptions options = new UpdateOptions();
        JsonRestEntity.super.initOptions(parentId, rootEntityId, options);
        return ModelUtils.modelBySchema(getService().getModelUpdate(), JsonSchemaGenerator.SchemaType.update);
    }


    /**
     * Override this method to provide specific business logic
     * @param entityId entity id
     * @param node input data
     * @param options update options
     * @return updated entity
     */
    default Object update (
            String entityId,
            JsonNode node,
            UpdateOptions options) {
         return getService().updateJson(entityId, node, options);
    }

    /**
     * exposed controller method for REST updateJson
     * @param entityId
     * @param node
     * @param request
     * @return
     */
    @Description( "REST update by entity id")
    @PostMapping(value="/{entityId}", consumes = MediaType.APPLICATION_JSON_VALUE,produces = MediaType.APPLICATION_JSON_VALUE)
    default ResponseEntity<Object> update(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            @PathVariable String entityId,
            @RequestBody JsonNode node,
            HttpServletRequest request) {

        return updateImpl( parentId, rootEntityId, entityId, node, request);
    }


    /**
     * This method exists just to provide compatibility between java8 interface and groovy when overriding controller method
     * @param parentId
     * @param rootEntityId
     * @param node
     * @param request
     * @return
     */
    default ResponseEntity<Object> updateImpl (String parentId,
                                               String rootEntityId,
                                               String entityId,
                                               JsonNode node,
                                               HttpServletRequest request) {
        UpdateOptions options = new UpdateOptions();
        JsonRestEntity.super.initOptions(parentId, rootEntityId, options);
        hasPermissions(SecurityModel.PermissionType.update, SecurityModel.PermissionType.write, SecurityModel.PermissionType.all);

        Object ret=update ( entityId, node ,options);

        String overrideEntityId = getService().tctx().getLocationEntityId();

        return JsonRestCreateUpdateResult.getResult(
                (Map)ret,
                request,
                setLocation(false, overrideEntityId==null?entityId:overrideEntityId, request),
                HttpStatus.CREATED );
    }

    @Description( "REST search history by rql query method")
    @GetMapping(value = "/history/", produces = MediaType.APPLICATION_JSON_VALUE)
    default Object findRqlHistory(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId) {
        return findRqlOptionsHistory( parentId, rootEntityId, null);
    }
    /**
     * This method exists just to provide compatibility between java8 interface and groovy when overriding controller method
     * @param parentId
     * @param rootEntityId
     * @return
     */
    default Object findRqlOptionsHistory (String parentId,
                                   String rootEntityId,
                                   FindOptions options
    ) {
        if (options == null )
            options = new FindOptions();
        JsonRestEntity.super.initOptions(parentId, rootEntityId, options);
        return findRqlHistory(options);
    }

    /**
     * Override this method to provide specific business logic
     * @param options find options
     * @return result from service
     */
    default Object findRqlHistory (FindOptions options) {
        hasPermissions(SecurityModel.PermissionType.read, SecurityModel.PermissionType.all);
        return getService().findRqlHistoryJson(options);
    }
}
