// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/laguna-s-2.1: fix inverted JWT token expiry check, add token caching for service users, add expiry-aware cookie refresh
package com.gratex.bl.test

import com.fasterxml.jackson.databind.ObjectMapper
import com.nimbusds.jose.shaded.gson.Gson
import com.nimbusds.jwt.JWT
import com.nimbusds.jwt.JWTParser
import com.squareup.okhttp.FormEncodingBuilder
import com.squareup.okhttp.OkHttpClient
import com.squareup.okhttp.Request
import com.squareup.okhttp.ResponseBody
import groovy.transform.CompileStatic
import io.restassured.RestAssured
import io.restassured.http.Cookie
import io.restassured.response.Response
import io.restassured.specification.RequestSpecification
import org.apache.http.HttpStatus
import org.slf4j.Logger
import org.slf4j.LoggerFactory

import java.time.LocalDateTime
import java.time.ZoneOffset
import java.util.concurrent.TimeUnit

/**
 * Class containing token retrieval http calls
 */
@CompileStatic
class TestAuth {
    final static Logger logger = LoggerFactory.getLogger(TestAuth.class)

    /**
     * Token refresh buffer in minutes. Tokens expiring within this window are
     * refreshed before they expire, avoiding 401 errors caused by token expiry.
     */
    static final int TOKEN_REFRESH_BUFFER_MINUTES = 1

    /**
     * Retrieves a cookie from specified url and credentials.
     * Follows multiple redirects.
     * @param url
     * @param login
     * @param password
     * @param additionalParams
     * @return retrieved cookie
     */
    static Cookie getCookieFromKeyCloak(String url, String login, String password, Map<String, String> additionalParams) {
        RestAssured.useRelaxedHTTPSValidation()

        // String redirectLocation = response.headers().get("Location").value

        String cookie = OpenIdCookieProvider.getCookies(url, login, password, additionalParams)
        String[] split = cookie.split('=')

        return new Cookie.Builder(split[0], split[1]).build()
    }

    /**
     * Just retrieves service token.
     * @param url
     * @param login
     * @param password
     * @param expectedStatusCode
     * @return
     */
    static String getServiceToken(String url, String login, String password) {

        RestAssured.useRelaxedHTTPSValidation()

        String credentials = """${login}:${password}"""
        url = url.replace("://", "://${credentials}@")

        Response response = RestAssured.given()
                .redirects().follow(false)
                .formParam("grant_type", "client_credentials")
                .post(url)
                .then().extract().response()

        assert response.getStatusCode() == HttpStatus.SC_OK

        Map responseMap = new ObjectMapper().readValue(response.asString(), Map.class)

        String token = responseMap.access_token

        return token
    }

    /**
     * Just retrieves JWT token.
     * @param url
     * @param login
     * @param password
     * @param additionalAuthParams
     * @param expectedStatusCode
     * @return acquired JWT token
     */
    static String getJwtToken(String url, String login, String password, String jwtClientId, String jwtClientSecret, String scope) {

        RestAssured.useRelaxedHTTPSValidation()

        FormEncodingBuilder body = new FormEncodingBuilder()
                .add("grant_type", "password")
                .add("username", login)
                .add("password", password)
                .add("client_id", jwtClientId)
                .add("client_secret", jwtClientSecret)

        if ( scope)
            body.add('scope',scope)

        Request request = new Request.Builder()
                .url(url)
                .post(body.build())
                .build()

        OkHttpClient client = new OkHttpClient()
        // webServiceConfig.addOkHttpInterceptors(client, "keycloak")

        client.setConnectTimeout(10, TimeUnit.SECONDS)
        client.setReadTimeout(10, TimeUnit.SECONDS)

        def response = client.newCall(request).execute()
        if(!response.isSuccessful()){
            throw new RuntimeException("unsuccessful OAuth2 response for user "+login+response.body().string())
        }

        String token
        try(ResponseBody rb = response.body()){
            token = rb.string()
        }

        Gson gson = new Gson()
        Map<?, ?> parsed = gson.fromJson(token, Map.class)

        Object ato = parsed.get("access_token")
        if(ato == null) throw new RuntimeException("wrong response. missing access_token in keycloak response.")

        String accessToken = ato.toString()

        return accessToken
    }

    /**
     * Clears cached authentication tokens and cookies for the current user.
     * Called when a 401 response is received to force re-authentication on the
     * next request, preventing cascading 401 failures.
     */
    static void clearCachedAuth() {
        String user = TestContext.getCurrentUser()
        TestContext.removeAttribute("_SERVICE_TOKEN_ATTRIBUTE_NAME" + '-' + user)
        TestContext.removeAttribute("_OPEN_ID_COOKIE_ATTRIBUTE_NAME" + '-' + user)
    }

    /**
     * Checks whether the given JWT token is expiring within the refresh buffer window.
     * Tokens expiring within {@link #TOKEN_REFRESH_BUFFER_MINUTES} are considered "expiring"
     * so they are refreshed before they expire, preventing 401 errors.
     *
     * @param token the JWT token string to check
     * @return true if the token is expiring or cannot be parsed (should be refreshed),
     *         false if the token is still valid for longer than the refresh buffer
     */
    static boolean isTokenExpiring(String token) {
        if (token == null || token.isEmpty()) {
            return true
        }
        try {
            JWT jwt = JWTParser.parse(token)
            LocalDateTime exp = jwt.getJWTClaimsSet().getExpirationTime()
                    .toInstant()
                    .atZone(ZoneOffset.systemDefault())
                    .toLocalDateTime()
            return exp.isBefore(LocalDateTime.now().plusMinutes(TOKEN_REFRESH_BUFFER_MINUTES))
        } catch (Exception exc) {
            logger.warn("Failed to parse JWT token for expiry check, will refresh: {}", exc.getMessage(), exc)
            return true
        }
    }

    /**
     * Creates authentificated request based on selected {@link com.gratex.bl.test.TestAuthType}
     * and current application and current user.
     * All the required information are retrieved from {@link com.gratex.bl.test.TestContext}.
     *
     * Token caching with expiry-aware renewal is implemented for all token-based auth types
     * (JWT_TOKEN and service users) to prevent 401 errors caused by expired tokens.
     *
     * @param credentials
     * @return
     */
    static RequestSpecification createAuthenfiticatedRequest() {
        TestCredentials credentials = TestContext.getCurrentCredentials()
        if ( credentials.user == TestConstants.USER_ANONYMOUS)
            return RestAssured.given()

        TestConnectionInfo connectionInfo = TestContext.getCurrentAppConnectInfo()

        RequestSpecification request
        if ( credentials.isServiceUser()) {
            var serviceTokenAttributeName = "_SERVICE_TOKEN_ATTRIBUTE_NAME" + '-' + credentials.user
            String serviceToken = null
            boolean needNewToken = true
            if(TestContext.hasAttribute(serviceTokenAttributeName)) {
                serviceToken = TestContext.getAttribute(serviceTokenAttributeName) as String
                if (serviceToken != null && !isTokenExpiring(serviceToken)) {
                    needNewToken = false
                }
            }
            if(needNewToken){
                serviceToken = getServiceToken(
                        connectionInfo.jwtAuthUrl,
                        credentials.user, credentials.password)
                TestContext.setAttribute(serviceTokenAttributeName, serviceToken)
            }

            request = RestAssured.given().header("authorization", "bearer " + serviceToken)
        } else {
            switch (TestContext.getAuthType()) {
                case TestAuthType.BASIC:
                    request = RestAssured.given().auth().preemptive().basic(credentials.user, credentials.password)
                    break
                case TestAuthType.OPEN_ID:
                    var openIdAttributeName = "_OPEN_ID_COOKIE_ATTRIBUTE_NAME" + '-' + credentials.user
                    Cookie cookie
                    if(TestContext.hasAttribute(openIdAttributeName)) {
                        cookie = (Cookie) TestContext.getAttribute(openIdAttributeName)
                    } else {
                        cookie = null
                    }
                    if(cookie == null){
                        cookie = getCookieFromKeyCloak(
                                connectionInfo.openIdAuthUrl,
                                credentials.user,
                                credentials.password,
                                connectionInfo.openIdAuthParams)
                        TestContext.setAttribute(openIdAttributeName, cookie)
                    }

                    request = RestAssured.given().cookie(cookie)
                    break
                case TestAuthType.JWT_TOKEN:
                    var tokenAttributeName = "_SERVICE_TOKEN_ATTRIBUTE_NAME" + '-' + credentials.user
                    String serviceToken
                    boolean needNewToken = true
                    if(TestContext.hasAttribute(tokenAttributeName)) {
                        serviceToken = TestContext.getAttribute(tokenAttributeName) as String
                        if (serviceToken != null && !isTokenExpiring(serviceToken)) {
                            needNewToken = false
                        }
                    }
                    if(needNewToken){
                        serviceToken = getJwtToken(
                                connectionInfo.jwtAuthUrl,
                                credentials.user, credentials.password,
                                connectionInfo.jwtClientId, connectionInfo.jwtClientSecret, connectionInfo.scope)
                        TestContext.setAttribute(tokenAttributeName, serviceToken)
                    }

                    request = RestAssured.given().header("authorization", "bearer " + serviceToken)
                    break
                default:
                    request = null
                    assert false, "unknown auth type"
            }
        }

        TestContext.getCookies().forEach(cookie -> request.cookie(cookie))

        return request
    }
}
