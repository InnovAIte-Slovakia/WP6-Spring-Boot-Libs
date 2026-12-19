package com.gratex.bl.config;

import com.gratex.bl.application.ApplicationEnvironment;
import com.gratex.bl.json.security.AfterLogin;
import com.gratex.bl.json.security.HttpSecurityConfig;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpMethod;
import org.springframework.http.converter.FormHttpMessageConverter;
import org.springframework.security.authentication.DefaultAuthenticationEventPublisher;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.client.http.OAuth2ErrorResponseErrorHandler;
import org.springframework.security.oauth2.client.oidc.authentication.OidcIdTokenDecoderFactory;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.client.oidc.web.logout.OidcClientInitiatedLogoutSuccessHandler;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestRedirectFilter;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.http.converter.OAuth2AccessTokenResponseHttpMessageConverter;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtDecoderFactory;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.springframework.security.config.Customizer.withDefaults;

//import org.springframework.security.oauth2.client.endpoint.DefaultAuthorizationCodeTokenResponseClient;
//import org.zalando.logbook.spring.LogbookClientHttpRequestInterceptor;


//@Configuration
public class OpenIdSecurityConfig extends WebJsonSecurityConfig {
    final static Logger LOGGER = LoggerFactory.getLogger(OpenIdSecurityConfig.class);

    @Value("${security.public.urls:/**}")
    private String[] publicUrls;

//    @Value("${security.ui.redirect.url:/ui/}")
//    private String uiRedirect;

//    @Value("${security.redirect.logout.url:}")
//    private String logoutUri;

    @Value("${security.oauth.additional.params:}")
    private String additionalParams;

    @Value("${security.basic.users:}")
    private List<String> basicUsers;

    @Value("${security.basic.roles:}")
    private List<String> basicUserRoles;

    @Value("${security.basic.password:}")
    private String basicPass;

//    @Value("${security.oauth.additional.port:0}")
//    int oauthPort;

    @Value("${security.session.create:false}")
    private boolean sessionCreate = false;
    
    @Value("${security.log-access-token:false}")
    private boolean logAccessToken;

    @Value("${application.cors-enabled:false}")
    private boolean corsEnabled;

    @Autowired(required = false)
    private QueryTokenUrls queryTokenUrls;

    @Autowired(required = false)
    private BearerTokenResolverValidator bearerTokenResolverValidator;

    @Autowired
    ApplicationEnvironment applicationEnvironment;

    @Autowired(required = false)
    List<PublicUrlProvider> publicUrlProviders;

    @Autowired(required = false)
    List<AfterLogin> afterLogins;
    
//    @Override
//    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
//        if(basicUsers != null ) {
//            for ( String basicUser : basicUsers)
//                auth.inMemoryAuthentication().withUser(basicUser).password("{noop}"+basicPass).roles("memory").authorities("memory");
//        }
//    }

    @Bean
    public RestTemplate restTemplate() {
        RestTemplate restTemplate = new RestTemplate();
        restTemplate.setInterceptors(List.of( new LoggingRestTemplate()) );
        return restTemplate;
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        // Allow Swagger UI and general browser clients; adjust origins if you want to restrict
        config.setAllowedOriginPatterns(List.of("*"));
        config.setAllowedMethods(Arrays.asList("GET","POST","PUT","PATCH","DELETE","OPTIONS"));
        config.setAllowedHeaders(Arrays.asList("Authorization","Content-Type","X-Requested-With","Origin","Accept"));
        config.setExposedHeaders(Arrays.asList("Authorization","Content-Disposition"));
        config.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public OAuth2UserService<OAuth2UserRequest, OAuth2User> myOAuth2UserService() {
        DefaultOAuth2UserService s = new DefaultOAuth2UserService();
        s.setRestOperations(restTemplate());
        return s;
    }


    @Bean
    public OAuth2UserService<OidcUserRequest, OidcUser> myOcidOAuth2UserService() {
        OidcUserService s = new OidcUserService(){
            @Override
            public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
                DefaultOidcUser u = (DefaultOidcUser) super.loadUser(userRequest);

                ClientRegistration.ProviderDetails providerDetails = userRequest.getClientRegistration().getProviderDetails();
                String userNameAttributeName = providerDetails.getUserInfoEndpoint().getUserNameAttributeName();

                return StringUtils.hasText(userNameAttributeName) ? 
                        new DefaultOidcUserWithAcessToken(userRequest.getAccessToken(), u.getAuthorities(), u.getIdToken(), logAccessToken, u.getUserInfo(), userNameAttributeName)
                        : new DefaultOidcUserWithAcessToken(userRequest.getAccessToken(),u.getAuthorities(), u.getIdToken(), logAccessToken, u.getUserInfo());
            }
        };
        s.setOauth2UserService(myOAuth2UserService());
        return s;
    }

    @Bean
    public JwtDecoderFactory<ClientRegistration> myJwtDecoderFactory() {
        // security.oauth2.client.param.jws-algorithm
        String alg = "";

        for (Map.Entry<String, Object> e : applicationEnvironment.getAllKnownProperties().entrySet()) {
            if (e.getKey() == null || e.getValue() == null) continue;
            if (e.getKey().startsWith("security.oauth2.client.") && e.getKey().endsWith(".jws-algorithm")) {
                alg = e.getValue().toString();
            }
        }

        final OidcIdTokenDecoderFactory factory = new OidcIdTokenDecoderFactory();
        if ("HS256".equals(alg)) {
            factory.setJwsAlgorithmResolver(clientRegistration -> MacAlgorithm.HS256);
        } else if ("HS512".equals(alg)) {
            factory.setJwsAlgorithmResolver(clientRegistration -> MacAlgorithm.HS512);
        } else if ("HS384".equals(alg)) {
            factory.setJwsAlgorithmResolver(clientRegistration -> MacAlgorithm.HS384);
        } else if ("RS256".equals(alg)) {
            factory.setJwsAlgorithmResolver(clientRegistration -> SignatureAlgorithm.RS256);
        } else if ("RS384".equals(alg)) {
            factory.setJwsAlgorithmResolver(clientRegistration -> SignatureAlgorithm.RS384);
        } else if ("RS512".equals(alg)) {
            factory.setJwsAlgorithmResolver(clientRegistration -> SignatureAlgorithm.RS512);
        }

        JwtDecoderFactory<ClientRegistration> f = new JwtDecoderFactory<ClientRegistration>() {
            @Override
            public JwtDecoder createDecoder(ClientRegistration context) {
                final JwtDecoder d = factory.createDecoder(context);

                return new JwtDecoder() {
                    @Override
                    public Jwt decode(String token) throws JwtException {
                        LOGGER.info("myJwtDecoderFactory: " + token);
                        return d.decode(token);
                    }
                };
            }
        };

        /* JwtDecoder dec = f.createDecoder(clientRegistrationRepository.findByRegistrationId("cpas"));
        try {
            Jwt t = dec.decode("eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.ewogInN1YiI6ICJ2T1hEaWNnWEgzTk5vYVNKb1ZPRkIzZEhNcEpjbzQ0Qmk4Z3JLYm1pWXVVIiwKICJhdWQiOiAiN2I0MTQxNDktN2QwMi00NTVlLWFjNjctMmU1YTZlNzIwOTk4IiwKICJjX2hhc2giOiAibzl4SG9ZMFdBQzJGS05aWHg3aHB0USIsCiAiYWNyIjogIjAiLAogImF6cCI6ICI3YjQxNDE0OS03ZDAyLTQ1NWUtYWM2Ny0yZTVhNmU3MjA5OTgiLAogImF1dGhfdGltZSI6IDE2NjM5MjE1OTUsCiAiaXNzIjogImh0dHBzOi8vYXBpLXRlc3QuY3Bhcy5jejo0NDMiLAogImV4cCI6IDE2NjM5MjUxOTUsCiAiaWF0IjogMTY2MzkyMTU5NSwKICJub25jZSI6ICJvWFY2aEszNEVNd2VwelpGa29wNDZiRURLaDMtRVBKUE96VWVXS0NyWHlNIgp9.wPydms804qbr8NBjfjdeT9HuAb6zXx5gZXXLRuM2rGU ");
            System.out.println(t);
        }catch (Exception e){
            e.printStackTrace();
        } */

        return f;
    }

    @Autowired(required = false)
    ClientRegistrationRepository clientRegistrationRepository;

    LogoutSuccessHandler oidcLogoutSuccessHandler() {
        /* if(logoutUri != null && !logoutUri.trim().isEmpty()) {
            OicdSimpleUrlLogoutSuccessHandler lh = new OicdSimpleUrlLogoutSuccessHandler();
            lh.setEndSessionEndpoint(logoutUri);
            return lh;
        } */
        return new OidcClientInitiatedLogoutSuccessHandler(clientRegistrationRepository);
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        if (!sessionCreate) {
            // https://www.baeldung.com/spring-security-session
            http.sessionManagement( c -> c.sessionCreationPolicy(SessionCreationPolicy.STATELESS) );
        }

        if (configs != null) {
            for (HttpSecurityConfig c : configs) {
                c.configure(http);
            }
        }

        //AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry x = http.authorizeHttpRequests( withDefaults() );

        if (corsEnabled) {
            http.cors(c -> c.configurationSource(corsConfigurationSource()));
        }

        http.authorizeHttpRequests( authRequest -> {

            for (String url : publicUrls) {
                authRequest = authRequest.requestMatchers(url).permitAll();
            }

            authRequest = authRequest.requestMatchers("/swagger-ui/**").permitAll();
            authRequest = authRequest.requestMatchers("/v3/**").permitAll();

            if(publicUrlProviders != null){
                for(PublicUrlProvider p : publicUrlProviders){
                    for(String url : p.getPublicUrl()){
                        authRequest = authRequest.requestMatchers(url).permitAll();
                    }
                }
            }

            authRequest = authRequest.requestMatchers("/actuator/**").permitAll();
            authRequest = authRequest.requestMatchers("/swagger-ui/**").permitAll();
            authRequest = authRequest.requestMatchers("/v3/**").permitAll();

            authRequest = authRequest.requestMatchers(new RequestMatcher(){
                @Override
                public boolean matches(HttpServletRequest request) {
                    if("GET".equalsIgnoreCase( request.getMethod() ) ){
                        return request.getRequestURI().contains("/schema-swagger/");
                    }
                    return false;
                }
            }).permitAll();

            if (corsEnabled) {
                authRequest = authRequest.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll();
            }

            authRequest.anyRequest().authenticated();

        } );

//        for (String url : publicUrls) {
//            x = x.antMatchers(url).permitAll();
//        }

        http.headers( c -> c.frameOptions( z -> z.sameOrigin()  ));

        if (basicUsers != null && !basicUsers.isEmpty()) {

            AuthenticationManagerBuilder auth = http.getSharedObject(AuthenticationManagerBuilder.class);

            for (String basicUser : basicUsers) {
                auth.inMemoryAuthentication().withUser(basicUser).password("{noop}" + basicPass)
                        .authorities(basicUserRoles.toArray(new String[0]));
            }

            // all requests
            //x.anyRequest().authenticated();

            http.httpBasic( withDefaults() );
            http.csrf( c -> c.disable() );
            // .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse());

            // return http.build();
        }

        // spring.security.oauth2.client.registration.cpas.provider
        String provider = "/";

        for (Map.Entry<String, Object> e : applicationEnvironment.getAllKnownProperties().entrySet()) {
            if (e.getKey() == null || e.getValue() == null) continue;
            if (e.getKey().startsWith("spring.security.oauth2.client.registration.") && e.getKey().endsWith(".provider")) {
                String pr = e.getValue().toString();
                if(provider.equals("/")) {
                    provider = pr;
                }else{
                    provider = pr.length() < provider.length()  ? pr : provider;
                }
            }
        }

        AjaxLoginUrlAuthenticationEntryPoint a = new AjaxLoginUrlAuthenticationEntryPoint(sessionCreate, "/oauth2/authorization/" + provider);
        /* if (oauthPort != 0)
            a.setPortResolver(new AjaxLoginUrlAuthenticationEntryPoint.SimplePortResolver(oauthPort)); */

        http.exceptionHandling( c -> {
                        c.authenticationEntryPoint(a); });

        http.csrf( c -> {
            c.disable();
        } );

        http.oauth2ResourceServer( res -> {

            /* final List<String> issuers = new ArrayList<>();

            for (Map.Entry<String, Object> e : applicationEnvironment.getAllKnownProperties().entrySet()) {
                if (e.getKey() == null || e.getValue() == null) continue;
                if (e.getKey().startsWith("security.oauth2.client.") && e.getKey().endsWith(".issuer-uri")) {
                    String v = e.getValue().toString();
                    issuers.add(v);
                }
            }

            if(!issuers.isEmpty()){
                JwtIssuerAuthenticationManagerResolver authenticationManagerResolver = new JwtIssuerAuthenticationManagerResolver(issuers);
                res.authenticationManagerResolver(authenticationManagerResolver);
            /* }else{ */
            res.jwt( withDefaults() );
            // }

            if (queryTokenUrls != null || bearerTokenResolverValidator != null) {
                res.bearerTokenResolver(new QueryBearerTokenResolver(queryTokenUrls, bearerTokenResolverValidator));
            }

            SavedRequestAwareAuthenticationSuccessHandler successHandler = new AfterLoginSavedRequestAwareAuthenticationSuccessHandler(afterLogins);
            successHandler.setDefaultTargetUrl("/ui/");

            /* if (oauthPort != 0) {
                successHandler.setRequestCache(new HttpSessionRequestCache() {
                    @Override
                    public SavedRequest getRequest(HttpServletRequest currentRequest, HttpServletResponse response) {
                        SavedRequest req = super.getRequest(currentRequest, response);

                        if (req != null && req.getRedirectUrl() != null && req.getRedirectUrl().contains("/svc/")) {
                            return new SimpleSavedRequest(UriComponentsBuilder.fromHttpUrl(req.getRedirectUrl()).port(oauthPort).toUriString());
                        }

                        return req;
                    }
                });
            } */

            //DefaultAuthorizationCodeTokenResponseClient c = new DefaultAuthorizationCodeTokenResponseClient();

            RestTemplate restTemplate = new RestTemplate(Arrays.asList(new FormHttpMessageConverter(), new OAuth2AccessTokenResponseHttpMessageConverter()));
            restTemplate.setInterceptors(List.of( new LoggingRestTemplate()) );
            restTemplate.setErrorHandler(new OAuth2ErrorResponseErrorHandler());
            //c.setRestOperations(restTemplate);

            // all requests


            if(clientRegistrationRepository != null) {
                // After we logout, redirect to root page,
                // by default Spring will send you to /login?logout
                    http.logout( lc -> {
                        lc.logoutSuccessHandler(oidcLogoutSuccessHandler()).logoutSuccessUrl("/ui/");
                    });
                    http.oauth2Login(lc -> {
                        lc.authorizationEndpoint( e -> e.authorizationRequestResolver(authorizationRequestResolver()));
                        lc.userInfoEndpoint( e -> {
                            e.oidcUserService(myOcidOAuth2UserService());
                        });

                        lc.successHandler(successHandler);
                        lc.failureHandler(new LoggingAuthenticationFailureHandler());
                    });

            }
            //.and().authorizationEndpoint().baseUri("https://wso2.kubedev.cloud:443/oauth2/authorize");

        });

        return http.build();
    }

    private DefaultOAuth2AuthorizationRequestResolver authorizationRequestResolver() {
        final HashMap<String, Object> m = new HashMap<>();
        if (additionalParams != null && !additionalParams.isEmpty()) {
            String[] p = additionalParams.split("\\&");
            for (String x : p) {
                String[] kv = x.split("\\=");
                m.put(kv[0], kv[1]);
            }
        }

        DefaultOAuth2AuthorizationRequestResolver r = new DefaultOAuth2AuthorizationRequestResolver(clientRegistrationRepository, OAuth2AuthorizationRequestRedirectFilter.DEFAULT_AUTHORIZATION_REQUEST_BASE_URI);
        r.setAuthorizationRequestCustomizer(builder -> {
            if (!m.isEmpty()) {
                builder.additionalParameters(m);
            }
        });
        return r;
    }

    @Bean
    public DefaultAuthenticationEventPublisher authenticationEventPublisher(ApplicationEventPublisher publisher) {
        return new DefaultAuthenticationEventPublisher(publisher) {
            @Override
            public void publishAuthenticationFailure(AuthenticationException exception, Authentication authentication) {
                try {
                    super.publishAuthenticationFailure(exception, authentication);
                } finally {
                    LOGGER.info("publishAuthenticationFailure: " + authentication, exception);
                }
            }
        };
    }

}

