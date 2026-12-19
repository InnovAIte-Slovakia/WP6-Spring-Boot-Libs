// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.config

import com.gratex.bl.filter.AuthenticationLoggerListener
import com.gratex.bl.filter.CoreHttp401AuthenticationEntryPoint
import com.gratex.bl.json.security.*
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.http.HttpMethod
import org.springframework.security.config.annotation.web.builders.HttpSecurity

// import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter

import org.springframework.security.web.AuthenticationEntryPoint
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.util.matcher.OrRequestMatcher
import org.springframework.security.web.util.matcher.RequestMatcher

class WebJsonSecurityConfig {

    @Value('${security.public.urls:/**}')
    private String[] publicUrls

//    @Value('${security.login.urls:/login}')
//    private String loginUrls

    @Value('${security.logout.urls:/logout}')
    private String logoutUrls

/*
    @Value('${security.session.max:10}')
    private Integer maximumSessions
*/

    @Value('${application.name}')
    private String applicationName

//    @Value('${security.session.refresh.ignore:}')
//    private String refreshIgnore

    @Autowired
    JsonLoginAuthenticationSuccessHandler authSuccessHandler

    @Autowired
    JsonLoginAuthenticationFailureHandler authFailureHandler

    @Autowired
    JsonLogoutSuccessHandler logoutSuccessHandler


    @Autowired(required = false)
    protected List<HttpSecurityConfig> configs

    @Autowired(required = false)
    BeforeLogin beforeLogin

    @Autowired(required = false)
    PostLogin postLogin

    // https://spring.io/blog/2022/02/21/spring-security-without-the-websecurityconfigureradapter
    // @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        def authRequest = http.authorizeHttpRequests()
        for (String url : publicUrls) {
            authRequest = authRequest.antMatchers(url).permitAll()
        }

        authRequest.anyRequest().authenticated()
        AuthenticationEntryPoint authEntryPoint = new CoreHttp401AuthenticationEntryPoint(applicationName)

        /* form login */
        /* http.getOrApply(coreHttpLoginConfigurer()
            .loginProcessingUrl(loginUrls)
            .successHandler(authSuccessHandler)
            .failureHandler(authFailureHandler)) */

        http.exceptionHandling().authenticationEntryPoint(authEntryPoint)
  //      http.sessionManagement().maximumSessions(maximumSessions).sessionRegistry(getSessionRegistry(http))

        http.logout().logoutRequestMatcher(logoutMatch()).logoutSuccessHandler(logoutSuccessHandler)

        http.httpBasic()
        http.csrf().disable()
        http.headers().frameOptions().sameOrigin()

        if(configs != null)
            configs.each {it.configure(http)}

        return http.build()
    }

    RequestMatcher logoutMatch(){
        List<RequestMatcher> or = new ArrayList<>()

        String[] urls = logoutUrls.split(',')
        for(s in [HttpMethod.GET, HttpMethod.POST, HttpMethod.PUT, HttpMethod.DELETE]){
            for (u in urls){
                or.add(org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher.withDefaults().matcher(s, u))
            }
        }

        return new OrRequestMatcher(or)
    }

/*
    private SessionRegistryImpl sessionRegistry

    private SessionRegistry getSessionRegistry(HttpSecurity http) {
        if(sessionRegistry == null) {
            sessionRegistry = new CoreSessionRegistryImpl(refreshIgnore)
            registerDelegateApplicationListener(http, sessionRegistry)
        }
        return sessionRegistry
    }
*/

    /* form login */
    protected CoreHttpLoginConfigurer coreHttpLoginConfigurer(){
        new CoreHttpLoginConfigurer(beforeLogin, postLogin)
    }

    @Bean
    AuthenticationLoggerListener authenticationLoggerListener(){
        return new AuthenticationLoggerListener()
    }

//    @Bean
//    org.springframework.security.access.event.LoggerListener authorizationLoggerListener(){
//        return new org.springframework.security.access.event.LoggerListener()
//    }


}
