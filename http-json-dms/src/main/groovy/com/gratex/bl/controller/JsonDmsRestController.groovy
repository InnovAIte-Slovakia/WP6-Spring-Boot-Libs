package com.gratex.bl.controller

import com.gratex.bl.dsl.DslModelItem
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.dsl.DslProperty
import com.gratex.bl.generator.Description
import com.gratex.bl.interfaces.persistence.dms.DmsOptions
import com.gratex.bl.interfaces.persistence.dms.DmsService
import com.gratex.bl.interfaces.persistence.dms.FileInfo
import com.gratex.bl.interfaces.security.UserInfoRepository
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic
import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestMethod
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartHttpServletRequest

// @framework: Generic APP Controller
@RestController
@Component
@CompileStatic
@RequestMapping(value = "/dms/document")
class JsonDmsRestController
{

    @Autowired
    DmsService dmsService

    @Autowired
    UserInfoRepository userInfoRepository


    @Description("Uploads DMS document and returns document metadata: dmsId, fileSize, fileName, creeated and contantType")
    @RequestMapping( method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    def uploadDocument(MultipartHttpServletRequest request) {

        List<FileInfo> fileInfos = dmsService.uploadDocuments( request )
        //resolving user properties.
        List<Map> fileInfoMaps = fileInfos.collect ( item -> {
            Map result = dmsService.fromFileInfo(item)
            Map created = (Map)result.get('created')
            Map createdByInfo = [:]
            created.userInfo = createdByInfo


            MapExt userInfo = userInfoRepository.getByEntityId(created.get('user'))
            if ( userInfo != null ) {
                DslObject model = userInfoRepository.model()
                model.objectProperties?.each(entry -> {
                    DslModelItem prop = entry.value
                    if (prop instanceof DslProperty && prop.resolve) {
                        createdByInfo.put(prop.propertyId, userInfo.get(prop.propertyId))
                    }
                })
            }
            return result
        })

        //for backward compatibility if upload contains only one file return object otherwise return list
        return fileInfoMaps.size()==1?fileInfoMaps.first():fileInfoMaps
    }

    @Description("Returns file meta info of document with given docId")
    @RequestMapping(value = "/{docId}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    FileInfo getFileInfo(@PathVariable(name = "docId") String docId ) {
        dmsService.getFileInfo( docId, true )
    }

    @Description("Downloads document with given disposition response header set - for purposed of browser based user interface clients")
    @RequestMapping(value = "/{docId}/content", method = RequestMethod.GET)
    void contentDocument( HttpServletResponse response, @PathVariable(name = "docId") String docId ) {
        dmsService.downloadDocument( docId, response, new DmsOptions( onlyCurrentUser: true) )

    }

    @Description("Downloads document with given disposition response header unset for pure download of document")
    @RequestMapping(value = "/{docId}/content/download", method = RequestMethod.GET)
    void downloadDocument( HttpServletResponse response, @PathVariable(name = "docId") String docId ) {
        dmsService.downloadDocument( docId, response,
                new DmsOptions( onlyCurrentUser: true,
                        dispositionHeader : true )
        )
    }

    @Description("Downloads document with given disposition response header set - for purposed of browser based user interface clients")
    @RequestMapping(value = "/{docId}/thumbnail", method = RequestMethod.GET)
    void contentThumbnail( HttpServletResponse response, @PathVariable(name = "docId") String docId ) {
        dmsService.downloadThumbnail( docId, response, new DmsOptions( onlyCurrentUser: true) )

    }

    @Description("Downloads document with given disposition response header unset for pure download of document")
    @RequestMapping(value = "/{docId}/thumbnail/download", method = RequestMethod.GET)
    void downloadThumbnail( HttpServletResponse response, @PathVariable(name = "docId") String docId ) {
        dmsService.downloadThumbnail( docId, response,
                new DmsOptions( onlyCurrentUser: true,
                        dispositionHeader : true )
        )
    }

}
