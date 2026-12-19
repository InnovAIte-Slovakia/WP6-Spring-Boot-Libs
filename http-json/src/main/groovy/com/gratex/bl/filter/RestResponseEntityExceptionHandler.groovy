package com.gratex.bl.filter

import com.fasterxml.jackson.databind.JsonNode
import com.gratex.bl.application.ApplicationEnvironmentStatic
import com.gratex.bl.exception.*
import com.gratex.bl.exception.code.InfrastructureExceptions
import com.gratex.bl.scope.ExecutionScopeCallable
import com.gratex.bl.utils.Pair
import groovy.transform.CompileStatic
import org.apache.commons.lang3.exception.ExceptionUtils

//import com.gratex.opentracing.TracerX

import org.apache.commons.logging.Log
import org.apache.commons.logging.LogFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.core.annotation.AnnotationUtils
import org.springframework.http.*
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter
import org.springframework.web.ErrorResponse
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.context.request.WebRequest
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler
import org.springframework.web.util.WebUtils

@CompileStatic
@ControllerAdvice
class RestResponseEntityExceptionHandler extends ResponseEntityExceptionHandler {



    @Autowired
    MappingJackson2HttpMessageConverter mappingJackson2HttpMessageConverter

    @Autowired(required = false)
    CustomGenericExceptionProvider customGenericExceptionProvider

    protected final Log logger = LogFactory.getLog(getClass())

    Pair<HttpStatusCode,ExceptionObject> exceptionObject(Exception ex) {
        def exceptionObject
        HttpStatusCode httpStatus = HttpStatus.INTERNAL_SERVER_ERROR

        String info = AdditionalInfoException.resolve(ex)
        if(info != null) logger.error('additional info exception: ' + info)

        if (ex instanceof FrameworkException) {
            logger.error('Framework exception thrown hints: ' + ex.hints, ex)

            FrameworkException fwEx = (FrameworkException) ex
            exceptionObject = new ExceptionObject(fwEx, ApplicationEnvironmentStatic.modeDebug)
            httpStatus = HttpStatus.valueOf(fwEx.responseCode)
        } else if (ex instanceof ErrorResponse) {
            logger.info('ErrorResponse exception: ' + ex.getClass().simpleName, ex)
            ErrorResponse errResp = (ErrorResponse) ex
            httpStatus = errResp.getStatusCode()
            exceptionObject = new ExceptionObject(ex, ApplicationEnvironmentStatic.modeDebug)
        } else if (ex instanceof ResponsePayloadException) {
            logger.info('Response payload exception returned as HTTP 409 Conflict. Payload ')
            ResponsePayloadException respEx = (ResponsePayloadException) ex
            exceptionObject = respEx.response
            httpStatus = HttpStatus.CONFLICT
        } else {
            logger.error('Unhandled runtime exception caught ', ex)

            // If the exception is annotated with @ResponseStatus rethrow it and let
            // the framework handle it - like the OrderNotFoundException example
            // at the start of this post.
            // AnnotationUtils is a Spring Framework utility class.
            String responseStatusMessage
            ResponseStatus responseStatus = AnnotationUtils.findAnnotation(ex.getClass(), ResponseStatus.class)
            if ( responseStatus != null) {
                httpStatus = responseStatus.code()
                if ( responseStatus.reason() )
                    responseStatusMessage = responseStatus.reason()
            }

            if ( httpStatus == HttpStatus.INTERNAL_SERVER_ERROR && !responseStatusMessage) {
                //generic unhandled exceptions are wrapped with generic infrastructure exception
                FrameworkException fwEx = customGenericExceptionProvider?
                        customGenericExceptionProvider.createGenericException(ex)
                        :new FrameworkException( InfrastructureExceptions.GENERIC_INFRA_ERROR, ex)
                exceptionObject = new ExceptionObject(fwEx, false)
                //set stack trace from original exception as this is more informative for developer
                if ( ApplicationEnvironmentStatic.reportStackTrace)
                    exceptionObject.stackTrace = ExceptionUtils.getStackTrace(ex)
            } else {
                exceptionObject = new ExceptionObject(ex, ApplicationEnvironmentStatic.modeDebug)
            }

        }

        return new Pair<>(httpStatus,exceptionObject)
    }

    @ExceptionHandler(value = Exception.class)
    ResponseEntity<Object> handleError(Exception ex, WebRequest request) throws Exception {
        return new ExecutionScopeCallable<ResponseEntity<Object>>(){
            @Override
            protected ResponseEntity<Object> doCall() throws Exception {
                Pair<HttpStatusCode,ExceptionObject> res = exceptionObject(ex)

                JsonNode node = mappingJackson2HttpMessageConverter.objectMapper.convertValue(res.right(),JsonNode.class)
                HttpHeaders headers = new HttpHeaders()
                headers.setContentType(MediaType.APPLICATION_JSON)

                return handleExceptionInternal(ex, node,
                        headers , res.left() , request)
            }
        }.call()
    }

    JsonNode exceptionJson(Exception ex) {
        Pair<HttpStatusCode,ExceptionObject> res = exceptionObject(ex)

        JsonNode node = mappingJackson2HttpMessageConverter.objectMapper.convertValue(
                [
                        httpStatus:res.left(),
                        error:res.right()
                ] ,JsonNode.class)

        return node

    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {

        if (HttpStatus.INTERNAL_SERVER_ERROR.equals(status)) {
            request.setAttribute(WebUtils.ERROR_EXCEPTION_ATTRIBUTE, ex, WebRequest.SCOPE_REQUEST)
        }

        return new ResponseEntity<>(getMessage(ex), headers, status)
    }

    String getMessage(Throwable t){
        StringBuilder sb = new StringBuilder()
        getMessage(t, sb)
        return sb.toString()
    }

    void getMessage(Throwable t, StringBuilder sb){
        if(t != null){
            if(sb.length() > 0) sb.append(" caused by: ")
            sb.append(t.getMessage())

            getMessage(t.getCause(), sb)
        }
    }

}
