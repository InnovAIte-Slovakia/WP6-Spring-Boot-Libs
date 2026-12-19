package com.gratex.bl.config;

import com.gratex.bl.json.security.AfterLogin;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class AfterLoginSavedRequestAwareAuthenticationSuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {

    volatile List<AfterLogin> afterLogins;

    public AfterLoginSavedRequestAwareAuthenticationSuccessHandler(List<AfterLogin> afterLogins) {
        this.afterLogins = afterLogins;
    }

    volatile boolean sorted = false;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, FilterChain chain, Authentication authentication) throws IOException, ServletException {
        super.onAuthenticationSuccess(request, response, chain, authentication);
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws ServletException, IOException {
        super.onAuthenticationSuccess(request, response, authentication);

        if(afterLogins != null) {
            if(!sorted){
                List<AfterLogin> l = new ArrayList(afterLogins);
                Collections.sort(l, new Comparator<AfterLogin>() {
                    @Override
                    public int compare(AfterLogin o1, AfterLogin o2) {
                        return Integer.compare(o1.priority(), o2.priority());
                    }
                });
                afterLogins = l;
                sorted = true;
            }
            for (AfterLogin l : afterLogins) l.handle(request, response, authentication);
        }

    }
}
