package com.gratex.bl.controller;

import com.gratex.bl.generator.Description;
import com.gratex.bl.interfaces.persistence.dms.DmsOptions;
import com.gratex.bl.interfaces.persistence.dms.DmsService;
import com.gratex.bl.interfaces.persistence.dms.FileInfo;
import com.gratex.bl.interfaces.service.GetOptions;
import com.gratex.bl.model.SecurityModel;
import com.gratex.bl.service.JsonSchemaEntityService;
import groovy.transform.CompileStatic;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;

@CompileStatic
@ResponseBody
public interface JsonRestDms<T extends JsonSchemaEntityService> extends JsonRestRead<T> {

    DmsService getDmsService();

    /**
     *
     * @param parentId
     * @param rootEntityId
     * @param entityId
     * @param fileId
     */
    default boolean checkFileId(
            String parentId,
            String rootEntityId,
            String entityId,
            String fileId) {
        GetOptions options = new GetOptions();
        JsonRestRead.super.initOptions(parentId, rootEntityId, options);
        hasPermissions(SecurityModel.PermissionType.read, SecurityModel.PermissionType.all);
        return getService().containsFileId(entityId, fileId, options);
    }


    @Description("Returns file meta info of document with given docId")
    @GetMapping(value = "/{entityId}/dms/document/{fileId}", produces = MediaType.APPLICATION_JSON_VALUE)
    default FileInfo getFileInfo(@PathVariable(required = false, name = "parentId") String parentId,
                                 @PathVariable(required = false, name = "rootEntityId") String rootEntityId,
                                 @PathVariable(name = "entityId") String entityId,
                                 @PathVariable(name = "fileId") String fileId) {
        boolean onlyCurrentUser = !checkFileId(parentId,rootEntityId,entityId,fileId);
        return getDmsService().getFileInfo( fileId, onlyCurrentUser );
    }

    @Description("Downloads document with given disposition response header set - for purposed of browser based user interface clients")
    @GetMapping(value = "/{entityId}/dms/document/{fileId}/content")
    default void contentDocument(@PathVariable(required = false, name = "parentId") String parentId,
                         @PathVariable(required = false, name = "rootEntityId") String rootEntityId,
                         @PathVariable(name = "entityId") String entityId,
                         @PathVariable(name = "fileId") String fileId,
                         HttpServletResponse response) {
        boolean onlyCurrentUser = !checkFileId(parentId,rootEntityId,entityId,fileId);
        DmsOptions options = new DmsOptions();
        options.setOnlyCurrentUser(onlyCurrentUser);
        getDmsService().downloadDocument( fileId, response, options);

    }

    @Description("Downloads document with given disposition response header unset for pure download of document")
    @GetMapping(value = "/{entityId}/dms/document/{fileId}/content/download")
    default void downloadDocument(@PathVariable(required = false, name = "parentId") String parentId,
                          @PathVariable(required = false, name = "rootEntityId") String rootEntityId,
                          @PathVariable(name = "entityId") String entityId,
                          @PathVariable(name = "fileId") String fileId,
                          HttpServletResponse response) {
        boolean onlyCurrentUser = !checkFileId(parentId,rootEntityId,entityId,fileId);
        DmsOptions options = new DmsOptions();
        options.setOnlyCurrentUser(onlyCurrentUser);
        options.setDispositionHeader(true);
        getDmsService().downloadDocument( fileId, response, options );
    }


    @Description("Downloads thumbnail with given disposition response header set - for purposed of browser based user interface clients")
    @GetMapping(value = "/{entityId}/dms/document/{fileId}/thumbnail")
    default void contentThumbnail(@PathVariable(required = false, name = "parentId") String parentId,
                         @PathVariable(required = false, name = "rootEntityId") String rootEntityId,
                         @PathVariable(name = "entityId") String entityId,
                         @PathVariable(name = "fileId") String fileId,
                         HttpServletResponse response) {
        boolean onlyCurrentUser = !checkFileId(parentId,rootEntityId,entityId,fileId);
        DmsOptions options = new DmsOptions();
        options.setOnlyCurrentUser(onlyCurrentUser);
        getDmsService().downloadThumbnail( fileId, response, options);

    }

    @Description("Downloads thumbnail with given disposition response header unset for pure download of document")
    @GetMapping(value = "/{entityId}/dms/document/{fileId}/thumbnail/download")
    default void downloadThumbnail(@PathVariable(required = false, name = "parentId") String parentId,
                          @PathVariable(required = false, name = "rootEntityId") String rootEntityId,
                          @PathVariable(name = "entityId") String entityId,
                          @PathVariable(name = "fileId") String fileId,
                          HttpServletResponse response) {
        boolean onlyCurrentUser = !checkFileId(parentId,rootEntityId,entityId,fileId);
        DmsOptions options = new DmsOptions();
        options.setOnlyCurrentUser(onlyCurrentUser);
        options.setDispositionHeader(true);
        getDmsService().downloadThumbnail( fileId, response, options );
    }
}
