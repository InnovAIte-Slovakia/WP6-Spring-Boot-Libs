package com.gratex.bl.controller

import com.fasterxml.jackson.databind.JsonNode
import com.gratex.bl.application.ApplicationEnvironmentStatic
import com.gratex.bl.exception.FrameworkException
import com.gratex.bl.exception.code.ApplicationExceptions
import com.gratex.bl.generator.Description
import com.gratex.bl.interfaces.persistence.dms.FileInfo
import com.gratex.bl.interfaces.service.GetOptions
import com.gratex.bl.observability.ObservabilityUtils
import com.gratex.bl.service.JsonSchemaPostService
import groovy.transform.CompileStatic
import io.opentelemetry.api.trace.Span
import io.swagger.v3.oas.annotations.Hidden
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.factory.InitializingBean
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.ApplicationContext
import org.springframework.core.annotation.AnnotationUtils
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.servlet.HandlerMapping

import java.time.LocalDate
import java.util.concurrent.TimeUnit
import java.util.function.Supplier

@Hidden
@CompileStatic
class JsonGenericRestController  implements InitializingBean, GenericController {

    Map <String,JsonRest> restControllers

    Set <String> postMethodNames

    @Autowired
    ApplicationContext applicationContext

    protected String trimSlash(String url) {
        if ( url.startsWith('/') )
            url = url.substring(1)
        if ( url.endsWith('/'))
            url = url.substring(0,url.length()-1)

        return url
    }

    @Override
    Map<String,JsonRest> getControllers() {
        return restControllers
    }

    @Override
    boolean isPostMethodName(String methodName) {
        postMethodNames.contains(methodName)
    }

    @Override
    void afterPropertiesSet() throws Exception {
        Map <String,JsonRest> allControllers = applicationContext.getBeansOfType(JsonRest.class)
        restControllers = [:]
        RequestMapping mappings = AnnotationUtils.findAnnotation(this.class,RequestMapping.class)
        for ( String genericUrl :mappings.value() ) {

            String[] genericParts = trimSlash(genericUrl).split('/')
            restControllers << allControllers.findAll {
                String k, JsonRest v->
                    String[] parts = trimSlash(k).split('/')
                    if ( genericParts.length != parts.length)
                        return false

                    for ( int i = 0 ; i < parts.length ; i++ ) {
                        if ( genericParts[i].startsWith('{') && genericParts[i].endsWith('}'))
                            continue
                        if ( genericParts[i] != parts[i])
                            return false
                    }
                    return true

            }
        }

        postMethodNames = new HashSet<>()
        for ( JsonRest jsonRest : restControllers.values()) {
            if ( jsonRest instanceof JsonRestPost) {
                JsonSchemaPostService service = (JsonSchemaPostService) jsonRest.service
                postMethodNames.addAll(service.getPostMethods().keySet())
            }
        }
    }

    protected <T extends JsonRest> T get(Class<T> cls, String parentId, String rootEntityId, HttpServletRequest request, int removeSlashes) {
        get(cls, parentId, rootEntityId, request, removeSlashes, true)
    }

    protected <T extends JsonRest> T get(Class<T> cls, String parentId, String rootEntityId, HttpServletRequest request, int removeSlashes, boolean fail) {
        String uri = request.getRequestURI().substring(request.getContextPath().length())
        int fromIndex = uri.length()
        for ( int i = 0 ; i < removeSlashes ; i++ ) {
            fromIndex = uri.lastIndexOf('/', fromIndex -1)
        }

        String controllerName = uri.substring(1,fromIndex)
        JsonRest controller
        if ( parentId || rootEntityId ) {
            Map.Entry entry = restControllers.find (
                    (k, v ) -> {
                    String replaced = k
                    if ( parentId )
                        replaced = replaced.replace('{parentId}', parentId)

                    if ( rootEntityId )
                        replaced = replaced.replace('{rootEntityId}', rootEntityId)

                    return replaced == controllerName

            })

            controller = entry?.value
        } else
            controller = restControllers[controllerName]

        if ( controller == null)
            throw new FrameworkException(ApplicationExceptions.RESOURCE_NOT_FOUND, null, controllerName)

        if ( !cls.isAssignableFrom(controller.class) ) {
            if(!fail) return null
            throw new FrameworkException( ApplicationExceptions.METHOD_NOT_ALLOWED,
                    [expectedControllerType:controller.class.simpleName] ,null,
                    uri)

        }

        return (T)controller

    }

    String updateSpan (HttpServletRequest request, JsonRest controller, String attr = null) {
        String uriTemplate = (String) request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE)


        Map<String, String> uriVariables = (Map<String, String>) request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE)

        List<String> variablesToReplace = ['controller']

        if ( attr != null )
            variablesToReplace.add(attr)

        // 4. Cyklom prejdeme len tie premenné, ktoré chcete dosadiť
        String resultUri = uriTemplate
        for (varName in uriVariables) {
            if (!variablesToReplace.contains(varName.key))
                continue
            resultUri = resultUri.replace("{" + varName.key + "}", varName.value)

        }

        Span span = Span.current()
        span.setAttribute('controller', controller.beanName)
        // POST /gnotheia-pp/svc/poly-context/{controller}/
        span.updateName(request.getMethod() + ' ' + resultUri)
        return resultUri
    }

    def <T> T responseMetrics (JsonRest controller, String uri, String operation, Supplier<T> closure ) {
        Long startTime = System.currentTimeMillis()
        T response = closure.get()

        Long elapsed = System.currentTimeMillis() - startTime

        ObservabilityUtils.timer(ApplicationEnvironmentStatic.applicationGroup + '_controller_call_duration', [
                'uri': uri,
                'operation': operation,
                'controller' : controller.beanName
        ], elapsed, TimeUnit.MILLISECONDS)

        return response
    }

    ResponseEntity<?> redirectToCleanUrl(HttpServletRequest request) {
        // 1. Get the raw relative URI from the request (e.g., "/gko/svc/pm/task/TSK-123/")
        String rawUri = request.getRequestURI()

        // 2. Remove only the very last trailing slash
        String cleanUri = rawUri.substring(0, rawUri.length() - 1)

        // 3. Append query parameters back if they exist (e.g., "?status=open")
        String queryString = request.getQueryString()
        if (queryString != null) {
            cleanUri += "?" + queryString
        }

        // 4. Issue a 308 Permanent Redirect to preserve the HTTP method and body payload
        return ResponseEntity
                .status(HttpStatus.PERMANENT_REDIRECT)
                .location(URI.create(cleanUri))
                .build()
    }

    @GetMapping(value = "/model/post/request", produces =  MediaType.APPLICATION_JSON_VALUE)
    def modelCreate(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            HttpServletRequest request) {
        JsonRestCreate controller = get(JsonRestCreate.class, parentId, rootEntityId, request, 3)
        updateSpan( request, controller)
        controller.modelCreate(parentId, rootEntityId)
    }

    @GetMapping(value = "/schema/post/request", produces =  MediaType.APPLICATION_JSON_VALUE)
    def schemaCreate(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            HttpServletRequest request, HttpServletResponse res) {
        JsonRestCreate controller = get(JsonRestCreate.class, parentId, rootEntityId, request, 3)
        updateSpan( request, controller)
        controller.schemaCreate(parentId, rootEntityId,request,res)
    }

    @GetMapping(value = "/schema-swagger/post/request", produces =  MediaType.APPLICATION_JSON_VALUE)
    def schemaSwaggerCreate(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            HttpServletRequest request, HttpServletResponse res) {
        JsonRestCreate controller = get(JsonRestCreate.class, parentId, rootEntityId, request, 3)
        updateSpan( request, controller)
        controller.schemaSwaggerCreate(parentId, rootEntityId,request,res)
    }

    //@Override
    @PostMapping(value = "/", consumes =  MediaType.APPLICATION_JSON_VALUE,produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    ResponseEntity<?> create(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            @RequestBody JsonNode node,
            HttpServletRequest request){
        JsonRestCreate controller = get(JsonRestCreate.class, parentId, rootEntityId, request, 1)
        String uri = updateSpan( request, controller)
        responseMetrics ( controller , uri, 'create', () ->
                controller.create(parentId, rootEntityId, node, request)  )
    }

    @PostMapping(value='/{entityId}/action/{action}', consumes = MediaType.APPLICATION_JSON_VALUE,produces = MediaType.APPLICATION_JSON_VALUE )
    ResponseEntity<?> updateAction(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            @PathVariable(name = "entityId") String entityId,
            @PathVariable(name = "action") String action,
            @RequestBody JsonNode node,
            HttpServletRequest request) {
        JsonRestWorkflow controller = get(JsonRestWorkflow.class,  parentId, rootEntityId, request, 3)
        String uri = updateSpan( request, controller, 'action' )
        responseMetrics ( controller , uri, 'update-action', () ->
            controller.updateAction(parentId, rootEntityId, entityId, action, node, request))
    }

    @GetMapping(value="/create-info",produces =  MediaType.APPLICATION_JSON_VALUE)
    Object createInfo(            @PathVariable(required=false, name = "parentId") String parentId,
                                          @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
                                          @RequestParam Map<String, String> map,
                                  HttpServletRequest request) {
        JsonRestCreate controller = get(JsonRestCreate.class,  parentId, rootEntityId, request, 1)
        String uri = updateSpan( request, controller)
        responseMetrics ( controller , uri, 'create-info', () ->
                controller.createInfo(parentId, rootEntityId, map))
    }

//
//    @PostMapping(value='/{entityId}/action/{action}' )
//    ResponseEntity<?> updateAction(
//            @PathVariable(required=false, name = "parentId") String parentId,
//            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
//            @PathVariable(name = "entityId") String entityId,
//            @PathVariable(name = "action") String action,
//            HttpServletRequest request) {
//        JsonRestWorkflow controller = get(JsonRestWorkflow.class,  parentId, rootEntityId, request, 3)
//        String uri = updateSpan( request, controller, 'action' )
//        responseMetrics ( controller , uri, 'update-action', () ->
//                controller.updateAction(parentId, rootEntityId, entityId, action, null, request))
//    }

    @DeleteMapping(value='/{entityId}' )
    ResponseEntity<?> delete(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            @PathVariable(name = "entityId") String entityId,
            HttpServletRequest request) {
        JsonRestDelete controller = get(JsonRestDelete.class, parentId, rootEntityId, request, 1)
        String uri = updateSpan( request, controller )
        responseMetrics ( controller , uri, 'update-action', () ->
            controller.delete(parentId, rootEntityId, entityId,request))
    }

    @GetMapping(value = "/{entityId}/schema/get/response", produces =  MediaType.APPLICATION_JSON_VALUE)
    def schemaGetEntityId(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            HttpServletRequest request,
            HttpServletResponse res) {
        JsonRestRead controller = get(JsonRestRead.class, parentId, rootEntityId, request, 4)
        updateSpan( request, controller)
        controller.schemaGet(parentId, rootEntityId,request,res )
    }

    @GetMapping(value = "/{entityId}/schema-swagger/get/response", produces =  MediaType.APPLICATION_JSON_VALUE)
    def schemaSwaggerGetEntityId(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            HttpServletRequest request,
            HttpServletResponse res) {
        JsonRestRead controller = get(JsonRestRead.class, parentId, rootEntityId, request, 4)
        updateSpan( request, controller)
        controller.schemaSwaggerGet(parentId, rootEntityId,request,res )
    }

    @GetMapping(value = "/schema/get/response", produces =  MediaType.APPLICATION_JSON_VALUE)
    def schemaGet(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            HttpServletRequest request,
            HttpServletResponse res) {
        JsonRestRead controller = get(JsonRestRead.class, parentId, rootEntityId, request, 3)
        updateSpan( request, controller)
        controller.schemaGet(parentId, rootEntityId,request,res )
    }

    @GetMapping(value = "/schema-swagger/get/response", produces =  MediaType.APPLICATION_JSON_VALUE)
    def schemaSwaggerGet(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            HttpServletRequest request,
            HttpServletResponse res) {
        JsonRestRead controller = get(JsonRestRead.class, parentId, rootEntityId, request, 3)
        updateSpan( request, controller)
        controller.schemaSwaggerRqlGet(parentId, rootEntityId,request,res )
    }

    @GetMapping(value = "/model/get/response", produces =  MediaType.APPLICATION_JSON_VALUE)
    def modelGet(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            HttpServletRequest request) {
        JsonRestRead controller = get(JsonRestRead.class, parentId, rootEntityId, request, 3)
        updateSpan( request, controller)
        controller.modelGet(parentId, rootEntityId)
    }

    @GetMapping (value = '/{entityId}', produces = MediaType.APPLICATION_JSON_VALUE )
    def getByEntityId(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            @PathVariable(name = "entityId") String entityId,
            HttpServletRequest request) {
        JsonRestRead controller = get(JsonRestRead.class, parentId, rootEntityId, request, 1)
        String uri = updateSpan( request, controller)
        responseMetrics ( controller , uri, 'get-by-id', () ->
                controller.getByEntityId(parentId, rootEntityId, entityId))
    }

    @GetMapping (value = '/current/{groupId}', produces = MediaType.APPLICATION_JSON_VALUE )
    def getByGroupIdVersioned(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            @PathVariable(name = "groupId") String groupId,
            HttpServletRequest request) {
        JsonRestVersioned controller = get(JsonRestVersioned.class, parentId, rootEntityId, request, 2)
        String uri = updateSpan( request, controller)
        responseMetrics ( controller , uri, 'get-current-version-by-id', () ->
                controller.getByGroupIdVersioned(parentId, rootEntityId, groupId))
    }


    @GetMapping (value = '/', produces = MediaType.APPLICATION_JSON_VALUE)
    def findRql(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            HttpServletRequest request) {
        JsonRestRead controller = get(JsonRestRead.class, parentId, rootEntityId, request, 1)
        String uri = updateSpan( request, controller)
        responseMetrics ( controller , uri, 'find-rql', () ->
                controller.findRql(parentId, rootEntityId))
    }

    @GetMapping (value = '/history/', produces = MediaType.APPLICATION_JSON_VALUE)
    def findRqlHistory(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            HttpServletRequest request) {
        JsonRestUpdate controller = get(JsonRestUpdate.class, parentId, rootEntityId, request, 2)
        controller.findRqlHistory(parentId, rootEntityId)
    }

    @Description("Exports data to downloadable csv file by RQL query. The RQL query must contain the select() operator where client defines the columns to export including the order.")
    @GetMapping (value = '/export/csv/', produces = 'text/csv')
    def exportCsvRql(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            HttpServletRequest request) {
        JsonRestRead controller = get(JsonRestRead.class, parentId, rootEntityId, request, 3)
        String uri = updateSpan( request, controller)
        responseMetrics ( controller , uri, 'export-csv', () ->
                controller.exportCsvRql(parentId, rootEntityId))
    }

    @Description("Exports data to downloadable xlsx file by RQL query. The RQL query must contain the select() operator where client defines the columns to export including the order.")
    @GetMapping(value = "/export/xlsx/",produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    def exportXlsxRql(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            HttpServletRequest request) {
        JsonRestRead controller = get(JsonRestRead.class, parentId, rootEntityId, request, 3)
        String uri = updateSpan( request, controller)
        responseMetrics ( controller , uri, 'export-xlsx', () ->
                controller.exportXlsxRql(parentId, rootEntityId))
    }


    @GetMapping (value = '/valid/{date}/', produces = MediaType.APPLICATION_JSON_VALUE)
    def findRqlVersioned(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            @PathVariable(name = "date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            HttpServletRequest request) {
        JsonRestVersioned controller = get(JsonRestVersioned.class, parentId, rootEntityId, request, 3)
        String uri = updateSpan( request, controller)
        responseMetrics ( controller , uri, 'find-rql-versioned', () ->
                controller.findRqlVersioned(parentId, rootEntityId, date))
    }

    @GetMapping (value = '/current/', produces = MediaType.APPLICATION_JSON_VALUE)
    def findRqlVersioned(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            HttpServletRequest request) {
        JsonRestVersioned controller = get(JsonRestVersioned.class, parentId, rootEntityId, request, 2)
        String uri = updateSpan( request, controller)
        responseMetrics ( controller , uri, 'find-rql-current-version', () ->
                controller.findRqlVersionedCurrent(parentId, rootEntityId))
    }

    @GetMapping (value = '/valid/{dateFrom}/{dateTo}', produces = MediaType.APPLICATION_JSON_VALUE)
    def findRqlVersioned(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            @PathVariable(name = "dateFrom") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @PathVariable(name = "dateTo") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            HttpServletRequest request) {
        JsonRestVersioned controller = get(JsonRestVersioned.class, parentId, rootEntityId, request, 3)
        String uri = updateSpan( request, controller)
        responseMetrics ( controller , uri, 'find-rql-versioned', () ->
                controller.findRqlVersioned(parentId, rootEntityId, dateFrom, dateTo))
    }

    @GetMapping(value = "/{methodNameOrId}/schema/post/request", produces =  MediaType.APPLICATION_JSON_VALUE)
    def schemaRequest(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            @PathVariable(name = "methodNameOrId") String methodNameOrId,
            HttpServletRequest request, HttpServletResponse res) {

        JsonRest controller = get(JsonRest.class, parentId, rootEntityId, request, 4)


        if ( controller instanceof  JsonRestUpdate ) {
            updateSpan( request, controller)
            ((JsonRestUpdate)controller).schemaUpdate(parentId, rootEntityId,request,res)
        }
        else if ( controller instanceof  JsonRestPost ) {
            updateSpan( request, controller, '{methodNameOrId}')
            ((JsonRestPost)controller).schemaRequest(methodNameOrId,request,res)
        }

    }

    @GetMapping(value = "/{methodNameOrId}/schema-swagger/post/request", produces =  MediaType.APPLICATION_JSON_VALUE)
    def schemaSwaggerUpdate(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            @PathVariable(name = "methodNameOrId") String methodNameOrId,
            HttpServletRequest request, HttpServletResponse res) {

        JsonRest controller = get(JsonRest.class, parentId, rootEntityId, request, 4)

        if ( controller instanceof  JsonRestUpdate ) {
            updateSpan( request, controller)
            ((JsonRestUpdate)controller).schemaSwaggerUpdate(parentId, rootEntityId,request,res)
        }
        else if ( controller instanceof  JsonRestPost ) {
            updateSpan( request, controller, '{methodNameOrId}')
            ((JsonRestPost)controller).schemaSwaggerRequest(methodNameOrId,request,res)
        }

    }

    @GetMapping(value = "/{methodNameOrId}/model/post/request", produces =  MediaType.APPLICATION_JSON_VALUE)
    def modelRequest(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            @PathVariable(name = "methodNameOrId") String methodNameOrId,
            HttpServletRequest request) {

        JsonRest controller = get(JsonRest.class, parentId, rootEntityId, request, 4)

        if ( controller instanceof  JsonRestUpdate ) {
            updateSpan( request, controller)
            ((JsonRestUpdate)controller).modelUpdate(parentId, rootEntityId)
        }
        else if ( controller instanceof  JsonRestPost ) {
            updateSpan( request, controller, '{methodNameOrId}')
            ((JsonRestPost)controller).modelRequest(methodNameOrId)
        }

    }

    @GetMapping(value = "/{id}/action/{action}/schema/post/request", produces =  MediaType.APPLICATION_JSON_VALUE)
    def schemaAction(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            @PathVariable(name = "action") String action,
            HttpServletRequest request,
            HttpServletResponse res) {

        JsonRestWorkflow controller = get(JsonRestWorkflow.class,  parentId, rootEntityId, request, 6)
        updateSpan( request, controller, '{action}')
        controller.schemaAction(parentId, rootEntityId,request,res)
    }

    @GetMapping(value = "/{id}/action/{action}/schema-swagger/post/request", produces =  MediaType.APPLICATION_JSON_VALUE)
    def schemaSwaggerAction(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            @PathVariable(name = "action") String action,
            HttpServletRequest request,
            HttpServletResponse res) {

        JsonRestWorkflow controller = get(JsonRestWorkflow.class,  parentId, rootEntityId, request, 6)
        updateSpan( request, controller, '{action}')
        controller.schemaSwaggerAction(parentId, rootEntityId,request,res)
    }

    @GetMapping(value = "/{id}/action/{action}/model/post/request", produces =  MediaType.APPLICATION_JSON_VALUE)
    def modelAction(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            @PathVariable(name = "action") String action,
            HttpServletRequest request) {

        JsonRestWorkflow controller = get(JsonRestWorkflow.class,  parentId, rootEntityId, request, 6)
        updateSpan( request, controller, '{action}')
        controller.modelAction(parentId, rootEntityId)
    }


    @GetMapping(value = "/{methodName}/schema/post/response", produces =  MediaType.APPLICATION_JSON_VALUE)
    def schemaResponse(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            @PathVariable(name = "methodName") String methodName,
            HttpServletRequest request,
            HttpServletResponse res) {
        JsonRestPost controller = get(JsonRestPost.class,  parentId, rootEntityId, request, 4)
        updateSpan( request, controller, '{methodName}')
        return controller.schemaResponse(methodName, request,res )
    }

    @GetMapping(value = "/{methodName}/schema-swagger/post/response", produces =  MediaType.APPLICATION_JSON_VALUE)
    def schemaSwaggerResponse(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            @PathVariable(name = "methodName") String methodName,
            HttpServletRequest request,
            HttpServletResponse res) {
        JsonRestPost controller = get(JsonRestPost.class,  parentId, rootEntityId, request, 4)
        updateSpan( request, controller, '{methodName}')
        return controller.schemaSwaggerResponse(methodName, request,res )
    }


    @GetMapping(value = "/{methodName}/model/post/response", produces =  MediaType.APPLICATION_JSON_VALUE)
    def modelResponse(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            @PathVariable(name = "methodName") String methodName,
            HttpServletRequest request) {
        JsonRestPost controller = get(JsonRestPost.class,  parentId, rootEntityId, request, 4)
        updateSpan( request, controller, '{methodName}')
        return controller.modelResponse(methodName )
    }

    @GetMapping(value = "/multi/schema-swagger/post/request", produces =  MediaType.APPLICATION_JSON_VALUE)
    def schemaSwaggerMultiUpdate(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            HttpServletRequest request, HttpServletResponse res) {
        JsonRestMultiUpdate controller = get(JsonRestMultiUpdate.class, parentId, rootEntityId, request, 4)
        updateSpan( request, controller)
        return controller.schemaSwaggerMulti(parentId, rootEntityId,request,res)
    }

    @GetMapping(value = "/multi/schema/post/request", produces =  MediaType.APPLICATION_JSON_VALUE)
    def schemaMultiUpdate(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            HttpServletRequest request, HttpServletResponse res) {
        JsonRestMultiUpdate controller = get(JsonRestMultiUpdate.class, parentId, rootEntityId, request, 4)
        updateSpan( request, controller)
        return controller.schemaMulti(parentId, rootEntityId,request,res)
    }

/*    @ApiResponses(value = [
        @ApiResponse(responseCode = '200', description  = "Success|OK"),
        @ApiResponse(responseCode = '401', description = "not authorized!"),
        @ApiResponse(responseCode = '403', description = "forbidden!!!"),
        @ApiResponse(responseCode = '404', description = "not found!!!")
    ])*/
    @PostMapping(value = "/multi", consumes =  MediaType.APPLICATION_JSON_VALUE, produces =  MediaType.APPLICATION_JSON_VALUE)
    List<?> multi(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            HttpServletRequest request){
        JsonRestMultiUpdate controller = get(JsonRestMultiUpdate.class,  parentId, rootEntityId, request, 1)
        String uri = updateSpan( request, controller)
        responseMetrics ( controller , uri, 'multi-update', () ->
            controller.multi(parentId, rootEntityId, request))

    }

    @RequestMapping (value = '/{entityId}/', produces = MediaType.APPLICATION_JSON_VALUE )
    def handleEntityIdTrailingSlash(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            @PathVariable(name = "entityId") String entityId,
            HttpServletRequest request) {
        get(JsonRestRead.class, parentId, rootEntityId, request, 2)
        redirectToCleanUrl(request)
    }

    @PostMapping(value = "/multiCsv", consumes = 'text/csv', produces =  MediaType.APPLICATION_JSON_VALUE)
    List<?> multiCsv(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            HttpServletRequest request){
        JsonRestMultiUpdate controller = get(JsonRestMultiUpdate.class,  parentId, rootEntityId, request, 1)
        String uri = updateSpan( request, controller)
        responseMetrics ( controller , uri, 'multi-update-csv', () ->
            controller.multiCsv(parentId, rootEntityId, request))

    }

    @PostMapping(value = "/ndjson", consumes =  "application/x-ndjson",produces =  MediaType.APPLICATION_JSON_VALUE)
    List<?> ndjson(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            @RequestBody String dataLines, HttpServletRequest request,HttpServletResponse response){
        JsonRestMultiUpdate controller = get(JsonRestMultiUpdate.class,  parentId, rootEntityId, request, 1)
        String uri = updateSpan( request, controller)
        responseMetrics ( controller , uri, 'multi-update-ndjson', () ->
            controller.ndjson(parentId, rootEntityId, dataLines, request, response))

    }
    @PostMapping(value = "/{methodNameOrId}", consumes =  MediaType.APPLICATION_JSON_VALUE, produces =  MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<?> updateOrPost(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            @PathVariable(name = "methodNameOrId") String methodNameOrId,
            @RequestBody(required=false) JsonNode json,
            HttpServletRequest request,
            HttpServletResponse response) {
        JsonRest controller = get(JsonRest.class,  parentId, rootEntityId, request, 1)
        if ( controller instanceof  JsonRestUpdate ) {
            String uri = updateSpan( request, controller)
            responseMetrics ( controller , uri, 'update', () ->
                controller.update(parentId, rootEntityId, methodNameOrId, json, request))
        } else if ( controller instanceof  JsonRestPost ) {
            String uri = updateSpan( request, controller, '{methodNameOrId}')
            return responseMetrics ( controller , uri, 'post-method', () -> {
                Object result = controller.post(parentId, rootEntityId, methodNameOrId, json)
                return new ResponseEntity<Object>(result,
                        response.containsHeader('Location') ?
                                HttpStatus.CREATED :
                                (result != null ? HttpStatus.OK : HttpStatus.NO_CONTENT))
            })
        } else
            new ResponseEntity<Object>(HttpStatus.NOT_FOUND)

    }
/*
    @PostMapping(value='/{methodNameOrId}', consumes = MediaType.APPLICATION_JSON_VALUE )
    ResponseEntity<?> update(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            @PathVariable(name = "methodNameOrId") String methodNameOrId,
            @RequestBody JsonNode node,
            HttpServletRequest request) {
        JsonRestUpdate controller = get(JsonRestUpdate.class,  parentId, rootEntityId, request, 1, false)
        if(controller != null) {
            controller.update(parentId, rootEntityId, methodNameOrId, node, request)
        }else{
            JsonRestPost c2 = get(JsonRestPost.class,  parentId, rootEntityId, request, 1)
            new ResponseEntity(c2.post(parentId, rootEntityId, methodNameOrId, node), HttpStatus.OK)
        }
    }*/

    @GetMapping (value = '/{entityId}/dms/document/{fileId}', produces = MediaType.APPLICATION_JSON_VALUE )
    FileInfo getFileInfo(
            @PathVariable(name = "parentId", required = false) String parentId,
            @PathVariable(name = "rootEntityId", required = false) String rootEntityId,
            @PathVariable(name = "entityId") String entityId,
            @PathVariable(name = "fileId") String fileId ,
            HttpServletRequest request) {
        JsonRestDms controller = get(JsonRestDms.class, parentId, rootEntityId, request, 4)
        String uri = updateSpan( request, controller)
        responseMetrics ( controller , uri, 'dms-info', () ->
            controller.getFileInfo(parentId, rootEntityId, entityId,fileId))
    }

    @Description("Downloads document with given disposition response header set - for purposed of browser based user interface clients")
    @GetMapping(value = "/{entityId}/dms/document/{fileId}/content")
    void contentDocument(           @PathVariable(name = "parentId", required = false) String parentId,
                                    @PathVariable(name = "rootEntityId", required = false) String rootEntityId,
                                    @PathVariable(name = "entityId") String entityId,
                                    @PathVariable(name = "fileId") String fileId ,
                         HttpServletRequest request,
                         HttpServletResponse response) {
        JsonRestDms controller = get(JsonRestDms.class, parentId, rootEntityId, request, 5)
        String uri = updateSpan( request, controller)
        responseMetrics ( controller , uri, 'dms-content', () ->
            controller.contentDocument(parentId, rootEntityId, entityId,fileId, response))

    }

    @GetMapping(value = "/{entityId}/dms/document/{fileId}/content/download")
    void downloadDocument(           @PathVariable(name = "parentId", required = false) String parentId,
                                     @PathVariable(name = "rootEntityId", required = false) String rootEntityId,
                                     @PathVariable(name = "entityId") String entityId,
                                     @PathVariable(name = "fileId") String fileId ,
                          HttpServletRequest request,
                          HttpServletResponse response) {
        JsonRestDms controller = get(JsonRestDms.class, parentId, rootEntityId, request, 6)
        String uri = updateSpan( request, controller)
        responseMetrics ( controller , uri, 'dms-download', () ->
            controller.downloadDocument(parentId, rootEntityId, entityId,fileId, response))
    }

    @Description("Downloads thumbnail with given disposition response header set - for purposed of browser based user interface clients")
    @GetMapping(value = "/{entityId}/dms/document/{fileId}/thumbnail")
    void contentThumbnail(           @PathVariable(name = "parentId", required = false) String parentId,
                                     @PathVariable(name = "rootEntityId", required = false) String rootEntityId,
                                     @PathVariable(name = "entityId") String entityId,
                                     @PathVariable(name = "fileId") String fileId ,
                 HttpServletRequest request,
                 HttpServletResponse response) {
        JsonRestDms controller = get(JsonRestDms.class, parentId, rootEntityId, request, 5)
        String uri = updateSpan( request, controller)
        responseMetrics ( controller , uri, 'dms-thumbnail', () ->
            controller.contentThumbnail(parentId, rootEntityId, entityId,fileId, response))

    }

    @Description("Downloads thumbnail with given disposition response header unset for pure download of document")
    @GetMapping(value = "/{entityId}/dms/document/{fileId}/thumbnail/download")
    void downloadThumbnail(           @PathVariable(name = "parentId", required = false) String parentId,
                                      @PathVariable(name = "rootEntityId", required = false) String rootEntityId,
                                      @PathVariable(name = "entityId") String entityId,
                                      @PathVariable(name = "fileId") String fileId ,
                  HttpServletRequest request,
                  HttpServletResponse response) {
        JsonRestDms controller = get(JsonRestDms.class, parentId, rootEntityId, request, 6)
        String uri = updateSpan( request, controller)
        responseMetrics ( controller , uri, 'dms-download-thumbnail', () ->
                controller.downloadThumbnail(parentId, rootEntityId, entityId,fileId, response))
    }

}
