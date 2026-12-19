package com.gratex.bl.test

// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash

import groovy.transform.CompileStatic

/**
 * Groups common data of a single enviroment
 */
@CompileStatic
class TestEnvironmentInfo {
    TestAuthType authType
    List exportIgnore = []
    Map<String, TestConnectionInfo> appMap = [:]
    TestJdbcInfo jdbc
    String metadata
}
