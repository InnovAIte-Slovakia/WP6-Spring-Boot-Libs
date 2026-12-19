package com.gratex.bl.json.security

import groovy.transform.CompileStatic
import jakarta.servlet.ServletException
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.core.Authentication
import org.springframework.security.web.authentication.logout.SimpleUrlLogoutSuccessHandler
import org.springframework.stereotype.Component

@Component
@CompileStatic
class JsonLogoutSuccessHandler extends SimpleUrlLogoutSuccessHandler{

    JsonLogoutSuccessHandler() {
    }

    @Autowired(required = false)
    private List<AfterLogout> afterLogouts

    @Override
    void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        //super.onLogoutSuccess(request, response, authentication)
        if(afterLogouts != null)
            for(l in afterLogouts)
                l.handle(request, response, authentication)
    }
}
