// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.config

import com.fasterxml.jackson.databind.ObjectMapper
import com.gratex.bl.controller.print.PrintDto
import com.gratex.bl.etag.BuildInfoETag
import com.gratex.bl.events.AkkaInit
import com.gratex.bl.filter.CommonsRequestLoggingFilter
import com.gratex.bl.mapper.serializers.SchemaValidatorInterceptor
import com.gratex.bl.service.UrlPrintService
import groovy.transform.CompileStatic
import io.swagger.v3.oas.annotations.enums.ParameterIn
import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.Operation
import io.swagger.v3.oas.models.PathItem
import io.swagger.v3.oas.models.Paths
import io.swagger.v3.oas.models.examples.Example
import io.swagger.v3.oas.models.media.Content
import io.swagger.v3.oas.models.media.MediaType
import io.swagger.v3.oas.models.media.Schema
import io.swagger.v3.oas.models.media.StringSchema
import io.swagger.v3.oas.models.parameters.Parameter
import io.swagger.v3.oas.models.parameters.RequestBody
import io.swagger.v3.oas.models.responses.ApiResponse
import io.swagger.v3.oas.models.responses.ApiResponses
import io.swagger.v3.oas.models.tags.Tag
import org.springframework.beans.BeansException
import org.springframework.beans.factory.ListableBeanFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.context.event.ApplicationStartedEvent
import org.springframework.boot.web.servlet.FilterRegistrationBean
import org.springframework.context.ApplicationContext
import org.springframework.context.ApplicationContextAware
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.context.event.EventListener
import org.springframework.core.annotation.Order
import org.springframework.http.converter.HttpMessageConverters
import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.RequestMethod
import org.springframework.web.filter.CharacterEncodingFilter
import org.springframework.web.filter.ForwardedHeaderFilter
import org.springframework.web.servlet.config.annotation.CorsRegistry
import org.springframework.web.servlet.config.annotation.InterceptorRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer

import java.nio.charset.StandardCharsets

@CompileStatic
@Import(CoreConfig)
class WebJsonConfig implements WebMvcConfigurer, ApplicationContextAware/*, InitializingBean */{


    @Autowired
    AkkaInit akkaInit

//    private UrlGroupingInterceptor elasticInterceptor = new UrlGroupingInterceptor();
//    private UserCheckInterceptor userCheckInterceptor = new UserCheckInterceptor();

//    private TracingSpringInterceptorDecorator tracingSpringSpanDecorator = new TracingSpringInterceptorDecorator()

    ApplicationContext context

    //@Lazy @Autowired
//    UserCheckAfterLogin userCheckAfterLogin

//    @Value('${opentracing.spring.enabled:false}')
//    private boolean opentracingSpringEnabled

    @Override
    void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        context = applicationContext
    }

    @Override
    void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new SchemaValidatorInterceptor())
        /* if (opentracingSpringEnabled)
            registry.addInterceptor(new TracingHandlerInterceptor(TracerX.get('spring'), [tracingSpringSpanDecorator] as List<HandlerInterceptorSpanDecorator>))
        registry.addInterceptor(elasticInterceptor)
        registry.addInterceptor(userCheckInterceptor) */
    }

    /* @Override
    void configurePathMatch(PathMatchConfigurer configurer) {
        super.configurePathMatch(configurer)
        configurer.setUseSuffixPatternMatch(true)
        configurer.setUseTrailingSlashMatch(true)
    } */

    @EventListener(ApplicationStartedEvent.class)
    void init(){
    }


    /** org.springframework.boot.autoconfigure.security.SecurityProperties#DEFAULT_FILTER_ORDER = -100 */
    @Bean
    @Order(value = -99) // abo -101
    CommonsRequestLoggingFilter loggingFilter() {
        CommonsRequestLoggingFilter filter = new CommonsRequestLoggingFilter()
        filter.setIncludeQueryString(true)
        filter.setIncludeHeaders(true)
        filter.setIncludePayload(true)
        filter.setMaxPayloadLength(10000) // default is 50 bytes
        return filter
    }

/* @Value('${application.upload.size:10485760}')
    private long maxUploadSize

    @Bean
    MultipartResolver multipartResolver() {
        CommonsMultipartResolver multipartResolver = new CommonsMultipartResolver()
        multipartResolver.setMaxUploadSize(maxUploadSize)
        return multipartResolver
    } */

    @Bean
    FilterRegistrationBean filterRegistrationBean() {
        FilterRegistrationBean registrationBean = new FilterRegistrationBean()
        CharacterEncodingFilter characterEncodingFilter = new CharacterEncodingFilter()
        characterEncodingFilter.setForceEncoding(true)
        characterEncodingFilter.setEncoding( StandardCharsets.UTF_8.toString())
        registrationBean.setFilter(characterEncodingFilter)
        return registrationBean
    }

    /* @Bean
    FilterRegistrationBean tracingFilter() {
        TracingFilter tracingFilter = new TracingFilter(TracerX.get('spring'), [ServletFilterSpanDecorator.STANDARD_TAGS, TracingSpringFilterDecorator.instance] as List<ServletFilterSpanDecorator>, null)

        FilterRegistrationBean filterRegistrationBean = new FilterRegistrationBean(tracingFilter)
        filterRegistrationBean.addUrlPatterns("/*")
        filterRegistrationBean.setOrder(Integer.MIN_VALUE)
        filterRegistrationBean.setAsyncSupported(true)

        return filterRegistrationBean
    } */

    // @Bean TracerMonitor tracerMonitor(){return TracerMonitor.INSTANCE;}

    /*
    @Bean Filter filter() {
        ForwardedHeaderFilter filter = new ForwardedHeaderFilter()
 //       filter.setRelativeRedirects(true)
        return filter
    }
     */
    @Bean
    ForwardedHeaderFilter forwardedHeaderFilter() {
        return new ForwardedHeaderFilter()
    }

    @Bean
    BuildInfoETag buildInfoETag(){
        return new BuildInfoETag()
    }

    @Value('${security.cors.allowed.origins:}')
    String allowedOrigin

    /**
     * adds global CORS for UI client application to avoid the need of proxies in dev environment
     * use value e.g. http://localhost:9000 where your UI application is running
     * @param registry
     */
    @Override
    void addCorsMappings(CorsRegistry registry) {
        if ( allowedOrigin )
            registry.addMapping("/**").allowedOrigins(allowedOrigin)
    }

    @Autowired
    UrlPrintService urlPrintService

//    @Autowired
//    private ListableBeanFactory listableBeanFactory

    @Value('${application.swagger:}')
    private String swaggerUrl

    @Override
    void configureMessageConverters(HttpMessageConverters.ServerBuilder builder) {
        builder.addCustomConverter(new ByteArrayToStringConverter())
    }

    @Bean
    OpenAPI customOpenAPI() {
        OpenAPI openAPI = new OpenAPI()

        String[] cntrNames = context.getBeanNamesForAnnotation(Controller.class)
        Map<String, Object> controllers = [:]
        for(String cntrName in cntrNames) {
            if(!cntrName.equals("openApiResource") && !cntrName.equals("swaggerWelcome") && !cntrName.equals("multipleOpenApiResource"))
                controllers.put(cntrName, context.getBean(cntrName))
        }

        List<PrintDto> printDtos = ((Set<PrintDto>) urlPrintService.print(controllers, null)).sort (it -> it.url)
        printDtos.removeAll( it-> it.url.contains("schema-swagger"))

        openAPI.addTagsItem(new Tag().name("generic-api-controller").description("Generic API Controller"))

        PathItem i
        for(PrintDto printDto in printDtos) {
            Paths paths = openAPI.getPaths()
            if(paths != null && paths.get(printDto.url)) {
                i = paths.get(printDto.url)
            } else {
                i = new PathItem()
            }

            switch(printDto.method) {
                case RequestMethod.GET:

                    /*i.get(new Operation().tags(["universal-api-controller"]).operationId(printDto.url + printDto.method.toString()).summary(printDto.description)
                            .responses(addResponses(printDto)))*/
                    i.get(addOperation(printDto))

                    if(printDto.produces && i.getGet().responses.get("200")) {
                        if(printDto.rqlResponse200mediaType) {
                            Content noSchemaContent = new Content()
                            noSchemaContent.addMediaType(printDto.rqlResponse200mediaType, new MediaType())
                            i.getGet().responses.get("200").content(noSchemaContent)
                        } else {
                            i.getGet().responses.get("200").content(getBodyContent(printDto, printDto.produces, "response"))
                        }
                    }

                    if(printDto.url.contains("{"))
                        addParameters(i.getGet(), printDto.url)

                    if(printDto.endpoint.name in [ 'findRql', 'exportCsvRql', 'exportXlsxRql' ])
                        printDto.url = printDto.url + "?{rqlQuery}"

                    break
                case RequestMethod.POST:
                    /*i.post(new Operation().tags(["universal-api-controller"]).operationId(printDto.url + printDto.method.toString())
                            .summary(printDto.description)
                            .responses(addResponses(printDto)))*/

                    i.post(addOperation(printDto))

                    if(printDto.consumes) {
                        i.getPost().requestBody(new RequestBody().content(getBodyContent(printDto, printDto.consumes, "request")))
                    }

                    if(printDto.produces && i.getPost().responses.get("200"))
                        i.getPost().responses.get("200").content(getBodyContent(printDto, printDto.produces, "response"))

                    if(printDto.produces && i.getPost().responses.get("201"))
                        i.getPost().responses.get("201").content(getBodyContent(printDto, printDto.produces, "response"))

                    if(printDto.url.contains("{"))
                        addParameters(i.getPost(), printDto.url)

                    break
                case RequestMethod.PUT:
                    /*i.put(new Operation().tags(["universal-api-controller"]).operationId(printDto.url + printDto.method.toString())
                            .summary(printDto.description)
                            .responses(addResponses(printDto)))*/

                    i.put(addOperation(printDto))

                    if(printDto.consumes) {
                        i.getPut().requestBody(new RequestBody().content(getBodyContent(printDto, printDto.consumes, "request")))
                    }

                    if(printDto.produces && i.getPut().responses.get("200"))
                        i.getPut().responses.get("200").content(getBodyContent(printDto, printDto.produces, "response"))

                    if(printDto.produces && i.getPut().responses.get("201"))
                        i.getPut().responses.get("201").content(getBodyContent(printDto, printDto.produces, "response"))

                    if(printDto.url.contains("{"))
                        addParameters(i.getPut(), printDto.url)

                    break
                case RequestMethod.DELETE:
                    /*i.delete(new Operation().tags(["universal-api-controller"]).operationId(printDto.url + printDto.method.toString()).summary(printDto.description)
                            .responses(addResponses(printDto)))*/

                    i.delete(addOperation(printDto))

                    if(printDto.consumes)
                        i.getDelete().requestBody(new RequestBody().content(getBodyContent(printDto, printDto.consumes, "request")))

                    if(printDto.produces && i.getDelete().responses.get("200"))
                        i.getDelete().responses.get("200").content(getBodyContent(printDto, printDto.produces, "response"))

                    if(printDto.url.contains("{"))
                        addParameters(i.getDelete(), printDto.url)

                    break
            }

            openAPI.path(printDto.url, i)
        }

        return openAPI

    }

    Operation addOperation(PrintDto printDto) {
        Operation operation = new Operation()

        ApiResponses apiResponses = new ApiResponses()

        io.swagger.v3.oas.annotations.responses.ApiResponse[] responses = printDto.apiOperation?.responses()
        for(io.swagger.v3.oas.annotations.responses.ApiResponse response in responses) {
            if(response.responseCode()) {
                ApiResponse apiResponse = new ApiResponse().description(response.description())

                // map content with examples from annotation
                io.swagger.v3.oas.annotations.media.Content[] contents = response.content()
                if(contents && contents.length > 0) {
                    Content content = new Content()
                    MediaType mt = new MediaType()

                    io.swagger.v3.oas.annotations.media.ExampleObject[] exampleObjects = contents[0].examples()
                    if(exampleObjects && exampleObjects.length > 0) {
                        ObjectMapper objectMapper = new ObjectMapper()
                        for(io.swagger.v3.oas.annotations.media.ExampleObject exObj in exampleObjects) {
                            Object parsedValue
                            try {
                                parsedValue = objectMapper.readValue(exObj.value(), Object.class)
                            } catch(Exception ex) {
                                parsedValue = exObj.value()
                            }
                            Example example = new Example()
                                    .summary(exObj.summary())
                                    .value(parsedValue)
                            mt.addExamples(exObj.name(), example)
                        }
                    }

                    String mediaType = contents[0].mediaType() ?: "application/json"
                    content.addMediaType(mediaType, mt)
                    apiResponse.content(content)
                }

                apiResponses.addApiResponse(response.responseCode(), apiResponse)
            }
        }

        io.swagger.v3.oas.annotations.Operation apiOperation = printDto.apiOperation

        String summary = printDto.rqlSummary ?: apiOperation?.summary()
        String description = printDto.rqlDescription ?: apiOperation?.description()

        operation
                .tags(["universal-api-controller"])
                .operationId(printDto.url + printDto.method.toString())
                .summary(summary)
                .description(description)
                .responses(apiResponses)

        return operation
    }

    ApiResponses addResponses(PrintDto printDto) {

       ApiResponses apiResponses = new ApiResponses()

        io.swagger.v3.oas.annotations.responses.ApiResponse[] responses = printDto.responses
        for(io.swagger.v3.oas.annotations.responses.ApiResponse response in responses) {
            if(response.responseCode())
                apiResponses.addApiResponse(response.responseCode(), new ApiResponse().description(response.description()))
        }

        return apiResponses
    }

    private Content getBodyContent(PrintDto printDto, String[] mediaTypes, String type) {

        Content content = new Content()
        String ref = type == "request" ? (printDto.schemaIn != null ? printDto.schemaIn : "") : (printDto.schemaOut != null ? printDto.schemaOut : "")

        Schema schema = null

        if(!ref.isEmpty()) {
            schema = new Schema<>()
            schema.set$ref((swaggerUrl ? swaggerUrl : "../../../svc") + ref.replace("schema", "schema-swagger"))
        }

        for(String mediaType in mediaTypes) {
            MediaType mt = new MediaType()
            if(mediaType.contains("json")) {
                if(schema)
                    mt.setSchema(schema)

                content.addMediaType(mediaType.toString(), mt)
            } else {
                Schema s = new Schema<>()
                s.setType("string")
                mt.setSchema(s)
                content.addMediaType(mediaType.toString(), mt)
            }
        }

        return content
    }

    void addParameters(Operation operation, String url) {
        List parameters = url.findAll("\\{(.*?)\\}")

        for(parameter in parameters) {
            Parameter param = new Parameter()
                    .in(ParameterIn.HEADER.toString())
                    .schema(new StringSchema())
                    .name(parameter)
                    .required(true)

            operation.addParametersItem(param)
        }

    }

}
