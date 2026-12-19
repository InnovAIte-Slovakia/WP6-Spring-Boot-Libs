package com.gratex.bl.test

// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash

import groovy.sql.Sql
import groovy.transform.CompileStatic
import io.restassured.http.Cookie
import io.restassured.response.Response
import org.slf4j.Logger
import org.slf4j.LoggerFactory

import java.util.Arrays
import java.util.concurrent.Callable


/**
 * This is basically a storage which is accesed by various
 * components in this package.
 * Initialization of the context variables is required via {@link TestContext#init}
 */
@CompileStatic
class TestContext {
    private static final String TEST_ENVIRONMENT = "TEST_ENVIRONMENT"
    private static final Logger logger = LoggerFactory.getLogger(TestContext.class)

    private static TestEnvironmentInfo environmentInfo
    /**
     * Global storage which can be used to store various parameters
     * that can be referenced later in another calls.
     */
    private static Map<String,Object> context

    private static Map<String, Map<String, Map>> userInfo

    private static Stack<String> userStack
    private static Stack<String> appStack

    /**
     * Global storage of cookies
     */
    private static Map<String, Set<Cookie>> appCookies

    /**
     * Initializes static context variables with selected environment (defined by system property {@link #TEST_ENVIRONMENT}).
     * The specified environment's info is then acquired from {@link com.gratex.bl.test.TestEnvironmentConfigProvider}'s application map.
     * @param provider
     */
    static void init(TestEnvironmentConfigProvider provider) {
        String environment = System.getenv(TEST_ENVIRONMENT)
        if(!environment) {
            environment = TestConstants.DEFAULT_ENVIRONMENT
            logger.warn("Property '${TEST_ENVIRONMENT}' specifying environment is not set, using environment: '${environment}'")
        }

        environmentInfo = provider.connectInfoConfig().get(environment)
        assert environmentInfo != null, "Selected enviroment is '${environment}', but no environment info is defined"

        context = new HashMap<>()
        userStack = new Stack<>()
        appStack = new Stack<>()
        appCookies = new HashMap<>()
        environmentInfo.appMap.each {app, ignored -> appCookies.put(app, new HashSet<>())  }
//        environmentInfo.appMap.values().first().userPasswords[TestConstants.USER_ANONYMOUS] = ""
    }

    /**
     * Returns regular user passwords for the given application connection,
     * keyed by login.
     *
     * @param app application name from {@link TestEnvironmentInfo#appMap}
     */
    private static Map<String, String> getUserPasswords(String app) {
        TestConnectionInfo info = environmentInfo.appMap.get(app)
        return info != null ? info.userPasswords : new LinkedHashMap<String, String>()
    }

    /**
     * Returns service user passwords for the given application connection,
     * keyed by login.
     *
     * @param app application name from {@link TestEnvironmentInfo#appMap}
     */
    private static Map<String, String> getServicePasswords(String app) {
        TestConnectionInfo info = environmentInfo.appMap.get(app)
        return info != null ? info.servicePasswords : new LinkedHashMap<String, String>()
    }

    static List<String> getUserLogins() {
        return getUserPasswords(getCurrentApp()).keySet() as List
    }

    static TestAuthType getAuthType() {
        return environmentInfo.authType
    }
    static TestConnectionInfo getCurrentAppConnectInfo() {
        return environmentInfo.appMap.get(getCurrentApp())
    }
    static String makePath(String relativePath) {
        if ( !relativePath.startsWith('/'))
            relativePath = '/' + relativePath
        String full = getCurrentAppConnectInfo().baseUrl + relativePath
        // URI.create() rejects characters that are illegal in a URI (e.g. '>' in RQL queries).
        // Use the multi-arg URI constructor which encodes each component individually,
        // preserving structural RQL characters while encoding truly illegal ones.
        int queryStart = full.indexOf('?')
        if (queryStart >= 0) {
            String base  = full.substring(0, queryStart)
            String query = full.substring(queryStart + 1)
            URI baseUri = URI.create(base)
            return new URI(baseUri.scheme, baseUri.authority, baseUri.path, query, null).normalize().toString()
        }
        return URI.create(full).normalize().toString()
    }
    static String makeRelPath(String location) {
        return location.replaceAll('.*/svc/', '')
    }
    static boolean hasAttribute(String name) {
        context.containsKey(name)
    }
    static Object setAttribute(String name, Object attribute) {
        context.put(name, attribute)
    }
    static Object getAttribute(String name) {
        return context.get(name)
    }
    static void removeAttribute(String name) {
        context.remove(name)
    }

    static void setCookie(Cookie cookie) {
        appCookies.get(getCurrentApp()).add(cookie)
    }
    static Set<Cookie> getCookies() {
        return appCookies.get(getCurrentApp())
    }

    /**
     * @return Sql from {@link com.gratex.bl.test.TestEnvironmentInfo}'s {@linkcom.gratex.bl.test.TestJdbcInfo} info
     */
    static Sql getSql() {
        def jdbcInfo = environmentInfo.jdbc
        return Sql.newInstance(jdbcInfo.url, jdbcInfo.user, jdbcInfo.password, jdbcInfo.driver)
    }

    /**
     * Returns current user's credentials, prioritizing service credentials.
     * This function is open for critics...
     * @return
     */
    static TestCredentials getCurrentCredentials() {
        String user = getCurrentUser()
        String app = getCurrentApp()
        def servicePasswords = getServicePasswords(app)
        if(servicePasswords.containsKey(user))
            return new TestCredentials(user, servicePasswords.get(user), true)

        def userPasswords = getUserPasswords(app)
        if(userPasswords.containsKey(user))
            return new TestCredentials(user, userPasswords.get(user), false)


        assert false, "No user or service user with name ${user}"
        return null
    }

    /**
     * Call function within context of an user and an app.
     * Pushes specified user and app on the stack.
     * @param user
     * @param app
     * @param callable
     * @return
     */
    static <V> V withUserAndApp(String user, String app, Callable<V> callable) {
        userStack.push(user)
        appStack.push(app)

        def v = callable.call()

        appStack.pop()
        userStack.pop()

        return v
    }
    /**
     * Return the most recent user pushed by {@link #withUserAndApp}
     * @return
     */
    static String getCurrentUser() {
        assert !userStack.empty(), "No user on stack"
        return userStack.peek()
    }

    /**
     * Returns the app currently pushed on the stack, or the first configured app
     * when no app context is active.
     *
     * @return application name from {@link TestEnvironmentInfo#appMap}
     */
    private static String getDefaultApp() {
        return appStack.isEmpty() ? environmentInfo.appMap.keySet().iterator().next() : appStack.peek()
    }

    static void initUserInfo() {
        initUserInfo(getDefaultApp())
    }

    /**
     * Initializes {@link #userInfo} for the given application connection by
     * querying {@code environment/info} for every user configured for that app.
     * Already initialized apps are skipped.
     *
     * @param app application name from {@link TestEnvironmentInfo#appMap}
     */
    static void initUserInfo(String app) {
        if ( userInfo == null )
            userInfo = [:]

        if ( userInfo.containsKey(app))
            return

        Map<String, Map> appUserInfo = [:]

        for ( user in getUserPasswords(app).keySet()) {
            if ( appUserInfo.containsKey(user))
                continue
            if ( user === TestConstants.USER_ANONYMOUS )
                continue

            withUserAndApp(user,app, () -> {
                Response response = TestHttp.get('environment/info')
                if ( response.statusCode == 200 ) {
                    Map body = response.body().as(Map)
                    appUserInfo.put(user, body)
                } else
                    throw new RuntimeException("unsuccessful environment/info call for user $user with status ${response.statusCode}")
            })
        }
        userInfo.put(app, appUserInfo)
    }

    static List<String> getUsersInRole(String role) {
        String app = getDefaultApp()
        initUserInfo(app)
        List<String> users = []
        for ( user in getUserPasswords(app).keySet()) {
            if ( user === TestConstants.USER_ANONYMOUS )
                continue
            Map info = userInfo.get(app)?.get(user)
            assert info != null
            List<Map> roles = (List<Map> ) ((Map)info.get('userInfo')).get('roles')
            if ( roles != null && roles.find(item-> role.equals(item.get('code'))))
                users.add(user)
        }
        return users
    }

    static String getRandomUserInRole(String role) {
        List<String> users = getUsersInRole(role)
        assert !users.isEmpty()
        return users[ new Random().nextInt(users.size())]
    }

    /**
     * Returns true when the given login is defined in the selected test environment
     * configuration (TestConnectionInfo userPasswords). All helpers that return users
     * must validate against this allow-list so that data coming from the database
     * (refs, approvers, project members, ...) can never introduce users the test
     * environment cannot authenticate or does not know about.
     *
     * Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash
     *
     * @param login login to check
     * @return true when the login is configured in TestConnectionInfo
     */
    static boolean isConfiguredUserLogin(String login) {
        if (login == null || environmentInfo == null) {
            return false
        }
        for (String app : environmentInfo.appMap.keySet()) {
            if (getUserPasswords(app).containsKey(login)) {
                return true
            }
        }
        return false
    }

    /**
     * Filters the given logins to those defined in the selected test environment
     * configuration, logging and dropping unknown users.
     *
     * Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash
     *
     * @param logins logins to filter
     * @return distinct configured logins, preserving input order
     */
    static List<String> configuredUserLogins(Collection<String> logins) {
        List<String> configured = new ArrayList<String>()
        List<String> unknown = new ArrayList<String>()
        if (logins != null) {
            for (Object value : logins) {
                String login = value == null ? null : value.toString()
                if (isConfiguredUserLogin(login)) {
                    if (!configured.contains(login)) {
                        configured.add(login)
                    }
                } else {
                    unknown.add(String.valueOf(value))
                }
            }
        }
        if (!unknown.isEmpty()) {
            logger.warn("Ignoring users not configured in EnvironmentConfig: {}", unknown)
        }
        return configured
    }

    static List<String> getUserCodes(List<String> users) {
        List<String> unknown = users.findAll { String login -> !isConfiguredUserLogin(login) }
        assert unknown.isEmpty(), "Users not defined in EnvironmentConfig: ${unknown}"

        Response response = TestHttp.get("/security/user/?in(login,(${users.join(',')}))&select(code,login)")
        if ( response.statusCode == 200 ) {
            List<Map<String, Object>> body = response.as(List)
            return body.findAll { Map<String, Object> user ->
                        isConfiguredUserLogin(user['login'] as String)
                    }.collect { Map<String, Object> user ->
                        user['code'] as String
                    }
        } else
            throw new RuntimeException("unsuccessful security/user call for users $users with status ${response.statusCode}")
    }

    /**
     * Returns the login names for the given list of user codes.
     * Queries {@code /security/user/} filtering by {@code in(code,(...))} and selecting {@code login}.
     * Only logins defined in the selected test environment configuration are returned;
     * users coming from database data but missing from EnvironmentConfig are dropped and logged.
     * Generated/modified by AI RooCode 3.52.0, used model google/claude-sonnet-4-6
     * Modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash: validate logins against EnvironmentConfig
     *
     * @param codes list of user codes to look up
     * @return list of configured login names corresponding to the provided codes
     */
    static List<String> getUserLoginsFromCodes(List<String> codes) {
        Response response = TestHttp.get("/security/user/?in(code,(${codes.join(',')}))&select(login)")
        if ( response.statusCode == 200 ) {
            List<Map<String, Object>> body = response.as(List)
            List<String> logins = body.collect { def user ->
                user['login'] as String
            }
            return configuredUserLogins(logins)
        } else
            throw new RuntimeException("unsuccessful security/user call for codes $codes with status ${response.statusCode}")
    }

    static List<String> getRandomUsersInRole(String role, int max) {
        List<String> users = getUsersInRole(role)
        assert !users.isEmpty()
        
        int limit = Math.min(max, users.size())
        int count = 1 + new Random().nextInt(limit)
        return users.shuffled().take(count)
    }

    /**
     * Return the most recent user pushed by or {@link #withUserAndApp}
     * @return
     */
    static String getCurrentApp() {
        assert !appStack.empty(), "No app on stack"
        return appStack.peek()
    }

    static List getExportIgnore() {
        return environmentInfo.exportIgnore
    }

    static String getMetadata() {
        return environmentInfo.metadata
    }

    static List<String> getApps() {
        return environmentInfo.appMap.keySet() as List
    }
    /**
     * Returns all user names from list of sources
     * @param sources list of String or List<String>
     * @return set of all users from sources
     */
    static Set<String> allUsers( Object ... sources) {
        Set<String> users = new HashSet<>()
        for ( source in sources ) {
            if ( source instanceof Collection )
                for ( item in source )
                    users.add ( item.toString() )
            else
                users.add( source.toString())
        }
        return users
    }

    /**
     * Returns random user name from list of sources.
     * Only users whose login is defined in the selected test environment configuration
     * (TestConnectionInfo userPasswords) are eligible.
     *
     * @param sources list of String or List<String>
     * @return random configured user
     */
    static String randomUser( Object ... sources) {
        Set<String> users = allUsers(sources)
        List<String> configured = configuredUserLogins(users)
        assert !configured.isEmpty() : "Cannot pick random user - no users configured in EnvironmentConfig from sources: ${Arrays.toString(sources)}"
        return configured[ new Random().nextInt(configured.size())]
    }
}
