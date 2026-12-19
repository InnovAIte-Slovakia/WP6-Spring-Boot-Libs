package com.gratex.logbook.strategy;

import com.gratex.logbook.annotation.AuditReqest;
import com.gratex.logbook.annotation.AuditResponse;
import com.gratex.logbook.servlet.LogbookHandlerInterceptor;
import jakarta.servlet.ServletRequest;
import lombok.AllArgsConstructor;
import org.zalando.logbook.ForwardingHttpRequest;
import org.zalando.logbook.HttpRequest;
import org.zalando.logbook.HttpResponse;
import org.zalando.logbook.Strategy;

import java.io.IOException;
import java.util.Optional;

@AllArgsConstructor
public class DefaultStrategy implements Strategy {

    @Override
    public HttpRequest process(HttpRequest httpRequest) throws IOException {
        HttpRequest request = unwrapRequest(httpRequest);
        if (request instanceof ServletRequest servletRequest) {
            Optional<AuditReqest> auditReqestOpt = Optional.ofNullable((AuditReqest) servletRequest.getAttribute(LogbookHandlerInterceptor.AUDIT_REQUEST_ANNOTATION_ATTRIBUTE));
            if (auditReqestOpt.isPresent()) {
                AuditReqest auditReqest = auditReqestOpt.get();
                if (auditReqest.withoutBody()) {
                    return httpRequest.withoutBody();
                }
            }
        }
        return Strategy.super.process(httpRequest);
    }

    @Override
    public HttpResponse process(HttpRequest httpRequest, HttpResponse httpResponse) throws IOException {
        HttpRequest request = unwrapRequest(httpRequest);
        if (request instanceof ServletRequest servletRequest) {
            Optional<AuditResponse> auditResponseOpt = Optional.ofNullable((AuditResponse) servletRequest.getAttribute(LogbookHandlerInterceptor.AUDIT_RESPONSE_ANNOTATION_ATTRIBUTE));
            if (auditResponseOpt.isPresent()) {
                AuditResponse auditResponse = auditResponseOpt.get();
                if (auditResponse.withoutBody()) {
                    return httpResponse.withoutBody();
                }
            }

        }
        return Strategy.super.process(httpRequest, httpResponse);
    }

    private static HttpRequest unwrapRequest(HttpRequest request) {
        HttpRequest req = request;
        while (req instanceof ForwardingHttpRequest forwardingHttpRequest) {
            req = forwardingHttpRequest.delegate();
        }
        return req;
    }
}
