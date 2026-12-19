// Generated/modified by AI Kilo Code 7.8.27-gratex-028, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.controller

import com.gratex.bl.techdoc.MetadataExportComponent
import groovy.transform.CompileStatic
import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestMethod
import org.springframework.web.bind.annotation.RequestParam

@Controller
@CompileStatic
@RequestMapping(value = "/public/techdoc")
class TechDocController {

    @Autowired
    MetadataExportComponent metadataExportComponent

    @RequestMapping(value = '/metadata-export', method = RequestMethod.GET)
    void metadataExport(HttpServletResponse res,
                        @RequestParam(value = "modules", required = false) List<String> modules,
                        @RequestParam(value = "entity", required = false) String entity) throws Exception {

/*        if (buildInfoETag.apply(req,res))
            return*/

        if(!entity) {
            res.setContentType("application/x-zip-compressed")
            res.setHeader("Content-Disposition", 'attachment; filename="metadataExport.zip"')
            res.setHeader("Content-Description", "File Transfer")
        } else {
            res.setContentType("text/html; charset=utf-8")
            res.setHeader("Content-Disposition", 'attachment; filename="'+entity+'.html"')
        }

        try {

            metadataExportComponent.generateStructure(res.getOutputStream(), modules)

        } catch (IOException ex) {
            ex.printStackTrace()
            throw new RuntimeException("IOError writing file to output stream: " + ex.getMessage())
        }
    }

}
