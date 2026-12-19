package com.gratex.bl.controller

import groovy.transform.CompileStatic
import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ResponseBody

@Controller
@CompileStatic
class PingController {

    @ResponseBody
    @GetMapping(value = '/public/ping')
    void pingPublic() {
        //used by infra processes to check application is alive
        return
    }

    @ResponseBody
    @GetMapping(value = '/ping')
    void pingAuthenticated() {
        //used by UI to refresh session timeout
    }

}
