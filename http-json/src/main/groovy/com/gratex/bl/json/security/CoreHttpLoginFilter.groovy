package com.gratex.bl.json.security

import com.gratex.bl.exception.FrameworkException
import com.gratex.bl.exception.code.ApplicationExceptions
import groovy.json.JsonSlurper
import groovy.transform.CompileStatic
import jakarta.servlet.ServletException
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.AuthenticationServiceException
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.Authentication
import org.springframework.security.core.AuthenticationException
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter

@CompileStatic
// https://stackoverflow.com/questions/30287568/springboot-usernamepasswordauthenticationfilter-issue
class CoreHttpLoginFilter extends UsernamePasswordAuthenticationFilter{
    static final String url = '/login'

    final BeforeLogin beforeLogin
    final PostLogin postLogin

    CoreHttpLoginFilter(BeforeLogin beforeLogin, PostLogin postLogin){
        this.beforeLogin = beforeLogin
        this.postLogin = postLogin
        //super(new AntPathRequestMatcher(url, 'POST'))
    }

    @Override
    Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response) throws AuthenticationException, IOException, ServletException {
        if (request.getMethod() != 'POST') {
            throw new AuthenticationServiceException('Authentication method not supported: ' + request.getMethod())
        }

        String username = null
        String password = null

        if('application/json'.equalsIgnoreCase(request.getContentType())) {
            def m = (Map<String, String>) new JsonSlurper().parse(request.getInputStream(), request.getCharacterEncoding() ?: 'UTF-8')

            username = m.get(UsernamePasswordAuthenticationFilter.SPRING_SECURITY_FORM_USERNAME_KEY)
            password = m.get(UsernamePasswordAuthenticationFilter.SPRING_SECURITY_FORM_PASSWORD_KEY)
        }else if('application/x-www-form-urlencoded'.equalsIgnoreCase(request.getContentType())){
            username = obtainUsername(request)
            password = obtainPassword(request)
        }else{
            throw new FrameworkException( ApplicationExceptions.RESOURCE_NOT_FOUND ,
                    [reason:'.Unrecognized content-type, required is application/json or application/x-www-form-urlencoded'],null,
                    url)
        }

        if (username == null) username = ''
        if (password == null) password = ''

        username = username.trim()

        UsernamePasswordAuthenticationToken authRequest = new UsernamePasswordAuthenticationToken(username, password)

        // Allow subclasses to set the "details" property
        setDetails(request, authRequest)

        if(beforeLogin != null) beforeLogin.handle(request, response, authRequest)

        def tmp = this.getAuthenticationManager().authenticate(authRequest)

        if(postLogin != null) postLogin.handle(request, response, authRequest)

        tmp
    }

}
