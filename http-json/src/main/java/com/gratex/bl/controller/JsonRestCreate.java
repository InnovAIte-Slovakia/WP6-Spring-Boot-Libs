package com.gratex.bl.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.gratex.bl.generator.Description;
import com.gratex.bl.interfaces.http.JsonSchemaGenerator;
import com.gratex.bl.interfaces.service.CreateOptions;
import com.gratex.bl.interfaces.service.GetOptions;
import com.gratex.bl.model.SecurityModel;
import com.gratex.bl.object.MapExt;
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
public interface JsonRestCreate<T extends JsonSchemaEntityService> extends JsonRestEntity<T>, JsonRestSetLocation {
    String schemaUrl = "/schema/post/request";
    String swaggerSchemaUrl = "/schema-swagger/post/request";
    String modelUrl = "/model/post/request";

    @GetMapping(value = schemaUrl, produces =  MediaType.APPLICATION_JSON_VALUE)
    default Object schemaCreate(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            HttpServletRequest req, HttpServletResponse res) {
        CreateOptions options = new CreateOptions();
        JsonRestEntity.super.initOptions(parentId, rootEntityId, options);
       return getService().schemaCreate(options,req,res);
    }

    @GetMapping(value = swaggerSchemaUrl, produces =  MediaType.APPLICATION_JSON_VALUE)
    default Object schemaSwaggerCreate(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            HttpServletRequest req, HttpServletResponse res) {
        CreateOptions options = new CreateOptions();
        JsonRestEntity.super.initOptions(parentId, rootEntityId, options);
        return getService().schemaSwaggerCreate(options,req,res);
    }

    @GetMapping(value = modelUrl, produces =  MediaType.APPLICATION_JSON_VALUE)
    default Object modelCreate(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId) {
        CreateOptions options = new CreateOptions();
        JsonRestEntity.super.initOptions(parentId, rootEntityId, options);
        return ModelUtils.modelBySchema( getService().getModelCreate(), JsonSchemaGenerator.SchemaType.create );
    }

    /**
     * Override this method to provide specific business logic
     * @param node input data
     * @param options create options
     * @return
     */
    default MapExt create (JsonNode node, CreateOptions options) {
          return getService().createJson(node,options);
    }

    @Description( "REST create method")
    @PostMapping(value = "/", consumes =  MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    default ResponseEntity<Object> create(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            @RequestBody JsonNode node, HttpServletRequest request){

        return createImpl( parentId, rootEntityId, node, request);
    }

    /**
     * This method exists just to provide compatibility between java8 interface and groovy when overriding controller method
     * @param parentId
     * @param rootEntityId
     * @param node
     * @param request
     * @return
     */
    //@PostMapping(value = "/", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    default ResponseEntity<Object> createImpl (String parentId,
                                               String rootEntityId,
                                               JsonNode node,
                                               HttpServletRequest request) {
        CreateOptions options = new CreateOptions();
        JsonRestEntity.super.initOptions(parentId, rootEntityId, options);
        hasPermissions(SecurityModel.PermissionType.create, SecurityModel.PermissionType.write, SecurityModel.PermissionType.all);

        MapExt entity = create(node, options);
        String entityId = getService().findItemId(entity, options);

        return JsonRestCreateUpdateResult.getResult(
                entity,
                request,
                setLocation(true, entityId, request),
                HttpStatus.CREATED );
    }


    @GetMapping(value="/create-info",produces =  MediaType.APPLICATION_JSON_VALUE)
    default Object createInfo(            @PathVariable(required=false, name = "parentId") String parentId,
                                          @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
                                          @RequestParam Map<String, String> map) {
        GetOptions options = new GetOptions();
        JsonRestEntity.super.initOptions(parentId, rootEntityId, options);
        return getService().createInfo(map, options);

    }
}
