package com.gratex.bl.dsl


import groovy.transform.CompileStatic

/**
 * Object type. Object contains named properties
 */
@CompileStatic
class DslPermission {
    Collection<String> tokens
    Collection<String> objectProperties

    //TODO: change except to deny. deny will throw immediate exception if permission satisfy.
    boolean deny
    List<DslNodePermission> nodePermissions

    DslPermission copyTo () {
        DslPermission to = new DslPermission()
        to.tokens = this.tokens
        to.objectProperties = this.objectProperties
        to.deny = this.deny
        to.nodePermissions = this.nodePermissions
        return to
    }
}