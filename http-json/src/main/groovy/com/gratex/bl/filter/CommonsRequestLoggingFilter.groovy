package com.gratex.bl.filter

import groovy.transform.CompileStatic
import jakarta.servlet.FilterChain
import jakarta.servlet.ServletException
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import jakarta.servlet.http.HttpSession
import org.springframework.http.server.ServletServerHttpRequest
import org.springframework.util.StringUtils
import org.springframework.web.filter.AbstractRequestLoggingFilter

/**
 * Simple request logging filter that writes the request URI
 * (and optionally the query string) to the Commons Log.
 *
 * @see #setIncludeQueryString
 * @see #setBeforeMessagePrefix
 * @see #setBeforeMessageSuffix
 * @see #setAfterMessagePrefix
 * @see #setAfterMessageSuffix
 * @see org.apache.commons.logging.Log#debug(Object)
 */
@CompileStatic
class CommonsRequestLoggingFilter extends AbstractRequestLoggingFilter {

    @Override
    protected boolean shouldLog(HttpServletRequest request) {
        return logger.isInfoEnabled()
    }
    /**
     * Writes a log message before the request is processed.
     */
    @Override
    protected void beforeRequest(HttpServletRequest request, String message) {
        logger.info(message)
    }

    /**
     * Writes a log message after the request is processed.
     */
    @Override
    protected void afterRequest(HttpServletRequest request, String message) {
 //       logger.info(message)
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        for(def s in ['traceparent']) response.setHeader(s, request.getHeader(s))

        def start = System.currentTimeMillis()

        super.doFilterInternal(request, response, filterChain)

        def hdrs = new StringBuilder()
        for(h in response.getHeaderNames()){
            def hv = response.getHeaders(h).join(', ')
            hdrs.append(h).append(': ').append(hv).append('; ')
        }

        start = System.currentTimeMillis() - start

        if(response.getStatus() == 400 || response.getStatus() == 500){
            String msg = createMessage(request, DEFAULT_AFTER_MESSAGE_PREFIX, DEFAULT_AFTER_MESSAGE_SUFFIX)
            logger.warn(msg)
        }

        logger.info(DEFAULT_AFTER_MESSAGE_PREFIX + request.getRequestURI() + ' response time:'+start+' status: '+response.getStatus()+' headers:'+hdrs+' '+DEFAULT_AFTER_MESSAGE_SUFFIX)
    }

    @Override
    protected String createMessage(HttpServletRequest request, String prefix, String suffix) {
        StringBuilder msg = new StringBuilder()
        msg.append(prefix)

        msg.append('method=').append(request.getMethod()).append(';')

        msg.append('uri=').append(request.getRequestURI())

        if (isIncludeQueryString()) {
            String queryString = request.getQueryString()
            if (queryString != null) {
                msg.append('?').append(queryString)
            }
        }

        if (isIncludeClientInfo()) {
            String client = request.getRemoteAddr()
            if (StringUtils.hasLength(client)) {
                msg.append(';client=').append(client)
            }
            HttpSession session = request.getSession(false)
            if (session != null) {
                msg.append(';session=').append(session.getId())
            }
            String user = request.getRemoteUser()
            if (user != null) {
                msg.append(';user=').append(user)
            }
        }

        if (isIncludeHeaders()) {
            msg.append(';headers=').append(new ServletServerHttpRequest(request).getHeaders())
        }

        if (isIncludePayload()) {
            String payload = getMessagePayload(request)
            if (payload != null) {
                msg.append(';payload=').append(payload)
            }
        }

        return msg.append(suffix).toString()
    }

}
