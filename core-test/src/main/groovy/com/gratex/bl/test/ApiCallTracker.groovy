package com.gratex.bl.test

import groovy.transform.CompileStatic

/**
 * Tracks API calls made during test execution for debugging purposes.
 * Stores calls in a thread-local list to support multi-threaded test scenarios.
 */
@CompileStatic
class ApiCallTracker {
    /**
     * Represents a single API call with all relevant details.
     */
    static class ApiCall {
        long timestamp
        String method
        String url
        Object body
        Integer statusCode
        String responseBody
        Throwable error
        String user

        ApiCall(long timestamp, String method, String url, Object body, String user = null) {
            this.timestamp = timestamp
            this.method = method
            this.url = url
            this.body = body
            this.statusCode = null
            this.responseBody = null
            this.error = null
            this.user = user
        }

        String toMarkdown() {
            String markdown = "- **${method}** `${url}`"
            if (user != null) {
                markdown += "\n  - User: `${user}`"
            }
            if (body != null) {
                markdown += "\n  - Body: `${body}`"
            }
            if (statusCode != null) {
                markdown += "\n  - Status: `${statusCode}`"
            }
            if (responseBody != null) {
                String truncated = ''
                if (method == "GET")
                    truncated = responseBody.length() > 200 ? responseBody.substring(0, 200) + "..." : responseBody
                else
                    truncated = responseBody
                markdown += "\n  - Response: `${truncated}`"
            }
            if (error != null) {
                markdown += "\n  - Error: `${error.message}`"
            }
            markdown += "\n  - Timestamp: `${new Date(timestamp)}`"
            return markdown
        }
    }

    private static final ThreadLocal<List<ApiCall>> callStack = ThreadLocal.withInitial { -> [] as List<ApiCall> }

    /**
     * Record an API call.
     */
    static void recordCall(String method, String url, Object body = null, String user = null) {
        ApiCall call = new ApiCall(System.currentTimeMillis(), method, url, body, user)
        callStack.get().add(call)
    }

    /**
     * Record the response for the last API call.
     */
    static void recordResponse(Integer statusCode, String responseBody = null) {
        List<ApiCall> calls = callStack.get()
        if (!calls.isEmpty()) {
            ApiCall lastCall = calls.last()
            lastCall.statusCode = statusCode
            lastCall.responseBody = responseBody
        }
    }

    /**
     * Record an error for the last API call.
     */
    static void recordError(Throwable error) {
        List<ApiCall> calls = callStack.get()
        if (!calls.isEmpty()) {
            ApiCall lastCall = calls.last()
            lastCall.error = error
        }
    }

    /**
     * Get all recorded API calls for the current thread.
     */
    static List<ApiCall> getCalls() {
        return new ArrayList<>(callStack.get())
    }

    /**
     * Clear all recorded API calls for the current thread.
     */
    static void clear() {
        callStack.get().clear()
    }

    /**
     * Get all API calls formatted as markdown.
     */
    static String getCallsAsMarkdown() {
        List<ApiCall> calls = getCalls()
        if (calls.isEmpty()) {
            return "No API calls recorded"
        }

        StringBuilder sb = new StringBuilder()
        sb.append("## API Calls Executed (${calls.size()} total)\n\n")
        calls.each { ApiCall call ->
            sb.append(call.toMarkdown()).append('\n')
        }
        return sb.toString()
    }

    /**
     * Get a summary of API calls.
     */
    static String getCallsSummary() {
        List<ApiCall> calls = getCalls()
        if (calls.isEmpty()) {
            return "No API calls recorded"
        }

        Map<String, Integer> methodCounts = [:]
        calls.each { ApiCall call ->
            methodCounts[call.method] = (methodCounts[call.method] ?: 0) + 1
        }

        StringBuilder sb = new StringBuilder()
        sb.append("## API Calls Summary\n\n")
        sb.append("- **Total calls:** ${calls.size()}\n")
        methodCounts.each { String method, Integer count ->
            sb.append("- **${method}:** ${count}\n")
        }
        return sb.toString()
    }
}
