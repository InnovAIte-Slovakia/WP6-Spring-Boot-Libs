package com.gratex.bl.controller
// @framework: Generic APP Controller
/*
@CompileStatic
@ResponseBody
class ProcessDmsFileController<T extends JsonEntityService> extends JsonBaseRestController<T>
{

    @Autowired
    FileStorageService fileStorageService

    @Autowired
    DmsService dmsService

    ProcessDmsFileController(T service){
        super(service)
    }

    void validatePart ( MultipartFile part ){}

    @Description("Uploads DMS document and returns document metadata: dmsId, fileSize, fileName, creeated and contantType")
    @RequestMapping( method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    def uploadDocument(MultipartHttpServletRequest request, HttpServletResponse response ) {

        List<FileInfo> fileInfos = dmsService.uploadDocuments( request ) { MultipartFile part ->
            validatePart(part)
        }

        //create process file entity for each file
        fileInfos.each{ FileInfo fi ->
            getService().createPrimary([
                   file : dmsService.fromFileInfo(fi)
            ]) { EntityContext ctx->
                ctx.addEvent(new Event(
                        beanName: 'coreProcessEntityEventHandler',
                ))
            }
        }

        //for backward compatibility if upload contains only one file return object otherwise return list
        return fileInfos.size()==1?fileInfos.first():fileInfos
    }

    @Description("Returns file meta info of document with given docId")
    @RequestMapping(value = "/{docId}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    FileInfo getFileInfo(@PathVariable String docId ) {
        dmsService.getFileInfo( docId, true )
    }
}
*/
