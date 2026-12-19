package com.gratex.bl.test


import groovy.transform.CompileStatic
import io.restassured.http.Headers
import io.restassured.response.Response
import org.awaitility.Awaitility

import java.util.concurrent.TimeUnit

/**
 * Async polling wrapper for HTTP GET calls with authentication using {@link com.gratex.bl.test.TestAuth}'s functions.
 * Provides polling patterns with Awaitility for waiting on async state changes in background/batch processes.
 * Similar to {@link TestHttp} but with Awaitility polling capabilities.
 * Uses current user's credentials and current application's {@link TestConnectionInfo}
 * for authenticated requests provided by {@link com.gratex.bl.test.TestContext}.
 *
 * Generated/modified by AI RooCode, used model google/claude-haiku-4-5
 */
@CompileStatic
class TestHttpAsync {

    /**
     * Polls authenticated http get on current application's baseUrl + relUrl until condition is met
     * @param relUrl
     * @param headers
     * @param timeout maximum time to wait
     * @param timeUnit unit of timeout
     * @param condition closure that returns true when condition is met
     * @return HTTP response when condition is satisfied
     */
    static Response getAsync(String relUrl, Headers headers = null, long timeout, TimeUnit timeUnit, Closure<Boolean> condition) {
        Response result = null
        Awaitility.await()
                .atMost(timeout, timeUnit)
                .pollInterval(1, TimeUnit.SECONDS)
                .until({
                    result = TestHttp.get(relUrl, headers)
                    return condition.call(result)
                })
        return result
    }

    /**
     * Polls authenticated http get on current application's baseUrl + relUrl until entity condition is met
     * @param location
     * @param timeout maximum time to wait
     * @param timeUnit unit of timeout
     * @param condition closure that receives entity map and returns true when condition is met
     * @return entity map when condition is satisfied
     */
    static Map getEntityAsync(String location, long timeout, TimeUnit timeUnit, Closure<Boolean> condition) {
        Map result = null
        Awaitility.await()
                .atMost(timeout, timeUnit)
                .pollInterval(1, TimeUnit.SECONDS)
                .until({
                    result = TestHttp.getEntityMap(location)
                    return condition.call(result)
                })
        return result
    }

    /**
     * Polls authenticated http get on current application's baseUrl + relUrl with user and app context until entity condition is met
     * @param location
     * @param user user email/identifier
     * @param app application identifier
     * @param timeout maximum time to wait
     * @param timeUnit unit of timeout
     * @param condition closure that receives entity map and returns true when condition is met
     * @return entity map when condition is satisfied
     */
    static Map getEntityAsyncWithUserAndApp(String location, String user, String app, long timeout, TimeUnit timeUnit, Closure<Boolean> condition) {
        Map result = null
        Awaitility.await()
                .atMost(timeout, timeUnit)
                .pollInterval(1, TimeUnit.SECONDS)
                .until({
                    Boolean conditionMet = TestContext.withUserAndApp(user, app, {
                        result = TestHttp.getEntityMap(location)
                        return condition.call(result)
                    }) as Boolean
                    return conditionMet
                })
        return result
    }

    /**
     * Polls RQL query on current application's baseUrl + relUrl until condition is met
     * @param relUrl
     * @param rql RQL query string
     * @param timeout maximum time to wait
     * @param timeUnit unit of timeout
     * @param condition closure that receives list of maps and returns true when condition is met
     * @return list of maps when condition is satisfied
     */
    static Object getRqlAsync(String relUrl, String rql, long timeout, TimeUnit timeUnit, Closure<Boolean> condition) {
        Object result = null
        Awaitility.await()
                .atMost(timeout, timeUnit)
                .pollInterval(10, TimeUnit.SECONDS)
                .until({
                    result = TestHttp.getRql(relUrl, rql)
                    return condition.call(result)
                })
        return result
    }
    /**
     * Polls RQL query on current application's baseUrl + relUrl until condition is met
     * @param relUrl
     * @param rql RQL query string
     * @param timeout maximum time to wait
     * @param timeUnit unit of timeout
     * @param condition closure that receives list of maps and returns true when condition is met
     * @return list of maps when condition is satisfied
     */
    static Object getRqlCountAsync(String relUrl, String rql, long timeout, TimeUnit timeUnit, Closure<Boolean> condition) {
        Object result = null
        Awaitility.await()
                .atMost(timeout, timeUnit)
                .pollInterval(10, TimeUnit.SECONDS)
                .until({
                    result = TestHttp.getRqlCount(relUrl, rql)
                    return condition.call(result)
                })
        return result
    }
    /**
     * Polls custom condition asynchronously using Awaitility
     * @param timeout maximum time to wait
     * @param timeUnit unit of timeout
     * @param condition closure that returns true when condition is met
     */
    static void pollAsync(long timeout, TimeUnit timeUnit, Closure<Boolean> condition) {
        Awaitility.await()
                .atMost(timeout, timeUnit)
                .pollInterval(1, TimeUnit.SECONDS)
                .until(condition)
    }

    /**
     * Polls custom condition asynchronously using Awaitility with user context
     * @param user user email/identifier
     * @param timeout maximum time to wait
     * @param timeUnit unit of timeout
     * @param condition closure that returns true when condition is met
     */
//    static void pollAsyncWithUser(String user, long timeout, TimeUnit timeUnit, Closure<Boolean> condition) {
//        Awaitility.await()
//                .atMost(timeout, timeUnit)
//                .pollInterval(1, TimeUnit.SECONDS)
//                .until({
//                    return TestContext.withUser(user, condition) as Boolean
//                })
//    }

    /**
     * Polls custom condition asynchronously using Awaitility with user and app context
     * @param user user email/identifier
     * @param app application identifier
     * @param timeout maximum time to wait
     * @param timeUnit unit of timeout
     * @param condition closure that returns true when condition is met
     */
    static void pollAsyncWithUserAndApp(String user, String app, long timeout, TimeUnit timeUnit, Closure<Boolean> condition) {
        Awaitility.await()
                .atMost(timeout, timeUnit)
                .pollInterval(1, TimeUnit.SECONDS)
                .until({
                    return TestContext.withUserAndApp(user, app, condition) as Boolean
                })
    }
}
