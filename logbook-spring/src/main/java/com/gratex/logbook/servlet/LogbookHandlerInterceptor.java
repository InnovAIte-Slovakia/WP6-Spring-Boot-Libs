package com.gratex.logbook.servlet;

import com.gratex.logbook.annotation.AuditReqest;
import com.gratex.logbook.annotation.AuditResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.web.servlet.ModelAndView;
import org.zalando.logbook.Logbook;

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

import static jakarta.servlet.DispatcherType.ASYNC;


public class LogbookHandlerInterceptor implements HandlerInterceptor {

    public static final String HTTP_ROUTE_ATTRIBUTE = LogbookHandlerInterceptor.class.getName() + "-http.route";
    public static final String AUDIT_REQUEST_ANNOTATION_ATTRIBUTE = LogbookHandlerInterceptor.class.getName() + "-audit.request.annotation";
    public static final String AUDIT_RESPONSE_ANNOTATION_ATTRIBUTE = LogbookHandlerInterceptor.class.getName() + "-audit.response.annotation";

    private final LogbookFilter logbookFilter;

    public LogbookHandlerInterceptor(LogbookFilter logbookFilter) {
        this.logbookFilter = logbookFilter;
    }

    public void afterCompletion(HttpServletRequest httpRequest, HttpServletResponse httpResponse, Object object, @Nullable Exception exception) throws Exception {
        //log.info("Request is complete");
    }

    public void postHandle(HttpServletRequest httpRequest, HttpServletResponse httpResponse, Object handler, @Nullable ModelAndView model) throws Exception {
        //log.info("Handler execution is complete");
    }

    Optional<String> getHttpRoute(HttpServletRequest httpRequest) {
        Object bestMatchingPattern = httpRequest.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
        if (bestMatchingPattern != null) {
            String route = bestMatchingPattern.toString();
            String contextPath = httpRequest.getContextPath();
            if (contextPath == null) {
                return Optional.of(route);
            }
            return Optional.of(contextPath + (route.startsWith("/") ? route : ("/" + route)));
        }
        return Optional.empty();
    }


    public boolean preHandle(HttpServletRequest httpRequest, HttpServletResponse httpResponse, Object handler) throws Exception {
        final RemoteRequest request;
        final LocalResponse response;

        if (httpRequest instanceof RemoteRequest) {
            request = (RemoteRequest) httpRequest;
        } else if (httpRequest instanceof HttpServletRequestWrapper) {
            HttpServletRequestWrapper wrappedResponse = (HttpServletRequestWrapper) httpRequest;
            if (wrappedResponse.isWrapperFor(RemoteRequest.class)) {
                request = (RemoteRequest) wrappedResponse.getRequest();
            } else {
                return true;
            }
        } else {
            return true;
        }

        getHttpRoute(httpRequest).ifPresent(route -> httpRequest.setAttribute(HTTP_ROUTE_ATTRIBUTE, route));

        if (httpResponse instanceof LocalResponse) {
            response = (LocalResponse) httpResponse;
        } else if (httpResponse instanceof HttpServletResponseWrapper) {
            HttpServletResponseWrapper wrappedResponse = (HttpServletResponseWrapper) httpResponse;
            if (wrappedResponse.isWrapperFor(LocalResponse.class)) {
                response = (LocalResponse) wrappedResponse.getResponse();
            } else {
                return true;
            }
        } else {
            return true;
        }

        if (handler instanceof HandlerMethod handlerMethod) {
            AuditReqest auditReqest = handlerMethod.getMethodAnnotation(AuditReqest.class);
            if(auditReqest != null){
                request.setAttribute(AUDIT_REQUEST_ANNOTATION_ATTRIBUTE, auditReqest);
            }
            AuditResponse auditResponse = handlerMethod.getMethodAnnotation(AuditResponse.class);
            if(auditResponse != null){
                request.setAttribute(AUDIT_RESPONSE_ANNOTATION_ATTRIBUTE, auditResponse);
            }
        }

        final Logbook.ResponseProcessingStage processing;

        if (request.getDispatcherType() == ASYNC) {
            processing = (Logbook.ResponseProcessingStage) request.getAttribute(logbookFilter.responseProcessingStageName);
        } else {
            processing = logbookFilter.process(request).write();
            request.setAttribute(logbookFilter.responseProcessingStageName, processing);
        }

        final Logbook.ResponseWritingStage writing = processing.process(response);
        request.setAttribute(logbookFilter.responseWritingStageName, writing);
        request.setAsyncListener(Optional.of(new LogbookAsyncListener(event -> logbookFilter.write(request, response, writing))));
        request.setAttribute(logbookFilter.responseWritingStageSynchronizationName, new AtomicBoolean(false));

        return true;
    }

}
