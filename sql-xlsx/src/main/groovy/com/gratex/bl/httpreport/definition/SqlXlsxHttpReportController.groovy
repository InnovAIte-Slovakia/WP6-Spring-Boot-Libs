package com.gratex.bl.httpreport.definition

import groovy.transform.CompileStatic
import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.*

@Controller
@CompileStatic
@RequestMapping(value = "/report/sql")
class SqlXlsxHttpReportController {

    @ResponseBody
    @GetMapping(value = '/list')
    List list() throws Exception {
        def l = []
        for(def e in SqlXlsxHttpReport.oppened){
            l.add([
                'report' : e.value.httpReport.getClass().getName(),
                'spid' : e.key
            ])
        }
        l
    }

    @ResponseBody
    @PostMapping(value = '/kill')
    void kill(@RequestBody Map params) throws Exception {
        def spid = params.get('spid')
        if(spid){
            def c = SqlXlsxHttpReport.oppened.get(spid)
            if(c != null){
                c.kill()
            }
        }
    }

}
