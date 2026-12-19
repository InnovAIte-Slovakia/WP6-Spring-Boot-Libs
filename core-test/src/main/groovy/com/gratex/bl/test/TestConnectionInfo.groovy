package com.gratex.bl.test

// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash

/**
 * This classs contains connection info for single application
 * Used in @{@link com.gratex.bl.test.TestAuth} for creating authentificaed requests
 */
class TestConnectionInfo {
    /**
     * Url which is used as pefix for all http calls
     * usually is equal tohost.name/app-name/svc/
     */
    String baseUrl = ''
    /**
     * Url which is used for form authentification for each http call
     * Enabled by {@link com.gratex.bl.test.TestAuthType#OPEN_ID}
     */
    String openIdAuthUrl = ''
    /**
     * Supplement parameters used in openId cookie retrieval call
     */
    Map<String, String> openIdAuthParams = [:]
    /**
     * Url which is used for form authentification for each http call
     * Enabled by {@link com.gratex.bl.test.TestAuthType#JWT_TOKEN}
     */
    String jwtAuthUrl = ''
    /**
     * Supplement used in jwt token retrieval call
     */
    String jwtClientId = ''
    /**
     * Supplement used in jwt token retrieval call
     */
    String jwtClientSecret = ''

    String scope = ''

    /**
     * Passwords of regular users available in this connection, keyed by login.
     */
    Map<String, String> userPasswords = [:]
    /**
     * Passwords of service users available in this connection, keyed by login.
     */
    Map<String, String> servicePasswords = [:]
}
