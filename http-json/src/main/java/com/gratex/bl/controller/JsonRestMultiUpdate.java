package com.gratex.bl.controller;

import com.gratex.bl.interfaces.service.UpdateOptions;
import com.gratex.bl.service.JsonSchemaEntityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;


/**
 * Marker interfaces for Spring lookup
 */
public interface JsonRestMultiUpdate<T extends JsonSchemaEntityService> extends JsonRestEntity<T> {

/*    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success|OK"),
            @ApiResponse(responseCode = "401", description = "not authorized!"),
            @ApiResponse(responseCode = "403", description = "forbidden!!!"),
            @ApiResponse(responseCode = "404", description = "not found!!!")
    })*/
    @Operation(
            summary = "JsonRestMultiUpdate summary example",
            description = "JsonRestMultiUpdate description example",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Success|OK", content = @Content(schema = @Schema(ref = swaggerSchemaUrl))),
                    @ApiResponse(responseCode = "401", description = "not authorized!"),
                    @ApiResponse(responseCode = "403", description = "forbidden!!!"),
                    @ApiResponse(responseCode = "404", description = "not found!!!")
            }
    )

    List<?> multi(
            String parentId,
            String rootEntityId,
            HttpServletRequest request);

    String schemaUrl = "/multi/schema/post/request";
    String swaggerSchemaUrl = "/multi/schema-swagger/post/request";

    @GetMapping(value = swaggerSchemaUrl, produces =  MediaType.APPLICATION_JSON_VALUE)
    default Object schemaSwaggerMulti(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            HttpServletRequest req, HttpServletResponse res) {
        UpdateOptions options = new UpdateOptions();
        JsonRestEntity.super.initOptions(parentId, rootEntityId, options);
        return getService().swaggerSchemaMulti(options,req,res);
    }

    @GetMapping(value = schemaUrl, produces =  MediaType.APPLICATION_JSON_VALUE)
    default Object schemaMulti(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            HttpServletRequest req, HttpServletResponse res) {
        UpdateOptions options = new UpdateOptions();
        JsonRestEntity.super.initOptions(parentId, rootEntityId, options);
        return getService().schemaMulti(options,req,res);
    }

    List<?> multiCsv(
            String parentId,
            String rootEntityId,
            HttpServletRequest request);

    List<?> ndjson(
            String parentId,
            String rootEntityId,
            String dataLines, HttpServletRequest request,HttpServletResponse response);
}
