package com.gratex.bl.config;

import jakarta.servlet.http.HttpServletRequest;

public interface QueryTokenUrls {

    boolean match(HttpServletRequest request);

    String token(String id);

}
