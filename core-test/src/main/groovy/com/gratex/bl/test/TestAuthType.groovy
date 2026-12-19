package com.gratex.bl.test

import groovy.transform.CompileStatic

/**
 * Enum for authentification type used in @{@link com.gratex.bl.test.TestAuth} requests
 */
@CompileStatic
enum TestAuthType {
    BASIC,
    OPEN_ID,
    JWT_TOKEN
}