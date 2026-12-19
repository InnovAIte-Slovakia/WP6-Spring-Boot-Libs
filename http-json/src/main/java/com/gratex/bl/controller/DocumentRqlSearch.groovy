package com.gratex.bl.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.ExampleObject
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse

import java.lang.annotation.*

@Target([ElementType.METHOD])
@Retention(RetentionPolicy.RUNTIME)
@Inherited

@Operation(
        responses = [
                @ApiResponse(
                        responseCode = "200",
                        description = "Success | OK",
                        content = @Content(schema = @Schema(ref = JsonRestRead.swaggerSchemaUrl))
                ),
                @ApiResponse(
                        responseCode = "400",
                        description = "Bad Request - RQL parsing or validation failed",
                        content = @Content(
                                mediaType = "application/json",
                                examples = [
                                        @ExampleObject(name = "parseError", summary = "RQL syntax parser error", value = '''{"code": "parseError", "message": "Error while parsing rql"}'''),
                                        @ExampleObject(name = "resultError", summary = "Wrong number of records", value = '''{"code": "resultError", "message": "One record is expected"}'''),
                                        @ExampleObject(name = "rqlRestrictionError", summary = "Query violates restrictions", value = '''{"code": "rqlRestrictionError", "message": "At least 3 chars are required"}'''),
                                        @ExampleObject(name = "pagingError", summary = "Invalid paging parameters", value = '''{"code": "pagingError", "message": "limit must be a positive integer"}'''),
                                        @ExampleObject(name = "fieldError", summary = "Invalid field name", value = '''{"code": "fieldError", "message": "Not field name value"}'''),
                                        @ExampleObject(name = "argumentError", summary = "Wrong operator argument", value = '''{"code": "argumentError", "message": "Expecting name in operator"}'''),
                                        @ExampleObject(name = "operatorError", summary = "Unsupported operator", value = '''{"code": "operatorError", "message": "Unsupported operator type"}'''),
                                        @ExampleObject(name = "undefinedFactory", summary = "No factory for type", value = '''{"code": "undefinedFactory", "message": "Undefined factory for type"}'''),
                                        @ExampleObject(name = "urlDecode", summary = "URL decode failure", value = '''{"code": "urlDecode", "message": "URL decode error"}''')
                                ]
                        )
                )
        ]
)

@interface DocumentRqlSearch {
    String summary() default "Filter items using an RQL query"
    String description() default "Search by RQL query"
    String response200mediaType() default ""
}