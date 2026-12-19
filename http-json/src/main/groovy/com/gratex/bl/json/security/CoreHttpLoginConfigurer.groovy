package com.gratex.bl.json.security

import groovy.transform.CompileStatic
import org.springframework.security.config.annotation.web.HttpSecurityBuilder
import org.springframework.security.config.annotation.web.configurers.AbstractAuthenticationFilterConfigurer
import org.springframework.security.web.authentication.AbstractAuthenticationProcessingFilter
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher
import org.springframework.security.web.util.matcher.OrRequestMatcher
import org.springframework.security.web.util.matcher.RequestMatcher

@CompileStatic
class CoreHttpLoginConfigurer<B extends HttpSecurityBuilder<B>, T extends AbstractAuthenticationFilterConfigurer<B, T, AbstractAuthenticationProcessingFilter>> extends
        AbstractAuthenticationFilterConfigurer<B, T, AbstractAuthenticationProcessingFilter> {

    CoreHttpLoginConfigurer(AbstractAuthenticationProcessingFilter f) {
        super(f, CoreHttpLoginFilter.url)
    }

    CoreHttpLoginConfigurer(BeforeLogin bl, PostLogin pl) {
        super(new CoreHttpLoginFilter(bl, pl), CoreHttpLoginFilter.url)
    }

    @Override
    protected RequestMatcher createLoginProcessingUrlMatcher(String loginProcessingUrl) {
        if(loginProcessingUrl.contains(',')){
            String[] urls = loginProcessingUrl.split(',')
            List<RequestMatcher> rm = new ArrayList<>(urls.length)
            for(String s : urls) rm.add(PathPatternRequestMatcher.withDefaults().matcher(org.springframework.http.HttpMethod.POST, s,))
            return new OrRequestMatcher(rm)
        }
        return PathPatternRequestMatcher.withDefaults().matcher( org.springframework.http.HttpMethod.POST, loginProcessingUrl )
    }

}
