package com.gratex.bl.security

import groovy.transform.CompileStatic
import org.springframework.security.authentication.AbstractAuthenticationToken
import org.springframework.security.core.GrantedAuthority

@CompileStatic
class RunAsAuthenticationToken extends AbstractAuthenticationToken{

    final Object principal

    RunAsAuthenticationToken(Object principal) {
        this(principal, Collections.emptyList())
    }

    RunAsAuthenticationToken(Object principal, Collection<? extends GrantedAuthority> authorities) {
        super(authorities)
        this.principal = principal
        this.setAuthenticated(true)
    }

    @Override
    Object getPrincipal() {
        return principal
    }

    @Override
    Object getCredentials() {
        return null
    }
}
