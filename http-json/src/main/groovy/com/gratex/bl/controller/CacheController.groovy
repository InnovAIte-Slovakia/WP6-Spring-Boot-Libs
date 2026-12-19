package com.gratex.bl.controller

import com.gratex.bl.interfaces.cache.EnumCacheService
import com.gratex.bl.interfaces.security.PermissionService
import com.gratex.bl.model.SecurityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.MediaType
import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.*

@Controller
@CompileStatic
@RequestMapping(value = "/cache")
class CacheController {

    @Autowired(required = false)
    EnumCacheService cacheService

    @Autowired PermissionService permissionService

    @ResponseBody
//    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PostMapping(value = '/release', consumes = MediaType.APPLICATION_JSON_VALUE)
    void release() throws Exception {
        permissionService.assertPrivilege(SecurityModel.BuiltInTokens.ADMIN.toString())
        if(cacheService == null) return
        cacheService.releaseAll(System.currentTimeMillis())
    }

    @ResponseBody
//    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PostMapping(value = '/release/{type}', consumes = MediaType.APPLICATION_JSON_VALUE)
    void release(@PathVariable String type) throws Exception {
        permissionService.assertPrivilege(SecurityModel.BuiltInTokens.ADMIN.toString())
        if(cacheService == null) return
        cacheService.release(type)
    }

    @ResponseBody
//    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PostMapping(value = '/release/{type}/{code}', consumes = MediaType.APPLICATION_JSON_VALUE)
    void releaseCode(@PathVariable String type, @PathVariable String code) throws Exception {
        permissionService.assertPrivilege(SecurityModel.BuiltInTokens.ADMIN.toString())
        if(cacheService == null) return
        cacheService.release(type, code)
    }

    @ResponseBody
//    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @GetMapping(value = '/cacheStats')
    Map<String, Object>  cacheStats() throws Exception {
        permissionService.assertPrivilege(SecurityModel.BuiltInTokens.ADMIN.toString())
        if(cacheService == null) return null
        return cacheService.cacheStats()
    }

    @ResponseBody
    @GetMapping("/debug")
    String debug() throws Exception{
        permissionService.assertPrivilege(SecurityModel.BuiltInTokens.ADMIN.toString())
        if(cacheService == null) return null
        return "<html><body>" + Inet4Address.getLocalHost().getHostAddress() + "<br>" + cacheService.debug() + "</html></body>"
    }

}
