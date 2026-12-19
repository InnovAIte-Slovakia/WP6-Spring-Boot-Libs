package com.gratex.bl.controller

import com.gratex.bl.interfaces.security.PermissionService
import com.gratex.bl.model.SecurityModel
import groovy.transform.CompileStatic
import jakarta.servlet.http.HttpServletRequest
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.SpringApplication
import org.springframework.context.ApplicationContext
import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ResponseBody

@Controller
@CompileStatic
class ShutdownController {

    @Autowired
    private ApplicationContext appContext

    @Autowired PermissionService permissionService

    @ResponseBody
    @GetMapping(value = '/shutdown')
    void shutdown(HttpServletRequest req) {
        permissionService.assertPrivilege(SecurityModel.BuiltInTokens.ADMIN.toString())
        if ('0:0:0:0:0:0:0:1' == req.getRemoteAddr() ) {
            SpringApplication.exit(appContext)
            System.exit(0)
        }
    }

}
