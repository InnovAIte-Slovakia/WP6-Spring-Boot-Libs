package com.gratex.bl.model


import com.gratex.bl.dsl.DslObject
import com.gratex.bl.exception.FrameworkException
import com.gratex.bl.exception.code.ValidationExceptions
import com.gratex.bl.interfaces.EntityOptions
import com.gratex.bl.interfaces.RuleContext
import com.gratex.bl.interfaces.persistence.dms.FileInfo
import com.gratex.bl.interfaces.persistence.dms.FileStorageService
import com.gratex.bl.object.MapExt
import com.gratex.bl.util.Assert
import groovy.transform.CompileStatic
import groovy.transform.TypeCheckingMode
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

// @model: Create / update common attributes
// TODO: To be removed once it is in framework
@Component
@CompileStatic
class DmsFile extends EntityModel {

    @Autowired(required = false)
    FileStorageService fileStorageService

    @Override
    def init() {
        object([
                dmsId               : string().itemId().dmsId().required().framework()
                .name('Dms Id')
                        .description("Reference to DMS file storage"),
                dmsUrl              : string().required().calculated().persistent(false).framework()
                .name ('Dms url').description('Url where this dms file is accessible'),
                fileSize            : int64().calculated().name('File size')
                        .description("File size"),
                fileName            : string().required().calculated().name('File name').maxLength(100)
                        .description("File name"),
                renameFileName       : string().persistent(false).name('Rename file name').maxLength(100)
                        .description("Rename file name"),
                created             : object([
                        date: dateTime().required()
                            .name ('Date created')
                            .description("Date time of the record creation"),
                        user: string()// required : true, TODO: allow anonymous write?
                            .name('User Id')
                            .description("User code who created the record")
                ]).calculated()
                        .name('Dms file created')
                    .description('Dms file creation data'),
                contentType         : string().required().calculated().framework()
                    .name('Content type')
                        .description("File content type"),
                thumbnailContentType: string().calculated().framework()
                    .name('Thumbnail content type')
                        .description("Thumbnail content type if thumbnail exists")
        ])
                .inputRule('extendFileInfo', ctx -> {

                    // for edit mode clear file name to recalculate
                    if ( ctx.originalValueMap != null && ctx.isChanged('dmsId'))
                        ctx.valueMap.fileName = null

                    //if update and rename file is not empty then rename in dms
                    if ( ctx.originalValueMap != null && ctx.valueMap.renameFileName != null ) {
                        fileStorageService.rename(ctx.valueMap.string('dmsId'), ctx.valueMap.string('renameFileName'))
                        ctx.valueMap.fileName = ctx.valueMap.renameFileName
                    }

                    extendFileInfo(ctx)
                })
                .saveRule('extendFileInfo', ctx -> {
                    extendFileInfo(ctx)
                })
                .readRule('dmsUrl', rctx -> {
                    String entityUrl = entityUrl(rctx.options)
                    if (entityUrl) {
                        def entityId = rctx.repository.entityId( (MapExt)(rctx.rootEntity ?: rctx.entity) )
                        Assert.notNull(entityId)?.message("Entity id not present in current context")
                        Map map = (Map) rctx.value
                        map.dmsUrl = "$entityUrl/$entityId/dms/document/${map.dmsId}".toString()
                    }
                }).name ('Dms file').description('Dms file data')

    }

    protected void setFileInfo (Map fileInfoItem, FileInfo fileInfo ) {
        fileInfoItem.fileSize = fileInfo.fileSize()
        fileInfoItem.contentType = fileInfo.contentType()
        fileInfoItem.thumbnailContentType = fileInfo.thumbnailContentType()
        fileInfoItem.fileName = fileInfo.fileName()

        if ( fileInfoItem instanceof MapExt ) {
            DslObject fiModel = fileInfoItem.getModel()
            int maxLength = fiModel.selectOne('fileName').asProperty().maxLength
            if ( fileInfo.fileName() != null &&
                    fileInfo.fileName().length() > maxLength)
                throw new FrameworkException(ValidationExceptions.FILE_NAME_TOO_LONG, (Throwable)null, fileInfo.fileName(), maxLength)
        }
        Map created = [
                user : fileInfo.createdBy()?:null,
                date : fileInfo.created()
        ]

        fileInfoItem.created = created
    }

    void extendFileInfo ( RuleContext ctx ) {
        MapExt fileInfoItem = ctx.valueMap
        //check file name property to execute extension only for the first time
        if ( fileInfoItem.fileName == null ) {
            String dmsId = fileInfoItem.string('dmsId')
            if ( dmsId == null ) {
                throw new FrameworkException( ValidationExceptions.MODEL_REQUIRED_PROPERTY_ERROR,
                        null,ctx.value, ctx.path)
            }
            FileInfo fileInfo = fileStorageService.readFileInfo(dmsId)

            if ( fileInfo == null )
                throw new FrameworkException( ValidationExceptions.REFERENTIAL_INTEGRITY_ERROR,
                        null,ctx.path, ctx.value,
                        'FileStorageService' )

            setFileInfo ( fileInfoItem , fileInfo)
        }

    }

    String calculateHash( String dmsId) {
        FileInfo fileInfo = fileStorageService.readFileInfo( dmsId)
        return fileInfo.hash()
    }

    Map fromFileInfo ( FileInfo fileInfo) {
        Map fileInfoItem = [ dmsId : fileInfo.fileId()]
        setFileInfo( fileInfoItem, fileInfo )
        return fileInfoItem
    }

    @CompileStatic(TypeCheckingMode.SKIP)
    String entityUrl (EntityOptions options ) {
        return options?.entityUrl
    }
}
