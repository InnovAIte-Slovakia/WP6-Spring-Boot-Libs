package com.gratex.bl.config;

import com.nimbusds.jwt.JWT;
import com.nimbusds.jwt.JWTParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.OidcUserInfo;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;

import java.text.ParseException;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class DefaultOidcUserWithAcessToken extends DefaultOidcUser {
    
    final static Logger logger = LoggerFactory.getLogger(DefaultOidcUserWithAcessToken.class);

    final OAuth2AccessToken accessToken;
    private Map<String, Object> attributes;

    private void updateAttributes(boolean logAccessToken) {
        try {
            JWT w = JWTParser.parse(accessToken.getTokenValue());
            if(logAccessToken) {
                logger.info(w.getParsedString());
            }
            
            this.attributes = new HashMap<>(w.getJWTClaimsSet().getClaims() );
            this.attributes.putAll(super.getAttributes());
        } catch (ParseException e) {
            throw new RuntimeException(e);
        } 
    }
    

    public DefaultOidcUserWithAcessToken(OAuth2AccessToken accessToken, Collection<? extends GrantedAuthority> authorities, OidcIdToken idToken, boolean logAccessToken) {
        super(authorities, idToken);
        this.accessToken = accessToken;
        updateAttributes(logAccessToken);
    }

    public DefaultOidcUserWithAcessToken(OAuth2AccessToken accessToken, Collection<? extends GrantedAuthority> authorities, OidcIdToken idToken, boolean logAccessToken, String nameAttributeKey) {
        super(authorities, idToken, nameAttributeKey);
        this.accessToken = accessToken;
        updateAttributes(logAccessToken);
    }

    public DefaultOidcUserWithAcessToken(OAuth2AccessToken accessToken, Collection<? extends GrantedAuthority> authorities, OidcIdToken idToken, boolean logAccessToken, OidcUserInfo userInfo) {
        super(authorities, idToken, userInfo);
        this.accessToken = accessToken;
        updateAttributes(logAccessToken);
    }

    public DefaultOidcUserWithAcessToken(OAuth2AccessToken accessToken, Collection<? extends GrantedAuthority> authorities, OidcIdToken idToken, boolean logAccessToken, OidcUserInfo userInfo, String nameAttributeKey) {
        super(authorities, idToken, userInfo, nameAttributeKey);
        this.accessToken = accessToken;
        updateAttributes(logAccessToken);
    }

    @Override
    public Map<String, Object> getAttributes() {
        return attributes;
    }
}
