package com.gratex.bl.log

import groovy.transform.CompileStatic
import jakarta.servlet.FilterChain
import jakarta.servlet.ServletException
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.core.annotation.Order
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

//import com.gratex.opentracing.TracerX;

@Component
@CompileStatic
@Order(value = -100) // abo -101
class RestCallContextFilter extends OncePerRequestFilter {

    static final String xClientCallId = "X-ClientCallId"
    static final String xCorrelationId = "X-CorrelationId"

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

            response.setHeader("X-Content-Type-Options", "nosniff")
            response.setHeader("X-XSS-Protection", "1; mode=block")
            // response.setHeader("Strict-Transport-Security", "max-age=86400; includeSubDomains");

            //String serverCallId=TracerX.currentTraceId();
            String serverCallId = UUID.randomUUID().toString()//.replaceAll("-","");
            MdcLog.setServerCallId(serverCallId)

            String clientCallId = request.getHeader(xClientCallId)
            if(clientCallId == null || clientCallId.isEmpty())
                clientCallId = request.getParameter(xClientCallId)
            if(clientCallId)
                MdcLog.setClientCallId(clientCallId)

            String correlationId = request.getHeader(xCorrelationId)
            if (correlationId == null || correlationId.isEmpty())
                correlationId = request.getParameter(xCorrelationId)

            if (!correlationId)
                correlationId = serverCallId

            def reqCorrelationId = request.getHeader('X-CORRELATION-ID')
            if(reqCorrelationId){
                correlationId = reqCorrelationId
            }

            MdcLog.setCorrelationId(correlationId)
            filterChain.doFilter(request, response)

    }

}
