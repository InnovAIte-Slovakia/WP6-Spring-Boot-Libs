package com.gratex.bl.config;

import jakarta.servlet.http.HttpServletRequest;

public interface BearerTokenResolverValidator {

    void validate(HttpServletRequest request, String token);

}
