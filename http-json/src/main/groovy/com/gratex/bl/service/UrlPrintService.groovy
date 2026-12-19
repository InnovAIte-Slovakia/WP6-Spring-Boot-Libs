package com.gratex.bl.service


import com.gratex.bl.controller.DocumentRqlSearch
import com.gratex.bl.controller.GenericController
import com.gratex.bl.controller.JsonRest
import com.gratex.bl.controller.print.PrintDto
import com.gratex.bl.controller.print.PrintProcess
import com.gratex.bl.generator.Description
import groovy.transform.CompileStatic
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponses
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.ApplicationContext
import org.springframework.core.annotation.AnnotatedElementUtils
import org.springframework.core.annotation.AnnotationUtils
import org.springframework.stereotype.Component
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestMethod

import java.lang.reflect.Method
import java.util.function.Predicate

@Component
@CompileStatic
class UrlPrintService {

    protected static Logger log = LoggerFactory.getLogger(UrlPrintService)

    @Autowired
    ApplicationContext applicationContext

    Set<PrintDto> printController(String[] conMap, Object controler, Predicate<PrintDto> filter, boolean includeModels, Object dispatcher = null) {
        Set<PrintDto> sb = new HashSet<>()

        for(Method m : controler.class.getMethods() ){
            RequestMapping mtMapp = AnnotatedElementUtils.findMergedAnnotation(m,RequestMapping.class)
            if(mtMapp == null)
                continue

   //         SchemaRef schemaRef = m.getAnnotation(SchemaRef)
            Description cntrDoc = AnnotatedElementUtils.findMergedAnnotation(m,Description.class)
            ApiResponses apiResponses = AnnotatedElementUtils.findMergedAnnotation(m,ApiResponses.class)
            Operation apiOperation = AnnotatedElementUtils.findMergedAnnotation(m,Operation.class)
            DocumentRqlSearch documentRqlSearch = AnnotationUtils.findAnnotation(m, DocumentRqlSearch.class)
            if(documentRqlSearch == null && dispatcher != null) {
                try {
                    Method dispatcherMethod = dispatcher.class.getMethod(m.name, m.parameterTypes)
                    documentRqlSearch = AnnotationUtils.findAnnotation(dispatcherMethod, DocumentRqlSearch.class)
                } catch(NoSuchMethodException ignored) {}
            }

            String [] mtVal = mtMapp.value()?:[''] as String[]
            for(RequestMethod t : mtMapp.method()){
                for (String s1 : conMap) {
                    for (String s2 : mtVal) {

                        if (s1.endsWith("/") && s2.startsWith("/"))
                            s2 = s2.substring(1)

                        if (!s1.endsWith("/") && !s2.startsWith("/"))
                            s2 = '/' + s2

                        String url = s1 + s2
                        if(!url.startsWith("/"))
                            url = "/" + url
                        
                        String[] produces = mtMapp.produces()
                        if(!produces) produces = null

                        String[] consumes = mtMapp.consumes()
                        if(!consumes) consumes = null

                        def dto = new PrintDto(
                                endpoint :m,
                                method :t,
                                url:url,
                                produces:produces,
                                consumes:consumes,
                                description:cntrDoc?.value(),
                                references:cntrDoc?.references(),
                                clients:cntrDoc?.clients()
                        )

/*                        if(schemaRef != null){
                            if(schemaRef.modelBeanIn() != EntityModel.class){
                                dto.modelIn = applicationContext.getBean(schemaRef.modelBeanIn())?.model
                                dto.schemaTypeIn = schemaRef.schemaTypeIn()
                                dto.schemaIn = schemaRef.schemaIn()
                            }
                            if(schemaRef.modelBeanOut() != EntityModel.class){
                                dto.modelOut = applicationContext.getBean(schemaRef.modelBeanOut())?.model
                                dto.schemaTypeOut = schemaRef.schemaTypeOut()
                                dto.schemaOut = schemaRef.schemaOut()
                            }
                        }*/

                        if(apiOperation)
                            dto.apiOperation = apiOperation

                        if(apiResponses)
                            dto.responses = apiResponses.value()

                        if(documentRqlSearch) {
                            dto.rqlSummary = documentRqlSearch.summary()
                            dto.rqlDescription = documentRqlSearch.description()
                            dto.rqlResponse200mediaType = documentRqlSearch.response200mediaType() ?: null
                        }

                        sb.add(dto)
                    }
                }
            }

        }

        if(controler instanceof  PrintProcess){
            sb = ((PrintProcess)controler).process(sb, includeModels)
        }

        if ( filter != null ) {
            sb = sb.findAll { filter.test(it) }
        }

        return sb

    }

/*    Object print(HttpServletRequest req, HttpServletResponse res, Predicate<PrintDto> filter, Map params=null) throws Exception {

        if(buildInfoETag.apply(req, res)){
            return null
        }

        Map<String, Object> controllers = listableBeanFactory.getBeansWithAnnotation(Controller.class)
        List<String> modules = (List<String>)params?.modules
        boolean includeModels = (boolean)params?.includeModels
        Set<PrintDto> sb = new HashSet<>()
        for(Object cntr : controllers.values() ){
            if ( cntr instanceof GenericController) {
                Map<String, JsonRest> cntrs = ((GenericController)cntr).getControllers()
                cntrs.each {
                    String k, JsonRest v ->
                        if ( modules != null ) {
                            if (!v.modules?.find { modules.contains(it) })
                                return
                        }

                        sb.addAll( printController(['/' + k] as String[], v, filter, includeModels) )
                }
            } else {
                if ( modules != null ) {
                    if ( cntr instanceof DocumentationModuleInfo ) {
                        if ( !cntr.modules?.find { modules.contains(it) } )
                            continue
                    } else
                        continue
                }
                RequestMapping cntrMapp = AnnotatedElementUtils.findMergedAnnotation(cntr.class,RequestMapping.class)
                String[] conMap = cntrMapp == null ? ([''] as String[]) : cntrMapp.value()
                sb.addAll( printController(conMap, cntr, filter, includeModels) )
            }
        }

        return sb
    }*/

    Object print(Map<String, Object> controllers, Predicate<PrintDto> filter, Map params=null) throws Exception {

        List<String> modules = (List<String>)params?.modules
        boolean includeModels = (boolean)params?.includeModels
        Set<PrintDto> sb = new HashSet<>()
        for(Object cntr : controllers.values() ){
            if ( cntr instanceof GenericController) {
                Map<String, JsonRest> cntrs = ((GenericController)cntr).getControllers()
                cntrs.each {
                    String k, JsonRest v ->
                        if ( modules != null ) {
                            if (!v.modules?.find { modules.contains(it) })
                                return
                        }

                        sb.addAll( printController(['/' + k] as String[], v, filter, includeModels, cntr) )
                }
            }
        }

        return sb
    }

/*    SortedSet printPatterns(HttpServletRequest req, HttpServletResponse res, Predicate<PrintDto> filter) throws Exception {

        SortedSet patterns = new TreeSet()

        def printDtos = print(req, res, filter)
        def postPrintDtos = printDtos.findAll{
            PrintDto dto = (PrintDto)it
            String url = dto.url
            if ( url.endsWith('/multi') || url.endsWith('/ndjson') || url.endsWith('/multiCsv'))
                return false

            String method = dto.method.name()
            return "POST"== method || "PUT" == method
        }

        postPrintDtos?.each { Object input ->
            PrintDto printDto = (PrintDto) input
            patterns.add( printDto.url )
        }

        return patterns
    }*/

}