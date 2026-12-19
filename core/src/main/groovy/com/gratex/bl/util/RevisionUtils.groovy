package com.gratex.bl.util

import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic
import org.bson.types.ObjectId

import java.time.LocalDateTime

@CompileStatic
class RevisionUtils {

     static boolean isValid ( Map entity) {
         Map revision = (Map) entity._revision
         if (revision == null)     // no revision exists means new entity so return true
             return true
         return revision.valid != false      // null means also true
     }

    static ObjectId revisionId (Map entity) {
        if (entity instanceof Map) {
            Map revision = (Map) entity._revision
            return (ObjectId)revision?.revisionId
        }
        return null
    }

    static ObjectId wsRevisionId (Map entity) {
        if (entity instanceof Map) {
            Map revision = (Map) entity._revision
            return (ObjectId)revision?.wsRevisionId
        }
        return null
    }

    static MapExt modifiedInfo (MapExt parent, String property, TransactionContext ctx ) {

        LocalDateTime modified = ctx.getTransactionTime()
        String user = ctx.getCurrentUser()

        MapExt info = parent.makeMap(property)
        info.date = modified

        if ( user != null) {
            info.user = user
        }
        info

    }

    /**
     * Sets values for sub entity
     * @param entity
     * @param revisionId
     * @param wsRevision
     * @param tctx
     */
    static void setRevisionId (MapExt entity, ObjectId revisionId, boolean wsRevision, TransactionContext tctx) {

        MapExt revision =  entity.map('_revision')
        if( revision == null ) {
            revision = entity.makeMap( '_revision')
            modifiedInfo ( revision, 'created', tctx)
        }
        modifiedInfo ( revision, 'modified', tctx)
        revision.revisionId = revisionId
        if ( wsRevision && tctx.httpContext )
            revision.wsRevisionId = revisionId

    }


}
