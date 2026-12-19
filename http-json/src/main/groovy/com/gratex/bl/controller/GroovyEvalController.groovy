package com.gratex.bl.controller

import com.gratex.bl.interfaces.security.PermissionService
import com.gratex.bl.model.SecurityModel
import com.gratex.bl.util.GroovyResourceEvaluator
import groovy.transform.CompileStatic
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.ApplicationContext
import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestMethod
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseBody

@Controller
@CompileStatic
@RequestMapping(value = "/groovyPatch")
class GroovyEvalController {

    @Autowired
    GroovyResourceEvaluator groovyResourceEvaluator

    @Autowired
    ApplicationContext applicationContext

    @Autowired
    PermissionService permissionService

    @ResponseBody
    @RequestMapping(value = '/evalResource', method= RequestMethod.PUT)
    Object evalResource(@RequestParam String path, HttpServletRequest req, HttpServletResponse res) throws Exception{
        permissionService.assertPrivilege(SecurityModel.BuiltInTokens.ADMIN.toString())

        groovyResourceEvaluator.evalResource(path, [
                applicationContext: applicationContext
        ])
    }

}
