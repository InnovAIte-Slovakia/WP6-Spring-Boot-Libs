package com.gratex.bl.controller

import com.gratex.bl.generator.GroovyEntityGenerator
import groovy.transform.CompileStatic
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestMethod
import org.springframework.web.bind.annotation.RequestParam

@Controller
@CompileStatic
@RequestMapping(value = "/generator")
class EntityGeneratorController {

    @Autowired
    GroovyEntityGenerator groovyEntityGenerator

    @RequestMapping(value = '/entity', method = RequestMethod.GET)
    void generateEntity(HttpServletRequest req, HttpServletResponse res,
                 @RequestParam(value = "modules", required = false) List<String> modules) throws Exception {

/*        if (buildInfoETag.apply(req,res))
            return*/

        res.setContentType("application/x-zip-compressed")
        res.setHeader("Content-Disposition", 'attachment; filename="entity.zip"')
        try {
            groovyEntityGenerator.generate( res.getOutputStream(), modules)

            /*InputStream is = service.getTechDocStream(req, res, models, client)
            IOUtils.copy(is, res.getOutputStream())*/
            //res.flushBuffer()
        } catch (IOException ex) {
            throw new RuntimeException("IOError writing file to output stream: " + ex.getMessage())
        }
    }

}
