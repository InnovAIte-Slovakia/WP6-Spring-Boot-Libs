// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.persistence.dms;

import com.gratex.bl.object.MapExt;
import groovy.lang.Closure;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartRequest;

import java.util.List;
import java.util.Map;

/**
 * Business logic for document management: uploading, downloading and purging files.
 *
 * <p>Implemented by {@code DmsHttpService}, which delegates storage to a
 * {@link FileStorageService} and metadata conversion to the {@code DmsFile} model.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash</p>
 */
public interface DmsService {

    /**
     * Uploads all files from the request and assigns a unique guid to each.
     *
     * @param request multipart request carrying the files
     * @return list of file infos for the uploaded files
     */
    List<FileInfo> uploadDocuments(MultipartRequest request);

    /**
     * Uploads documents provided as files, assigning a unique guid to each.
     *
     * @param request       multipart request carrying the files
     * @param validatePart closure invoked for each part before upload, may be {@code null}
     * @return list of file infos for the uploaded files
     */
    List<FileInfo> uploadDocuments(MultipartRequest request, Closure validatePart);

    /**
     * Retrieves metadata of a stored document.
     *
     * @param docId           id of the document
     * @param onlyCurrentUser when {@code true}, restricts access to files created by the current user
     * @return file info of the document
     */
    FileInfo getFileInfo(String docId, boolean onlyCurrentUser);

    /**
     * Streams a document to the HTTP response.
     *
     * @param docId     id of the document
     * @param response  HTTP response to stream to
     * @param opts      download options
     * @return {@code null} when the document was streamed successfully
     */
    Object downloadDocument(String docId, HttpServletResponse response, DmsOptions opts);

    /**
     * Streams a thumbnail of a document to the HTTP response.
     *
     * @param docId     id of the document
     * @param response  HTTP response to stream to
     * @param opts      download options
     * @return {@code null} when the thumbnail was streamed successfully
     */
    Object downloadThumbnail(String docId, HttpServletResponse response, DmsOptions opts);

    /**
     * Converts an internal {@link FileInfo} into a map using the {@code DmsFile} model.
     *
     * @param fileInfo file info to convert
     * @return map representation of the file info
     */
    Map fromFileInfo(FileInfo fileInfo);

    /**
     * Permanently purges all DMS files referenced from the given entity.
     *
     * @param entity entity map whose {@code dmsId} properties are scanned
     * @return {@code true}
     */
    boolean purgeEntityFiles(MapExt entity);
}
