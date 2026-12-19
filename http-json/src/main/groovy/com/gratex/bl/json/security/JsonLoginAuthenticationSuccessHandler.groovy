package com.gratex.bl.json.security

import com.gratex.bl.log.MdcLog
import groovy.transform.CompileStatic
import jakarta.servlet.ServletException
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.MediaType
import org.springframework.security.core.Authentication
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler
import org.springframework.stereotype.Component
import org.springframework.util.StringUtils

@Component
@CompileStatic
class JsonLoginAuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {
    JsonLoginAuthenticationSuccessHandler() {
        targetUrlParameter = 'redirectUrl'
    }

    @Autowired(required = false)
    private List<AfterLogin> afterLogins

    volatile boolean sorted = false

    /**
     * Invokes the configured {@code RedirectStrategy} with the URL returned by the
     * {@code determineTargetUrl} method.
     * <p>
     * The redirect will not be performed if the response has already been isCommitted.
     */
    @Override
    protected void handle(HttpServletRequest request, HttpServletResponse response,
                          Authentication authentication) throws IOException, ServletException {

        logger.info( 'Successful authentication on login url. User : ' + authentication.getPrincipal())

        if(authentication != null && authentication.getName() != null) {
            MdcLog.setUserId(authentication.getName())
        }

        if(afterLogins != null) {
            if(!sorted){
                sorted = true
                List<AfterLogin> l = new ArrayList(afterLogins)
                l = l.sort { a -> a.priority() }
                afterLogins = l
            }
            for (l in afterLogins) l.handle(request, response, authentication)
        }

        response.setContentType(MediaType.APPLICATION_JSON_VALUE)
        String redirectUrl = request.getParameter(targetUrlParameter)
        if (StringUtils.hasText(redirectUrl)) {
            response.addHeader('Location', redirectUrl)
            response.setStatus(HttpServletResponse.SC_FOUND)

        } else {
            response.setStatus(HttpServletResponse.SC_NO_CONTENT)

        }

    }
}
