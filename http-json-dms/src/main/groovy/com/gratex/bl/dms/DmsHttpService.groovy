package com.gratex.bl.dms

import com.gratex.bl.dsl.DslModelItem
import com.gratex.bl.dsl.DslProperty
import com.gratex.bl.exception.FrameworkException
import com.gratex.bl.exception.code.ApplicationExceptions
import com.gratex.bl.exception.code.DmsValidationExceptions
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.persistence.dms.DmsOptions
import com.gratex.bl.interfaces.persistence.dms.DmsService
import com.gratex.bl.interfaces.persistence.dms.FileInfo
import com.gratex.bl.interfaces.persistence.dms.FileStorageService
import com.gratex.bl.model.DmsFile
import com.gratex.bl.object.MapExt
import com.gratex.bl.util.ObjectTraverse
import groovy.transform.CompileStatic
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.ApplicationContext
import org.springframework.http.ContentDisposition
import org.springframework.stereotype.Component
import org.springframework.util.StreamUtils
import org.springframework.web.multipart.MultipartFile
import org.springframework.web.multipart.MultipartRequest

/*
 This is business logic bean
 */

@Component
@CompileStatic
class DmsHttpService implements DmsService {

    static final Logger logger = LoggerFactory.getLogger(DmsService.class)

    @Autowired
    ApplicationContext applicationContext

    @Autowired(required = false)
    FileStorageService fileStorageService

    @Autowired
    DmsFile dmsFile

    TransactionContext tctx() {
        applicationContext.getBean(TransactionContext.class)
    }

    @Override
    Map fromFileInfo(FileInfo fileInfo) {
        dmsFile.fromFileInfo(fileInfo)
    }

    /*
     Uploads documents provided as files
     Assigns unique guid for each uploaded document
     */

    @Override
    List<FileInfo> uploadDocuments(MultipartRequest request, Closure validatePart = null) {

        List<MultipartFile> files = request.getFiles("file")

        if (!files){
            throw new FrameworkException(DmsValidationExceptions.EMPTY_MULTIPART,null)
        }

        if ( validatePart)
            files.each ( file-> validatePart.call(file))

        List<FileInfo> result = files.collect ( file ->
            file.getInputStream().withCloseable (is -> {

                FileInfo fileInfo = fileStorageService.write(file.getOriginalFilename(), is)
                logger.info("Document uploaded: ${file.getOriginalFilename()} with id: ${fileInfo.fileId()} size: ${fileInfo.fileSize()}")
                return fileInfo
            })
        )
        return result

    }

    /*
     This function stores document from input string to DMS
     And returns generated ID
     */
    @Override
    FileInfo getFileInfo(String docId, boolean onlyCurrentUser) {
        FileInfo fileInfo = fileStorageService.readFileInfo(docId)
        if (!fileInfo || (onlyCurrentUser && (
                fileInfo.createdBy() != tctx().currentUser || fileInfo.committed
        ))) {
            throw new FrameworkException(ApplicationExceptions.RESOURCE_NOT_FOUND,null, docId)
        }
        fileInfo
    }

    /*
     opts.setDispositionHeader - whether to set or not
     */
    @Override
    def downloadDocument(String docId, HttpServletResponse response, DmsOptions opts) {
        logger.debug("Downloading document: $docId")

        FileInfo fileInfo = fileStorageService.readFileInfo(docId)
        if (!fileInfo || (opts.onlyCurrentUser && (
                fileInfo.createdBy() != tctx().currentUser || fileInfo.committed
        ))) {
            throw new FrameworkException(ApplicationExceptions.RESOURCE_NOT_FOUND,null, docId)
        }

        logger.debug("Content type is: ${fileInfo.contentType()}")
        response.addHeader("Content-Type", fileInfo.contentType())
        if (opts.dispositionHeader) {
            def str = ContentDisposition.attachment().filename(fileInfo.fileName()).build().toString()
            response.addHeader("Content-Disposition", str)
        }

        fileStorageService.read(docId, { inputStream ->
            StreamUtils.copy(inputStream, response.getOutputStream())
        })

        response.flushBuffer()


    }

    @Override
    def downloadThumbnail(String docId, HttpServletResponse response, DmsOptions opts) {
        logger.debug("Downloading thumbnail: $docId")

        FileInfo fileInfo = fileStorageService.readFileInfo(docId)
        if (!fileInfo || !fileInfo.thumbnailContentType() || (opts.onlyCurrentUser && (
                fileInfo.createdBy() != tctx().currentUser || fileInfo.committed
        )))
            throw new FrameworkException(ApplicationExceptions.RESOURCE_NOT_FOUND,null, docId)

        logger.debug("Content type is: ${fileInfo.thumbnailContentType()}")
        response.addHeader("Content-Type", fileInfo.thumbnailContentType())
        if (opts.dispositionHeader) {
            def str = ContentDisposition.attachment().filename(fileInfo.fileName()).build().toString()
            response.addHeader("Content-Disposition", str)
        }

        fileStorageService.thumbnail(docId,  inputStream ->
            StreamUtils.copy(inputStream, response.getOutputStream())
        )

        response.flushBuffer()
    }

    @Override
    boolean purgeEntityFiles(MapExt entity) {

        ObjectTraverse dmsIdTraverse = new ObjectTraverse( entity.getModel()).closure(ctx -> {
            DslModelItem meta = ctx.meta
            if (meta instanceof DslProperty && meta.dmsId) {
                fileStorageService.purge(ctx.value.toString(),null)
            }

            return null
        })
        dmsIdTraverse.apply(tctx(), entity , entity)

    }


}