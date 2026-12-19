package com.gratex.bl.model

import groovy.transform.CompileStatic

@CompileStatic
class SecurityModel {

    /**
     * As nobody owns this token it can be used to deny some feature, e.g. to deny deleting items from array
     */
    static final String DENY_ALL = 'denyAll'
    /**
     * Everyone owns this token by design. It is used to allow access to any authenticated user
     */
    static final String ALLOW_ALL = 'allowAll'

    static enum PermissionType {
        read,
        create,
        update,
        write, //applies for create and update
        delete,
        execute,    //applies for calculation services and workflow actions, no need to combine with other permissions
        all, //applies for all crud permissions create, read, update, delete
        exportAll // allows to export all data without limits
    }

    static enum BuiltInTokens {
        ADMIN,
        MONITOR,
        BATCH_EXECUTE,
        BATCH_MONITOR,
    }
}
