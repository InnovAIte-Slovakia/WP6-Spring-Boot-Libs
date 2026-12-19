package com.gratex.bl.config;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.DefaultRedirectStrategy;
import org.springframework.security.web.RedirectStrategy;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;

import java.io.IOException;

//import org.springframework.security.web.PortResolver;

public class AjaxLoginUrlAuthenticationEntryPoint extends LoginUrlAuthenticationEntryPoint {

    private final boolean redirect;
    
    public AjaxLoginUrlAuthenticationEntryPoint(boolean redirect, String loginFormUrl) {
        super(loginFormUrl);
        this.redirect = redirect;
    }

    private final RedirectStrategy redirectStrategy = new DefaultRedirectStrategy();

    /* public static class SimplePortResolver implements PortResolver {

        int port;
        public SimplePortResolver (int port) {
            this.port = port;
        }

        @Override
        public int getServerPort(ServletRequest request) {
            return port;
        }
    } */

    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException, ServletException {

        String redirectUrl = null;

        if (isUseForward()) {

            if (isForceHttps() && "http".equals(request.getScheme())) {
                // First redirect the current request to HTTPS.
                // When that request is received, the forward to the login page will be
                // used.
                redirectUrl = buildHttpsRedirectUrlForRequest(request);
            }

            if (redirectUrl == null) {
                String loginForm = determineUrlToUseForThisRequest(request, response, authException);

                RequestDispatcher dispatcher = request.getRequestDispatcher(loginForm);

                dispatcher.forward(request, response);

                return;
            }
        }
        else {
            // redirect to login page. Use https if forceHttps true

            redirectUrl = buildRedirectUrlToLoginPage(request, response, authException);

        }

        if("1".equals(request.getHeader("X-Angular-Application")) || "XMLHttpRequest".equalsIgnoreCase(request.getHeader("X-Requested-With"))){
            response.setStatus(401);
            if(redirect) {
                response.setHeader("xhr-redirect", "location");
                response.setHeader("location", redirectUrl);
            }
        }else {
            redirectStrategy.sendRedirect(request, response, redirectUrl);
        }

    }

}
