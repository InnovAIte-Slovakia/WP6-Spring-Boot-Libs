package com.gratex.bl.json.security

import groovy.transform.CompileStatic
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.core.Authentication

@CompileStatic
interface AfterLogout {

    void handle(HttpServletRequest req, HttpServletResponse res, Authentication auth)
}