package com.gratex.bl.test

import groovy.transform.CompileStatic

/**
 * Just a helper class for internal use, mainly
 */
@CompileStatic
class TestCredentials {
    String user
    String password
    boolean serviceUser

    TestCredentials(String user, String password, boolean serviceUser) {
        this.user = user
        this.password = password
        this.serviceUser = serviceUser
    }
}
