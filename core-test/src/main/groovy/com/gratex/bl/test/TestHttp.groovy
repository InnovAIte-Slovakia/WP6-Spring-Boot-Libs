package com.gratex.bl.test

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.databind.ObjectMapper
import com.google.common.io.Resources
import com.gratex.bl.json.mapper.WebObjectMapper
import groovy.transform.CompileStatic
import io.restassured.http.ContentType
import io.restassured.http.Headers
import io.restassured.response.Response
import io.restassured.specification.RequestSpecification
import org.apache.http.HttpStatus

/**
 * Wrapps HTTP calls with an authentication using {@link com.gratex.bl.test.TestAuth}'s functions.
 * Final url is composed of relative URL and base URL.
 * Uses current user's credentials and current application's {@link TestConnectionInfo}
 * for authentificated requests provided by {@link com.gratex.bl.test.TestContext}.
 */
@CompileStatic
class TestHttp {

    static final org.slf4j.Logger authRetryLogger = org.slf4j.LoggerFactory.getLogger(TestHttp.class)

    /**
     * Executes an HTTP request with a single retry on 401 Unauthorized.
     * On 401, clears cached authentication tokens/cookies for the current user,
     * rebuilds the authenticated request, and retries once. This prevents cascading
     * 401 failures when a cached token expires between the expiry check and the
     * actual request, or when a token is invalidated server-side.
     *
     * @param requestBuilder closure that builds and returns the RequestSpecification
     * @param executor closure that takes a RequestSpecification and returns a Response
     * @param method HTTP method name for logging
     * @param url request URL for logging
     * @return HTTP response
     */
    private static Response executeWithAuthRetry(
            Closure<RequestSpecification> requestBuilder,
            Closure<Response> executor,
            String method,
            String url) {

        RequestSpecification request = requestBuilder.call()
        Response response = executor.call(request)

        if (response.getStatusCode() == HttpStatus.SC_UNAUTHORIZED) {
            authRetryLogger.warn("Received 401 Unauthorized for {} {}, clearing cached auth and retrying once", method, url)
            TestAuth.clearCachedAuth()
            request = requestBuilder.call()
            response = executor.call(request)
        }

        return response
    }

    /**
     * Calls authenticated http post on current application's baseUrl + relUrl
     * @param relUrl
     * @param headers if empty default ContentType.JSON is added
     * @param body can be String(JSON), Map or any other object which in turn will be serialized to JSON
     * @param statusCode expected status code(s) - can be int or List<Integer>
     * @return HTTP response
     */
    static Response post(String relUrl, Headers headers = null, Object body = null, Object statusCode = null) {
        def url = TestContext.makePath(relUrl)

        // Track API call
        ApiCallTracker.recordCall('POST', url, body, TestContext.getCurrentUser())

        Response response = executeWithAuthRetry(
                { ->
                    RequestSpecification request = TestAuth.createAuthenfiticatedRequest()
                    if(headers != null)
                        request.headers(headers)
                    if(body != null)
                        request.contentType(ContentType.JSON).with().body( normalizeMapBody ( body ))
                    return request
                },
                { RequestSpecification req -> req.when().post(url) },
                'POST', url)

        println "PostUrl: ${url}"
        TestCredentials credentials = TestContext.getCurrentCredentials()
        println "User: ${credentials.user}"
        println "PostHeaders: ${headers}"
        println "PostBody: ${body}"
        println "Response:"
        response.prettyPrint()
        
        // Record response
        ApiCallTracker.recordResponse(response.statusCode, response.statusCode in [200, 201] ? response.body().asString() : null)

        if (statusCode != null) {
            assert isStatusCodeMatch(response.getStatusCode(), statusCode)
        }
        
        return response
    }

    /**
     * Calls authenticated http put on current application's baseUrl + relUrl
     * @param relUrl
     * @param headers if empty default ContentType.JSON is added
     * @param body can be String(JSON), Map or any other object which in turn will be serialized to JSON
     * @param statusCode expected status code(s) - can be int or List<Integer>
     * @return HTTP response
     */
    static Response put(String relUrl, Headers headers = null, Object body = null, Object statusCode = null) {
        def url = TestContext.makePath(relUrl)

        // Track API call
        ApiCallTracker.recordCall('PUT', url, body, TestContext.getCurrentUser())

        Response response = executeWithAuthRetry(
                { ->
                    RequestSpecification request = TestAuth.createAuthenfiticatedRequest()
                            .urlEncodingEnabled(false)
                            .accept(ContentType.JSON)
                    if(headers != null)
                        request.headers(headers)
                    if(body != null)
                        request.contentType(ContentType.JSON).with().body( normalizeMapBody ( body ))
                    return request
                },
                { RequestSpecification req -> req.when().put(url) },
                'PUT', url)

        println "PutUrl: ${url}"
        TestCredentials credentials = TestContext.getCurrentCredentials()
        println "User: ${credentials.user}"
        println "PutHeaders: ${headers}"
        println "PutBody: ${body}"
        println "Response:"
        response.prettyPrint()
        
        // Record response
        ApiCallTracker.recordResponse(response.statusCode, response.statusCode in [200, 201] ? response.body().asString() : null)

        if (statusCode != null) {
            assert isStatusCodeMatch(response.getStatusCode(), statusCode)
        }
        
        return response
    }

     /**
      * Calls authenticated http get on current application's baseUrl + relUrl
      * @param relUrl
      * @param headers
      * @param statusCode expected status code(s) - can be int or List<Integer>
      * @return HTTP response
      */
     static Response get(String relUrl, Headers headers = null, Object statusCode = null) {
         String url = TestContext.makePath(relUrl)

         // Track API call
         ApiCallTracker.recordCall('GET', url, null, TestContext.getCurrentUser())

         Response response = executeWithAuthRetry(
                 { ->
                     RequestSpecification request = TestAuth.createAuthenfiticatedRequest()
                             .urlEncodingEnabled(false)
                             .accept(ContentType.JSON)
                     if (headers != null)
                         request.headers(headers)
                     return request
                 },
                 { RequestSpecification req -> req.get(url) },
                 'GET', url)

         println "GetUrl: ${url}"
         TestCredentials credentials = TestContext.getCurrentCredentials()
         println "User: ${credentials.user}"
         println "GetHeaders: ${headers}"
         println "Response:"
         response.prettyPrint()

         // Record response
         ApiCallTracker.recordResponse(response.statusCode, response.statusCode == 200 ? response.body().asString() : null)


         if (statusCode != null) {
             assert isStatusCodeMatch(response.getStatusCode(), statusCode)
         }

         return response
     }

     /**
      * Calls authenticated http get on current application's baseUrl + relUrl
      * accepting JSON.
      * @param relUrl
      * @param headers
      * @param statusCode expected status code(s) - can be int or List<Integer>
      * @return json HTTP response
      */
     static Response getEntity(String location, Object statusCode = 200) {
         assert location
         assert !location.contains("?") : "location can not contain rql query"

         String rel = TestContext.makeRelPath(location)   // z "gko/svc/common/..." spraví "common/..."
         if (!rel.startsWith('/')) rel = '/' + rel        // spraví "/common/..."

         Response response = get(rel)
         assert isStatusCodeMatch(response.statusCode, statusCode)
         return response
     }

     /**
      * Calls authenticated http get on current application's baseUrl + relUrl
      * accepting JSON.
      * @param relUrl
      * @param headers
      * @param statusCode expected status code(s) - can be int or List<Integer>
      * @return Map of entity
      */
     static Map getEntityMap(String location, Object statusCode = 200) {
         // remove context from location TODO better handling of context route
         Response response = getEntity(location, statusCode)
         Object body = response.body().as(Object)

         assert body instanceof Map
         return body as Map
     }

     /**
      * Updates entity by location. Body contains the changes to the original entity stored in database.
      * Calls {@link TestHttp#post} with entity body on location.
      * Sets revisionId on entity's body to indicate update.
      * @param location
      * @param body
      * @param statusCode expected status code(s) - can be int or List<Integer>
      * @return response
      */
     static Response updateEntity(String location, Map body, Object statusCode = 201) {
         if(body._revision == null) {
             List<Integer> expectedCodes = statusCode instanceof List ? [200] + (List<Integer>)statusCode : [200, statusCode as Integer]
             Map entity = getEntityMap(location, expectedCodes)
             if (entity.status == 404) {
                 return get(location)
             }
             Map<String, Object> revision = new HashMap()
             revision.put( '_revision', [ revisionId: ((Map) entity._revision).revisionId ] )
             body << revision
         }
         String[] ignoreFields = new String[] { '_id' }
         ObjectMapper objectMapper = new WebObjectMapper(null, ignoreFields).mapper()
         objectMapper.setSerializationInclusion(JsonInclude.Include.USE_DEFAULTS)
         String updateBody =  objectMapper.writeValueAsString(normalizeMapBody(body))
         String relUrl = TestContext.makeRelPath(location)
         ApiCallTracker.recordCall('UPDATE entity', relUrl, body, TestContext.getCurrentUser())
         Response response = post(relUrl, null, updateBody)
         assert isStatusCodeMatch(response.getStatusCode(), statusCode)
         return response
     }

    /**
     * Calls authenticated http delete on current application's baseUrl + relUrl
     * @param relUrl
     * @param headers
     * @param statusCode expected status code(s) - can be int or List<Integer>
     * @return json
     */
    static Response delete(String relUrl, Headers headers = null, Object statusCode = null) {
        String url = TestContext.makePath(relUrl)

        // Track API call
        ApiCallTracker.recordCall('DELETE', url, null, TestContext.getCurrentUser())

        Response response = executeWithAuthRetry(
                { ->
                    RequestSpecification request = TestAuth.createAuthenfiticatedRequest()
                            .urlEncodingEnabled(false)
                            .accept(ContentType.JSON)
                    if(headers != null)
                        request.headers(headers)
                    return request
                },
                { RequestSpecification req -> req.when().delete(url) },
                'DELETE', url)

        println "DeleteUrl: ${url}"
        TestCredentials credentials = TestContext.getCurrentCredentials()
        println "User: ${credentials.user}"
        println "GetHeaders: ${headers}"
        
        // Record response
        ApiCallTracker.recordResponse(response.statusCode)
        println(response.prettyPrint())

        if (statusCode != null) {
            assert isStatusCodeMatch(response.getStatusCode(), statusCode)
        }

        return response
    }

     /**
      * Calls {@link TestHttp#createEntity} with entity body on location.
      * @param location
      * @param jsonBody
      * @param statusCode expected status code(s) - can be int or List<Integer>
      * @return response
      */
     static Response createEntity(String location, String jsonBody, Object statusCode = 201) {
         String[] ignoreFields = new String[] { '_id' }
         ObjectMapper objectMapper = new WebObjectMapper(null, ignoreFields).mapper()
         Map body = objectMapper.readValue(jsonBody.toString(), Map)
         return createEntity ( location, body , statusCode)
     }

     /**
      * Creates entity on location with values in body
      * Calls {@link TestHttp#post} with entity body on location.
      * Sets revisionId on entity's body to indicate update.
      * @param location
      * @param body
      * @param statusCode expected status code(s) - can be int or List<Integer>
      * @return response
      */
     static Response createEntity(String location, Map body, Object statusCode = 201) {
         Response response = post(location, null, body )
         assert isStatusCodeMatch(response.getStatusCode(), statusCode)
         return response
     }

     /**
      * Calls {@link TestHttp#updateEntity} with entity body on location.
      * Sets revisionId on entity's body to indicate update.
      * @param location
      * @param jsonBody
      * @param statusCode expected status code(s) - can be int or List<Integer>
      * @return response
      */
     static Response updateEntity(String location, String jsonBody, Object statusCode = 201) {
         String[] ignoreFields = new String[] { '_id' }
         ObjectMapper objectMapper = new WebObjectMapper(null, ignoreFields).mapper()
         Map body = objectMapper.readValue(jsonBody.toString(), Map)

         ApiCallTracker.recordCall('POST udpate entity', location, body, TestContext.getCurrentUser())

         updateEntity(location, body, statusCode)
     }

     /**
      * Calls {@link TestHttp#updateEntity} with entity body on location.
      * Sets revisionId on entity's body to indicate update.
      * @param location
      * @param jsonBody
      * @param statusCode expected status code(s) - can be int or List<Integer>
      * @return response
      */
     static Response updateWorkflowEntity(String location, String action, String jsonBody, Object statusCode = 201) {
         String[] ignoreFields = new String[] { '_id' }
         ObjectMapper objectMapper = new WebObjectMapper(null, ignoreFields).mapper()
         Map body = objectMapper.readValue(jsonBody, Map)

         ApiCallTracker.recordCall('POST update workflow entity', location, body, TestContext.getCurrentUser())

         return updateWorkflowEntity(location, action, body, statusCode)
     }

    static enum MultiOperation {
        create, update, delete
    }
    static class MultiUpdateOp {
        MultiOperation op
        String id
        String json
        Map data
        String action
    }
    /**
     * Calls {@link TestHttp#updateEntity} with entity body on location.
     * Sets revisionId on entity's body to indicate update.
     * @param location
     * @param jsonBody
     * @param statusCode expected status code(s) - can be int or List<Integer>
     * @return response
     */
    static Response multiUpdateEntity(String location, List<MultiUpdateOp> items, Object statusCode = 200) {
        String[] ignoreFields = new String[] { '_id' }
        ObjectMapper objectMapper = new WebObjectMapper(null, ignoreFields).mapper()
        List bodyItems = items.collect( item -> {

          Map result = [
                op : item.op.toString()
          ]
            if ( item.json)
                result.data = objectMapper.readValue(item.json, Map)
            if ( item.data != null)
                result.data = item.data
            if ( item.id)
                result.id =item.id
            if ( item.action)
                result.action =item.action

            if ( item.op == MultiOperation.update) {
                Map data = result.data as Map
                if (data == null || data._revision == null) {
                    Map entity = getEntityMap("${location}${item.id}")
                    if (entity.status != 404) {
                        if (data == null) {
                            data = new LinkedHashMap()
                        }
                        data._revision = [ revisionId: ((Map) entity._revision).revisionId ]
                        result.data = data
                    }
                }
            }

         return result
        })

        ApiCallTracker.recordCall('POST multi udpate', location, bodyItems, TestContext.getCurrentUser())

        objectMapper.setSerializationInclusion(JsonInclude.Include.USE_DEFAULTS)
        String updateBody =  objectMapper.writeValueAsString(normalizeMapBody(bodyItems))
        String relUrl = TestContext.makeRelPath(location + '/multi')
        Response response = post(relUrl, null, updateBody)
        assert isStatusCodeMatch(response.getStatusCode(), statusCode)
        return response

    }

    static Response updateWorkflowEntity(String location, String action, Map body, Object statusCode = 201) {
          if(body._revision == null) {
              List<Integer> expectedCodes = statusCode instanceof List ? [200] + (List<Integer>)statusCode : [200, statusCode as Integer]
              Map entity = getEntityMap(location, expectedCodes)
             if (entity.status == 404) {
                 return get(location)
             }
             Map<String, Object> revision = new HashMap()
             revision.put( '_revision', [ revisionId: ((Map) entity._revision).revisionId ] )
             body << revision
         }
         String[] ignoreFields = new String[] { '_id' }
         ObjectMapper objectMapper = new WebObjectMapper(null, ignoreFields).mapper()
         objectMapper.setSerializationInclusion(JsonInclude.Include.USE_DEFAULTS)
         String updateBody =  objectMapper.writeValueAsString(normalizeMapBody(body))
         String relUrl = "${TestContext.makeRelPath(location)}/action/${action}"
         ApiCallTracker.recordCall('POST update workflow entity', relUrl, updateBody, TestContext.getCurrentUser())
         Response response = post(relUrl, null, updateBody)
         assert isStatusCodeMatch(response.getStatusCode(), statusCode)
         return response
     }

    /**
     * Wraps {@link TestHttp#get} and appends rql as parameter in url
     * @param relUrl
     * @param rql
     * @param statusCode expected status code(s) - can be int or List<Integer>
     * @return json
     */
    static List<Map<String, Object>> getRql(String relUrl, String rql, Object statusCode = HttpStatus.SC_OK) {
        String url = rql?"${relUrl}?${rql}":relUrl
        Response response = get(url, null, statusCode)

        return response.as(List<Map<String, Object>>)
    }

    /**
     * Wraps {@link TestHttp#get} and appends rql as parameter in url
     * @param relUrl
     * @param rql
     * @param statusCode expected status code(s) - can be int or List<Integer>
     * @return json
     */
    static Long getRqlCount(String relUrl, String rql, Object statusCode = HttpStatus.SC_OK) {
        String url = rql?"${relUrl}?${rql}":relUrl
        Response response = get(url, null, statusCode)

        return response.as(Long)
    }

    /**
     * Wraps {@link TestHttp#get} and appends rql as parameter in url
     * @param relUrl
     * @param rql
     * @param statusCode expected status code(s) - can be int or List<Integer>
     * @return json
     */
    static Map<String, Object> getRqlFirst(String relUrl, String rql, Object statusCode = HttpStatus.SC_OK) {
        String url = rql?"${relUrl}?${rql}":relUrl
        Response response = get(url, null, statusCode)

        return response.as(Map<String, Object>)
    }

    /**
     * Generic http post of uploading dms at specified location
     * @param resourcePath
     * @param dmsLocation
     * @param statusCode expected status code(s) - can be int or List<Integer>
     * @return dmsId of the uploaded document
     */
    static private String uploadDmsAtLocation(String resourcePath, String dmsLocation, Object statusCode = HttpStatus.SC_OK) {
        File file = new File( Resources.getResource("$resourcePath").getFile() )

        def url = TestContext.makePath(dmsLocation)
        Response response = executeWithAuthRetry(
                { ->
                    TestAuth.createAuthenfiticatedRequest()
                            .multiPart(file)
                            .accept(ContentType.JSON)
                },
                { RequestSpecification req -> req.when().post(url) },
                'POST', url)


        println "UploadDmsUrl: ${url}"
        assert isStatusCodeMatch(response.getStatusCode(), statusCode)

        String dmsId = response.getBody().as(Map).dmsId
        return dmsId
    }

    /**
     * Post of binary document, request is authenticated
     * @param resourcePath
     * @return dmsId of the uploaded document
     */
    static String postDms(String resourcePath) {
        return uploadDmsAtLocation(resourcePath, "/dms/document")
    }

    /**
     * Post of public document, request is NOT authenticated
     * @param resourcePath
     * @return dmsId of the uploaded document
     */
    static String postPublicDms(String resourcePath) {
        return uploadDmsAtLocation(resourcePath, "/public/dms/document")
    }

    /**
     *
     * @param response
     * @return value of header location that contains relative path to created/updated entity
     */
    static String location(Response response) {
        String location = response.getHeader("Location")
        if ( location == null)
            return null
        return location.replaceAll('.*/svc/', '/')
    }

    /**
     * Parses the entity id which is the string after the last '/'
     * @param location
     * @return entity id from location string
     */
    static String id(String location) {
        var list = location.split("/")
        return list[list.length - 1]
    }

    /**
     *
     * @param response
     * @return entity id from response that contains location header
     */
    static String id(Response response) {
        return id( location(response) )
    }

    /**
     * Helper method to check if actual status code matches expected status code(s)
     * @param actualStatusCode the actual HTTP response status code
     * @param expectedStatusCode expected status code(s) - can be int or List<Integer>
     * @return true if actual status code matches expected
     */
    static boolean isStatusCodeMatch(int actualStatusCode, Object expectedStatusCode) {
        if (expectedStatusCode instanceof Collection) {
            return actualStatusCode in expectedStatusCode
        }
        return actualStatusCode == (expectedStatusCode as int)
    }

    /**
     * Internal method, normalizes values in payload to prevent serialization issues, for groovy it converts all GString values to String
     * @param body
     * @return
     */
     static Object normalizeMapBody(Object body) {
         if (body instanceof Map) {
             Map result = new LinkedHashMap()
             Map m = (Map) body
             m.each (  (k, v) -> {
                 def nk = k
                 result[nk] = normalizeMapBody(v)
             })
             return result
         }
         if (body instanceof GString)
             return body.toString()
         if (body instanceof Collection) { // handle sets, etc.
             Collection c = (Collection) body
             return c.collect ( e -> normalizeMapBody(e) )
         }
         return body
     }
}
