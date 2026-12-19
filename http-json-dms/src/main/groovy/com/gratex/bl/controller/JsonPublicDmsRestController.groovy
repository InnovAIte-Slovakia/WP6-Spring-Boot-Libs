package com.gratex.bl.controller
/*


// @framework: Generic APP Controller
@RestController
@Component
@CompileStatic
@RequestMapping(value = "/public/dms/document")
class JsonPublicDmsRestController
{

    @Autowired
    DmsService dmsService

    @Description("Uploads DMS document and returns document metadata: dmsId, fileSize, fileName, creeated and contantType")
    @RequestMapping( method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    def uploadDocument(MultipartHttpServletRequest request) {

        List<FileInfo> fileInfos = dmsService.uploadDocuments( request )
        //resolving user properties.
        List<Map> fileInfoMaps = fileInfos.collect ( item -> {
            Map result = dmsService.fromFileInfo(item)
            return result
        })

        //for backward compatibility if upload contains only one file return object otherwise return list
        return fileInfoMaps.size()==1?fileInfoMaps.first():fileInfoMaps
    }

}
*/
