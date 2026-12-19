package com.gratex.bl.json.security

import com.gratex.bl.exception.ExceptionObject
import com.gratex.bl.exception.FrameworkException
import com.gratex.bl.exception.code.AuthenticationExceptions
import groovy.transform.CompileStatic
import jakarta.servlet.ServletException
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.MediaType
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter
import org.springframework.security.core.AuthenticationException
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler
import org.springframework.stereotype.Component

@Component
@CompileStatic
class JsonLoginAuthenticationFailureHandler extends SimpleUrlAuthenticationFailureHandler {

 //   private String defaultFailureUrl;

    JsonLoginAuthenticationFailureHandler() {
    }

    @Autowired
    protected MappingJackson2HttpMessageConverter mappingJackson2HttpMessageConverter

    void onAuthenticationFailure(HttpServletRequest request,
                                        HttpServletResponse response, AuthenticationException exception)
            throws IOException, ServletException {

        logger.error( "Authentication failure on login url :" , exception)
 //       if ( defaultFailureUrl) {
        response.setContentType(MediaType.APPLICATION_JSON_VALUE)
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED)

        //TODO: map all types of AuthenticationException to error codes
        FrameworkException frameworkException = new FrameworkException(AuthenticationExceptions.BAD_CREDENTIALS,null)

        ExceptionObject exceptionObject = new ExceptionObject(frameworkException, false)

        PrintWriter writer = response.getWriter()
        mappingJackson2HttpMessageConverter.objectMapper.writeValue(writer, exceptionObject)
        writer.flush()
/*        } else {
            super.onAuthenticationFailure(request,response,exception)
        }*/


    }

}
