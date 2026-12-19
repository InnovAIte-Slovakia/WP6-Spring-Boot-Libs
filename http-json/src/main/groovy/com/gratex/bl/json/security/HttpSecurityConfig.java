package com.gratex.bl.json.security;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;

public interface HttpSecurityConfig {

    void configure(HttpSecurity http);

}
