package com.gratex.bl.test

import groovy.transform.CompileStatic

/**
 * This interface enables to specify enviroment info per application
 * on project basis ans is used to initialize {@link com.gratex.bl.test.TestContext}
 *
 * You should have one implementation of this interface reused
 * accross your tests (perhaps in a base class) in your project
 */
@CompileStatic
interface TestEnvironmentConfigProvider {
    Map<String, TestEnvironmentInfo> connectInfoConfig()
}