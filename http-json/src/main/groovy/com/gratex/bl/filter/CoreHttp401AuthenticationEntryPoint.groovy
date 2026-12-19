package com.gratex.bl.filter

import com.google.common.net.HttpHeaders
import groovy.transform.CompileStatic
import jakarta.servlet.ServletException
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.core.AuthenticationException
import org.springframework.security.web.authentication.www.BasicAuthenticationEntryPoint
import org.springframework.security.web.util.matcher.RequestHeaderRequestMatcher

@CompileStatic
class CoreHttp401AuthenticationEntryPoint extends BasicAuthenticationEntryPoint{

    private static final RequestHeaderRequestMatcher X_REQUESTED_WITH = new RequestHeaderRequestMatcher(HttpHeaders.X_REQUESTED_WITH,
            "XMLHttpRequest")

    CoreHttp401AuthenticationEntryPoint(String realmName) {
        setRealmName(realmName)
    }

    @Override
    void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException, ServletException {

        if(X_REQUESTED_WITH.matches(request)) {
            response.setHeader(HttpHeaders.WWW_AUTHENTICATE, 'Bearer realm="oauth2-resource", error="unauthorized"')
        }
        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, authException.getMessage())
        /*}else {
            super.commence(request, response, authException)
        }*/
    }
}
