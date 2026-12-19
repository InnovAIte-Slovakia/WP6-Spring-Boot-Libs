package com.gratex.bl.controller;

import com.gratex.bl.interfaces.http.JsonSchemaGenerator;
import com.gratex.bl.interfaces.service.FindOptions;
import com.gratex.bl.interfaces.service.GetOptions;
import com.gratex.bl.model.SecurityModel;
import com.gratex.bl.object.MapExt;
import com.gratex.bl.service.JsonSchemaEntityService;
import com.gratex.bl.service.export.ExportCsv;
import com.gratex.bl.util.ModelUtils;
import groovy.transform.CompileStatic;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.bson.conversions.Bson;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

@CompileStatic
@ResponseBody
public interface JsonRestRead<T extends JsonSchemaEntityService> extends JsonRestEntity<T> {
    String schemaUrl = "/schema/get/response";
    String swaggerSchemaUrl = "/schema-swagger/get/response";
    String modelUrl = "/model/get/response";
    

    @GetMapping(value = schemaUrl, produces =  MediaType.APPLICATION_JSON_VALUE)
    default Object schemaGet(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            HttpServletRequest req, HttpServletResponse res) {
        GetOptions options = new GetOptions();
        JsonRestEntity.super.initOptions(parentId, rootEntityId, options);
        return getService().schemaGet(options,req,res);
    }

    @GetMapping(value = "/{entityId}" + swaggerSchemaUrl, produces =  MediaType.APPLICATION_JSON_VALUE)
    default Object schemaSwaggerGet(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            HttpServletRequest req, HttpServletResponse res) {
        GetOptions options = new GetOptions();
        JsonRestEntity.super.initOptions(parentId, rootEntityId, options);
        return getService().schemaSwaggerGet(options,req,res);
    }

    @GetMapping(value = swaggerSchemaUrl, produces =  MediaType.APPLICATION_JSON_VALUE)
    default Object schemaSwaggerRqlGet(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            HttpServletRequest req, HttpServletResponse res) {
        FindOptions options = new FindOptions();
        JsonRestEntity.super.initOptions(parentId, rootEntityId, options);
        return getService().schemaSwaggerRqlGet(options,req,res);
    }

    @GetMapping(value = modelUrl, produces =  MediaType.APPLICATION_JSON_VALUE)
    default Object modelGet(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false) String rootEntityId) {
        GetOptions options = new GetOptions();
        JsonRestEntity.super.initOptions(parentId, rootEntityId, options);
        return ModelUtils.modelBySchema( getService().getModelGet(), JsonSchemaGenerator.SchemaType.get);
    }

    /**
     * Override this method to provide specific business logic
     * @param entityId entity id
     * @param options get options
     * @return result from service
     */
    default Object getByEntityId(String entityId, GetOptions options) {
        return getService().getByEntityIdJson(entityId, options);
    }

    @DocumentRqlSearch(
            summary = "Get item by Id",
        description = "REST get item by Id. The result may be optionally filtered by RQL query. Operators one() and count() must not be part of query"
    )
    @GetMapping(value = "/{entityId}", produces = MediaType.APPLICATION_JSON_VALUE)
    default Object getByEntityId(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            @PathVariable(name = "entityId") String entityId) {
        return getByEntityIdImpl( parentId, rootEntityId, entityId);
    }

    /**
     * This method exists just to provide compatibility between java8 interface and groovy when overriding controller method
     * @param parentId
     * @param rootEntityId
     * @return
     */
    default Object getByEntityIdImpl (String parentId,
                                      String rootEntityId,
                                      String entityId) {
        return getByEntityIdImpl( parentId,
                 rootEntityId,
                 entityId,
                null);

    }

    /**
     * This method exists just to provide compatibility between java8 interface and groovy when overriding controller method
     * @param parentId
     * @param rootEntityId
     * @return
     */
    default Object getByEntityIdImpl (String parentId,
                                      String rootEntityId,
                                      String entityId,
                                      Bson serverFilter
    ) {
        GetOptions options = new GetOptions();
        JsonRestEntity.super.initOptions(parentId, rootEntityId, options);
        hasPermissions(SecurityModel.PermissionType.read, SecurityModel.PermissionType.all);
        options.setServerFilter(serverFilter);

        return getByEntityId(entityId, options);
    }

    /**
     * Override this method to provide specific business logic
     * @param options find options
     * @return result from service
     */
    default Object findRql (FindOptions options) {
        hasPermissions(SecurityModel.PermissionType.read, SecurityModel.PermissionType.all);
        return getService().findRqlJson(options);
    }

    @DocumentRqlSearch(
            summary = "Search items using an RQL query",
            description = "REST search by RQL query. The result is typically an array of items unless operators one() or count() are used"
    )
    @GetMapping(value = "/", produces = MediaType.APPLICATION_JSON_VALUE)
    default Object findRql(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId) {
        return findRqlOptions( parentId, rootEntityId, null);
    }

    /**
     * Exists only to allow easy override of findRql due to groovy traits problem with super.
     * @param parentId
     * @param rootEntityId
     * @return
     */
    default Object findRqlImpl(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId) {
        return findRqlOptions( parentId, rootEntityId, null);
    }

    /**
     * This method exists just to provide compatibility between java8 interface and groovy when overriding controller method
     * @param parentId
     * @param rootEntityId
     * @return
     */
    default Object findRqlOptions (String parentId,
                                String rootEntityId,
                                FindOptions options
    ) {
        if (options == null )
            options = new FindOptions();
        JsonRestEntity.super.initOptions(parentId, rootEntityId, options);
        return findRql(options);
    }

    @DocumentRqlSearch(
            summary = "Export items to csv using an RQL query",
            description = "Exports data to downloadable csv file by RQL query. The RQL query must contain the select() operator where client defines the columns to export including the order.",
            response200mediaType = "text/csv"
    )
    @GetMapping(value = "/export/csv/",produces = "text/csv")
    default void exportCsvRql(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId) {
        FindOptions options = new FindOptions();
        options.set(ExportCsv.formatKey, ExportCsv.Format.CSV);
        JsonRestEntity.super.initOptions(parentId, rootEntityId, options);
        exportCsvRql(options);
     }

    @DocumentRqlSearch(
            summary = "Export items to xlsx using an RQL query",
            description = "Exports data to downloadable xlsx file by RQL query. The RQL query must contain the select() operator where client defines the columns to export including the order.",
            response200mediaType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    )
    @GetMapping(value = "/export/xlsx/",produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    default void exportXlsxRql(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId) {
        FindOptions options = new FindOptions();
        options.set(ExportCsv.formatKey, ExportCsv.Format.XLSX);
        JsonRestEntity.super.initOptions(parentId, rootEntityId, options);
        exportCsvRql(options);
    }

    default void exportCsvRql (FindOptions options) {
        exportCsvRql(options,null);
    }
    default void exportCsvRql (FindOptions options, Function<Map, List<MapExt>> transform) {
        hasPermissions(SecurityModel.PermissionType.read, SecurityModel.PermissionType.all);
        Set<String> perms = calculatePermissions(SecurityModel.PermissionType.exportAll);
        if (perms != null && !perms.isEmpty() &&
                getService().getPermissionService().hasPrivilege(perms))
            options.setNoLimit(true);

        new ExportCsv(getService().getRqlFinder(options, getService().tctx()), options, transform).run();
    }

}
