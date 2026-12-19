package com.gratex.bl.controller;

import com.gratex.bl.generator.Description;
import com.gratex.bl.interfaces.service.DeleteOptions;
import com.gratex.bl.model.SecurityModel;
import com.gratex.bl.service.JsonSchemaEntityService;
import groovy.transform.CompileStatic;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;

@CompileStatic
@ResponseBody
public interface JsonRestDelete<T extends JsonSchemaEntityService> extends JsonRestEntity<T> {

    default void delete ( String entityId, DeleteOptions options ) {
        getService().deleteJson(entityId, options);
    }

    @Description( "REST delete by entity id")
    @DeleteMapping(value="/{entityId}" )
    default ResponseEntity<String> delete(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            @PathVariable(name = "entityId") String entityId,
            HttpServletRequest request) {

        return deleteImpl( parentId, rootEntityId, entityId, request);
    }



    /**
     * This method exists just to provide compatibility between java8 interface and groovy when overriding controller method
     * @param parentId
     * @param rootEntityId
     * @param entityId
     * @param request
     * @return
     */
    default ResponseEntity<String> deleteImpl (String parentId,
                                               String rootEntityId,
                                               String entityId,
                                               HttpServletRequest request) {
        hasPermissions(SecurityModel.PermissionType.delete, SecurityModel.PermissionType.all);
        DeleteOptions options = new DeleteOptions();
        initOptions(parentId,rootEntityId,options);
        delete (entityId, options);
        return new ResponseEntity<String>(HttpStatus.NO_CONTENT);


    }
}
