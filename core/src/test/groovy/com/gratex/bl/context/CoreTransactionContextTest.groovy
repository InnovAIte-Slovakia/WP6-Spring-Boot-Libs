// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.context

import com.gratex.bl.application.ApplicationEnvironment
import com.gratex.bl.application.ApplicationEnvironmentTestSupport
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.exception.FrameworkException
import com.gratex.bl.exception.code.ApplicationExceptions
import com.gratex.bl.interfaces.cache.EnumCacheService
import com.gratex.bl.interfaces.cache.TypedEnumCache
import com.gratex.bl.interfaces.cron.Lock
import com.gratex.bl.interfaces.cron.LockManager
import com.gratex.bl.interfaces.http.HttpContext
import com.gratex.bl.interfaces.persistence.BulkOptions
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.security.LoginCode
import com.gratex.bl.interfaces.security.UserInfoRepository
import com.gratex.bl.log.MdcLog
import com.gratex.bl.manager.CoreEntityManager
import com.gratex.bl.object.MapExt
import com.gratex.bl.security.CoreAuthSuccessListener
import com.gratex.bl.security.CoreUserDetails
import groovy.transform.CompileStatic
import io.opentelemetry.api.trace.Span
import io.opentelemetry.api.trace.SpanBuilder
import io.opentelemetry.api.trace.StatusCode
import io.opentelemetry.context.Scope
import jakarta.servlet.http.Cookie
import jakarta.servlet.http.HttpServletRequest
import org.bson.types.ObjectId
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.slf4j.MDC
import org.springframework.context.ApplicationContext
import org.springframework.security.authentication.AnonymousAuthenticationToken
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.Authentication
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken

import java.lang.reflect.Field
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.util.concurrent.Callable
import java.util.concurrent.TimeUnit
import java.util.function.Function

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertNotNull
import static org.junit.jupiter.api.Assertions.assertNull
import static org.junit.jupiter.api.Assertions.assertSame
import static org.junit.jupiter.api.Assertions.assertThrows
import static org.junit.jupiter.api.Assertions.assertTrue
import static org.mockito.ArgumentMatchers.any
import static org.mockito.ArgumentMatchers.anyLong
import static org.mockito.ArgumentMatchers.anyString
import static org.mockito.ArgumentMatchers.eq
import static org.mockito.Mockito.mock
import static org.mockito.Mockito.never
import static org.mockito.Mockito.times
import static org.mockito.Mockito.verify
import static org.mockito.Mockito.when

/**
 * Behavior-pinning tests for {@link CoreTransactionContext}: warnings, scopes and managers, caller
 * name, stale-update checks, cleanup, user/tenant/locale resolution, distributed locks, closeables,
 * business context, tracing and the local-time helpers.
 *
 * QUIRK-marked tests record non-obvious but established behavior; they are not bug claims and
 * change only with a deliberate production change.
 *
 * Organized in member order. The test subclass at the bottom exposes protected state so internal
 * branches that are part of the contract can be observed; fields behind lazily-resolving getters
 * are read through reflection so observing them does not trigger the very resolution under test.
 * The HTTP request is stubbed through the public {@code httpContext}/{@code checkedHttpContext}
 * cache knobs.
 */
@CompileStatic
class CoreTransactionContextTest {

    private static final ZoneId UTC = ZoneId.of('UTC')

    @BeforeEach
    void resetSecurityAndMdc() {
        SecurityContextHolder.clearContext()
        MdcLog.clear()
    }

    @AfterEach
    void restoreStatics() {
        SecurityContextHolder.clearContext()
        MdcLog.clear()
        ApplicationEnvironmentTestSupport.setDateTimePrecision(0)
        ApplicationEnvironmentTestSupport.setDefaultLanguage(null)
        ApplicationEnvironmentTestSupport.setDefaultLocale(null)
        ApplicationEnvironmentTestSupport.setDefaultTimeZone(null)
        ApplicationEnvironmentTestSupport.setAllowedLanguageIds(null)
    }

    // =====================================================================
    // warning / getWarnings
    // =====================================================================

    @Test
    void warningWithoutHintsAddsAnEntryWithAGeneratedIdAndNullHints() {
        TestContext tctx = new TestContext()

        tctx.warning('first')

        List<Map> warnings = tctx.getWarnings()
        assertEquals(1, warnings.size())
        Map warning = warnings[0]
        assertEquals('first', warning.message)
        assertNull(warning.hints)
        assertTrue(warning.id instanceof ObjectId)
    }

    @Test
    void warningWithHintsKeepsTheHintsAndAccumulatesEntries() {
        TestContext tctx = new TestContext()

        tctx.warning('first', [code: 'A'])
        tctx.warning('second', null)

        List<Map> warnings = tctx.getWarnings()
        assertEquals(2, warnings.size())
        assertEquals([code: 'A'], warnings[0].hints)
        assertEquals('second', warnings[1].message)
    }

    @Test
    void getWarningsIsNullBeforeAnyWarning() {
        assertNull(new TestContext().getWarnings())
    }

    // =====================================================================
    // isTransactionScope
    // =====================================================================

    @Test
    void isTransactionScopeReadsTheLastManager() {
        TestContext tctx = new TestContext()
        CoreEntityManager manager = mock(CoreEntityManager)
        when(manager.isTransactionScope()).thenReturn(true)
        tctx.managers = [manager]

        assertTrue(tctx.isTransactionScope())
    }

    // =====================================================================
    // init / renewTransactionTime / utcNow
    // =====================================================================

    @Test
    void initInitializesTimeWarningsManagerAndCaller() {
        TestContext tctx = new TestContext()

        tctx.init()

        assertNotNull(tctx.transactionTime)
        assertEquals([], tctx.getWarnings())
        assertEquals(1, tctx.managers.size())
        assertSame(tctx, tctx.managers[0].transactionContext)
        assertEquals('Batch#Unknown', tctx.callerName)
        assertNull(tctx.tenant)
    }

    @Test
    void renewTransactionTimeTruncatesToMillisecondsAtPrecisionThree() {
        ApplicationEnvironmentTestSupport.setDateTimePrecision(3)
        TestContext tctx = new TestContext()
        tctx.transactionDate = LocalDate.of(2000, 1, 1)

        tctx.renewTransactionTime()

        assertEquals(0, tctx.transactionTime.nano % 1_000_000)
        assertNull(tctx.getTransactionDateRaw())
    }

    @Test
    void renewTransactionTimeTruncatesToMicrosecondsAtPrecisionSix() {
        ApplicationEnvironmentTestSupport.setDateTimePrecision(6)
        TestContext tctx = new TestContext()

        tctx.renewTransactionTime()

        assertEquals(0, tctx.transactionTime.nano % 1_000)
    }

    @Test
    void utcNowHonorsTheConfiguredDateTimePrecision() {
        ApplicationEnvironmentTestSupport.setDateTimePrecision(3)
        TestContext tctx = new TestContext()
        LocalDateTime before = LocalDateTime.now(UTC).minusSeconds(1)

        LocalDateTime now = tctx.utcNow()

        LocalDateTime after = LocalDateTime.now(UTC).plusSeconds(1)
        assertEquals(0, now.nano % 1_000_000)
        assertFalse(now.isBefore(before))
        assertFalse(now.isAfter(after))
    }

    @Test
    void utcNowTruncatesToMicrosecondsAtPrecisionSix() {
        ApplicationEnvironmentTestSupport.setDateTimePrecision(6)
        TestContext tctx = new TestContext()
        LocalDateTime before = LocalDateTime.now(UTC).minusSeconds(1)

        LocalDateTime now = tctx.utcNow()

        LocalDateTime after = LocalDateTime.now(UTC).plusSeconds(1)
        assertEquals(0, now.nano % 1_000)
        assertFalse(now.isBefore(before))
        assertFalse(now.isAfter(after))
    }

    // =====================================================================
    // checkStaleUpdate
    // =====================================================================

    @Test
    void checkStaleUpdateWithoutAnyRevisionDoesNothing() {
        TestContext tctx = new TestContext()
        ObjectId revisionId = new ObjectId()
        MapExt entity = entityWithRevision(revisionId, null)

        tctx.checkStaleUpdate('E1', entity, [:], true)
    }

    @Test
    void checkStaleUpdatePassesWhenTheRevisionMatches() {
        TestContext tctx = new TestContext()
        ObjectId revisionId = new ObjectId()

        tctx.checkStaleUpdate('E1', entityWithRevision(revisionId, null), [_revision: [revisionId: revisionId]] as Map, true)
    }

    @Test
    void checkStaleUpdateThrowsWhenTheRevisionDiffers() {
        TestContext tctx = new TestContext()
        ObjectId current = new ObjectId()
        ObjectId stale = new ObjectId()

        FrameworkException ex = assertThrows(FrameworkException) {
            tctx.checkStaleUpdate('E1', entityWithRevision(current, null), [_revision: [revisionId: stale]] as Map, true)
        }

        assertEquals(ApplicationExceptions.STALE_CHECK_ERROR.code, ex.code)
        assertEquals('E1', ex.hints.entityId)
        assertEquals(stale, ex.hints.revisionId)
    }

    @Test
    void checkStaleUpdatePassesWhenTheWorkspaceRevisionMatches() {
        TestContext tctx = new TestContext()
        ObjectId current = new ObjectId()
        ObjectId stale = new ObjectId()
        ObjectId wsRevision = new ObjectId()
        useHttpContext(tctx, httpContext(null, null, [:]))

        tctx.checkStaleUpdate('E1', entityWithRevision(current, wsRevision),
                [_revision: [revisionId: stale, wsRevisionId: wsRevision]] as Map, true)
    }

    @Test
    void checkStaleUpdateUsesTheRevisionIdRequestHeader() {
        TestContext tctx = new TestContext()
        ObjectId current = new ObjectId()
        ObjectId stale = new ObjectId()
        useHttpContext(tctx, httpContext(CoreTransactionContext.xRevisionId, stale.toHexString(), [:]))

        assertThrows(FrameworkException) {
            tctx.checkStaleUpdate('E1', entityWithRevision(current, null), [:], true)
        }
    }

    @Test
    void checkStaleUpdateFallsBackToTheRequestParameter() {
        TestContext tctx = new TestContext()
        ObjectId current = new ObjectId()
        ObjectId stale = new ObjectId()
        useHttpContext(tctx, httpContext(null, null, [(CoreTransactionContext.xRevisionId): stale.toHexString()]))

        assertThrows(FrameworkException) {
            tctx.checkStaleUpdate('E1', entityWithRevision(current, null), [:], true)
        }
    }

    @Test
    void checkStaleUpdateIgnoresTheHeaderWhenNotThePrimaryController() {
        TestContext tctx = new TestContext()
        ObjectId current = new ObjectId()
        useHttpContext(tctx, httpContext(CoreTransactionContext.xRevisionId, new ObjectId().toHexString(), [:]))

        tctx.checkStaleUpdate('E1', entityWithRevision(current, null), [:], false)
    }

    @Test
    void checkStaleUpdateThrowsForAMalformedRevisionIdHeader() {
        TestContext tctx = new TestContext()
        useHttpContext(tctx, httpContext(CoreTransactionContext.xRevisionId, 'not-an-object-id', [:]))

        FrameworkException ex = assertThrows(FrameworkException) {
            tctx.checkStaleUpdate('E1', entityWithRevision(new ObjectId(), null), [:], true)
        }

        assertEquals(ApplicationExceptions.BAD_FORMAT_REVISIONID.code, ex.code)
        assertTrue(ex.cause instanceof IllegalArgumentException)
    }

    // =====================================================================
    // clear / destroy
    // =====================================================================

    @Test
    void clearUnlocksDistributedLocksAndDropsTheMap() {
        TestContext tctx = new TestContext()
        Lock lockA = mock(Lock)
        Lock lockB = mock(Lock)
        tctx.distributedLocks = [a: lockA, b: lockB]

        tctx.clear()

        verify(lockA).unlock()
        verify(lockB).unlock()
        assertNull(tctx.distributedLocks)
    }

    @Test
    void clearClosesAutoCloseablesAndEmptiesTheMap() {
        TestContext tctx = new TestContext()
        RecordingCloseable closeable = new RecordingCloseable()
        tctx.autoCloseables = [item: closeable] as Map<String, AutoCloseable>

        tctx.clear()

        assertTrue(closeable.closed)
        assertTrue(tctx.autoCloseables.isEmpty())
    }

    @Test
    void clearEmptiesWarningsAndPermissionResults() {
        TestContext tctx = new TestContext()
        tctx.warning('first')
        tctx.putPermissionResult('p', true)

        tctx.clear()

        assertTrue(tctx.getWarnings().isEmpty())
        assertNull(tctx.getPermissionResult('p'))
    }

    @Test
    void destroyDelegatesToClear() {
        TestContext tctx = new TestContext()
        RecordingCloseable closeable = new RecordingCloseable()
        tctx.autoCloseables = [item: closeable] as Map<String, AutoCloseable>

        tctx.destroy()

        assertTrue(closeable.closed)
    }

    @Test
    void destroyWrapsAClearFailureInAnException() {
        TestContext tctx = new TestContext()
        tctx.warnings = new ExplodingList()

        Exception ex = assertThrows(Exception) { tctx.destroy() }

        assertEquals('boom', ex.message)
        assertTrue(ex.cause instanceof RuntimeException)
    }

    // =====================================================================
    // getCallerName
    // =====================================================================

    @Test
    void getCallerNameReturnsBatchUnknownWithoutAnHttpContext() {
        TestContext tctx = new TestContext()

        assertEquals('Batch#Unknown', tctx.getCallerName())
    }

    @Test
    void getCallerNameBuildsMethodAndRelativeUrlAndCachesIt() {
        TestContext tctx = new TestContext()
        HttpServletRequest request = mock(HttpServletRequest)
        when(request.getMethod()).thenReturn('GET')
        when(request.getRequestURI()).thenReturn('/app/rest/entity')
        when(request.getContextPath()).thenReturn('/app')
        useHttpContext(tctx, httpContext(request))

        assertEquals('get#/rest/entity', tctx.getCallerName())
        when(request.getMethod()).thenReturn('POST')
        assertEquals('get#/rest/entity', tctx.getCallerName())
    }

    // =====================================================================
    // getWarnings already covered above
    // =====================================================================

    // =====================================================================
    // getEntityManager / nested / pushScope / popScope
    // =====================================================================

    @Test
    void getEntityManagerReturnsTheLastManager() {
        TestContext tctx = new TestContext()
        CoreEntityManager first = mock(CoreEntityManager)
        CoreEntityManager last = mock(CoreEntityManager)
        tctx.managers = [first, last]

        assertSame(last, tctx.getEntityManager())
    }

    @Test
    void nestedPushesANewManagerAndPopsItAfterwards() {
        TestContext tctx = new TestContext()
        tctx.managers = [mock(CoreEntityManager)]

        String result = tctx.nested({ ->
            assertEquals(2, tctx.managers.size())
            'value'
        } as Callable<String>)

        assertEquals('value', result)
        assertEquals(1, tctx.managers.size())
    }

    @Test
    void nestedPopsTheManagerWhenTheClosureThrows() {
        TestContext tctx = new TestContext()
        tctx.managers = [mock(CoreEntityManager)]

        assertThrows(IllegalStateException) {
            tctx.nested({ -> throw new IllegalStateException('failure') } as Callable)
        }
        assertEquals(1, tctx.managers.size())
    }

    // =====================================================================
    // bulk / withTransaction / withScope
    // =====================================================================

    @Test
    void bulkSetsBulkInsertModeAndDelegatesToTheEntityManager() {
        TestContext tctx = new TestContext()
        CoreEntityManager manager = mock(CoreEntityManager)
        tctx.managers = [manager]
        BulkOptions options = new BulkOptions().bulkInsertMode(true)
        when(manager.bulk(any(BulkOptions) as BulkOptions, any(Callable))).thenReturn('result')

        String result = tctx.bulk(options, { -> 'closure' } as Callable<String>)

        assertEquals('result', result)
        assertTrue(tctx.bulkInsertMode)
        verify(manager).bulk(eq(options), any(Callable))
    }

    @Test
    void withTransactionDelegatesToTheEntityManager() {
        TestContext tctx = new TestContext()
        CoreEntityManager manager = mock(CoreEntityManager)
        tctx.managers = [manager]
        Callable closure = { -> 'result' } as Callable
        when(manager.withTransaction(false, closure)).thenReturn('result')

        assertEquals('result', tctx.withTransaction(closure))
        verify(manager).withTransaction(false, closure)
    }

    @Test
    void withScopeDelegatesToTheEntityManager() {
        TestContext tctx = new TestContext()
        CoreEntityManager manager = mock(CoreEntityManager)
        tctx.managers = [manager]
        Function closure = { session -> 'result' }
        when(manager.withScope(1, closure)).thenReturn('result')

        assertEquals('result', tctx.withScope(1, closure))
        verify(manager).withScope(1, closure)
    }

    // =====================================================================
    // getHttpContext
    // =====================================================================

    @Test
    void getHttpContextIsNullOutsideARequestScope() {
        assertNull(new TestContext().getHttpContext())
    }

    // =====================================================================
    // getTransactionTime / getTransactionDate
    // =====================================================================

    @Test
    void getTransactionTimeReturnsTheStoredValue() {
        TestContext tctx = new TestContext()
        LocalDateTime value = LocalDateTime.of(2024, 1, 15, 10, 0)
        tctx.transactionTime = value

        assertEquals(value, tctx.getTransactionTime())
    }

    @Test
    void getTransactionDateReturnsTheStoredValue() {
        TestContext tctx = new TestContext()
        LocalDate value = LocalDate.of(2024, 1, 15)
        tctx.transactionDate = value

        assertEquals(value, tctx.getTransactionDate())
    }

    @Test
    void getTransactionDateComputesAndCachesTheDateInTheTransactionTimeZone() {
        TestContext tctx = new TestContext()
        tctx.timeZone = UTC
        LocalDate before = LocalDate.now(UTC)

        LocalDate date = tctx.getTransactionDate()

        LocalDate after = LocalDate.now(UTC)
        assertFalse(date.isBefore(before))
        assertFalse(date.isAfter(after))
        assertSame(date, tctx.getTransactionDate())
    }

    // =====================================================================
    // releaseCurrentUserInfo / getCurrentUserInfo
    // =====================================================================

    @Test
    void getCurrentUserInfoReturnsTheCachedNonEmptyInfoWithoutTouchingTheContext() {
        TestContext tctx = new TestContext()
        MapExt info = userInfo([login: 'cached'])
        tctx.currentUserInfo = info

        assertSame(info, tctx.getCurrentUserInfo())
    }

    @Test
    void getCurrentUserInfoReturnsNullWhenThereIsNoUser() {
        TestContext tctx = new TestContext()

        assertNull(tctx.getCurrentUserInfo())
    }

    @Test
    void getCurrentUserInfoPrefersTheServiceUserAndFillsTheLogin() {
        TestContext tctx = new TestContext()
        MapExt serviceUser = userInfo([login: 'svc-login'])
        UserInfoRepository repository = mock(UserInfoRepository)
        when(repository.getServiceUsers()).thenReturn(['service-code': serviceUser])
        when(repository.login(serviceUser)).thenReturn('svc-login')
        tctx.applicationContext = applicationContextWith(repository)
        tctx.setUserDirect('service-code')

        assertSame(serviceUser, tctx.getCurrentUserInfo())
        assertEquals('svc-login', tctx.currentLogin)
        verify(repository, never()).getByEntityId(any())
    }

    @Test
    void getCurrentUserInfoFallsBackToTheRepositoryLookup() {
        TestContext tctx = new TestContext()
        MapExt info = userInfo([login: 'login-1'])
        UserInfoRepository repository = mock(UserInfoRepository)
        when(repository.getServiceUsers()).thenReturn(null)
        when(repository.getByEntityId('user-1')).thenReturn(info)
        when(repository.login(info)).thenReturn('login-1')
        tctx.applicationContext = applicationContextWith(repository)
        tctx.setUserDirect('user-1')

        assertSame(info, tctx.getCurrentUserInfo())
        assertEquals('login-1', tctx.currentLogin)
    }

    @Test
    void getCurrentUserInfoReturnsNullWhenTheRepositoryCannotResolveTheUser() {
        TestContext tctx = new TestContext()
        UserInfoRepository repository = mock(UserInfoRepository)
        when(repository.getServiceUsers()).thenReturn(null)
        when(repository.getByEntityId('user-1')).thenReturn(null)
        tctx.applicationContext = applicationContextWith(repository)
        tctx.setUserDirect('user-1')

        assertNull(tctx.getCurrentUserInfo())
    }

    @Test
    void releaseCurrentUserInfoDropsTheCachedInfoAndTenantAuthorization() {
        TestContext tctx = new TestContext()
        tctx.tenant = 't1'
        tctx.currentUserInfo = userInfo([tenants: ['t1']])
        assertEquals('t1', tctx.getTenant())
        assertTrue(tctx.tenantAuthorized)

        tctx.releaseCurrentUserInfo()

        assertNull(tctx.currentUserInfo)
        assertFalse(tctx.tenantAuthorized)
    }

    // =====================================================================
    // getLanguage / getLocale / getTenant / getTimeZone
    // =====================================================================

    @Test
    void getLanguageNormalizesASupportedUnderscoreLanguageId() {
        ApplicationEnvironmentTestSupport.setAllowedLanguageIds(['en', 'sk-SK'])
        ApplicationEnvironmentTestSupport.setDefaultLanguage(Locale.forLanguageTag('en'))
        TestContext tctx = new TestContext()
        useHttpContext(tctx, httpContext((HttpServletRequest) requestWithHeader('X-Language', 'sk_SK')))

        Locale language = tctx.getLanguage()

        assertEquals('sk', language.language)
        assertEquals('SK', language.country)
    }

    @Test
    void getLanguageFallsBackToTheDefaultForAnUnsupportedLanguage() {
        ApplicationEnvironmentTestSupport.setAllowedLanguageIds(['en'])
        ApplicationEnvironmentTestSupport.setDefaultLanguage(Locale.forLanguageTag('en'))
        TestContext tctx = new TestContext()
        useHttpContext(tctx, httpContext((HttpServletRequest) requestWithHeader('X-Language', 'de')))

        assertEquals(Locale.forLanguageTag('en'), tctx.getLanguage())
    }

    @Test
    void getLanguageFallsBackToTheUserInfoLanguage() {
        ApplicationEnvironmentTestSupport.setAllowedLanguageIds(['en'])
        ApplicationEnvironmentTestSupport.setDefaultLanguage(Locale.forLanguageTag('en'))
        TestContext tctx = new TestContext()
        tctx.currentUserInfo = userInfo([language: 'de'])

        assertEquals(Locale.forLanguageTag('de'), tctx.getLanguage())
    }

    @Test
    void getLanguageReadsTheValueFromTheCookieWhenTheHeaderIsAbsent() {
        ApplicationEnvironmentTestSupport.setAllowedLanguageIds(['en', 'sk-SK'])
        ApplicationEnvironmentTestSupport.setDefaultLanguage(Locale.forLanguageTag('en'))
        TestContext tctx = new TestContext()
        HttpServletRequest request = mock(HttpServletRequest)
        when(request.getHeader('X-Language')).thenReturn((String) null)
        when(request.getCookies()).thenReturn([new Cookie('language', 'sk-SK')] as Cookie[])
        useHttpContext(tctx, httpContext(request))

        assertEquals(Locale.forLanguageTag('sk-SK'), tctx.getLanguage())
    }

    @Test
    void getLanguageCachesTheFirstResult() {
        ApplicationEnvironmentTestSupport.setAllowedLanguageIds(['en', 'sk-SK'])
        ApplicationEnvironmentTestSupport.setDefaultLanguage(Locale.forLanguageTag('en'))
        TestContext tctx = new TestContext()
        useHttpContext(tctx, httpContext((HttpServletRequest) requestWithHeader('X-Language', 'sk-SK')))

        Locale first = tctx.getLanguage()
        useHttpContext(tctx, httpContext((HttpServletRequest) requestWithHeader('X-Language', 'en')))

        assertSame(first, tctx.getLanguage())
    }

    @Test
    void getLocaleUsesTheLocaleHeader() {
        TestContext tctx = new TestContext()
        useHttpContext(tctx, httpContext((HttpServletRequest) requestWithHeader('X-Locale', 'cs-CZ')))

        assertEquals(Locale.forLanguageTag('cs-CZ'), tctx.getLocale())
    }

    @Test
    void getLocaleNormalizesAnUnderscoreHeader() {
        TestContext tctx = new TestContext()
        useHttpContext(tctx, httpContext((HttpServletRequest) requestWithHeader('X-Locale', 'cs_CZ')))

        assertEquals(Locale.forLanguageTag('cs-CZ'), tctx.getLocale())
    }

    @Test
    void getLocaleFallsBackToTheUserInfoLocaleForAnEmptyHeader() {
        TestContext tctx = new TestContext()
        tctx.currentUserInfo = userInfo([locale: 'de-AT'])
        useHttpContext(tctx, httpContext((HttpServletRequest) requestWithHeader('X-Locale', '')))

        assertEquals(Locale.forLanguageTag('de-AT'), tctx.getLocale())
    }

    @Test
    void getLocaleFallsBackToTheUserInfoLocaleThenTheDefault() {
        ApplicationEnvironmentTestSupport.setDefaultLocale(Locale.forLanguageTag('en'))
        TestContext tctx = new TestContext()
        tctx.currentUserInfo = userInfo([locale: 'de-AT'])

        assertEquals(Locale.forLanguageTag('de-AT'), tctx.getLocale())
    }

    @Test
    void getLocaleFallsBackToTheConfiguredDefault() {
        ApplicationEnvironmentTestSupport.setDefaultLocale(Locale.forLanguageTag('en'))
        TestContext tctx = new TestContext()

        assertEquals(Locale.forLanguageTag('en'), tctx.getLocale())
    }

    @Test
    void getTenantIsNullWhenNoTenantWasResolved() {
        assertNull(new TestContext().getTenant())
    }

    /**
     * QUIRK: a tenant without a resolvable user (the batch case) yields null instead of an error.
     */
    @Test
    void getTenantReturnsNullWhenThereIsNoUser() {
        TestContext tctx = new TestContext()
        tctx.tenant = 't1'

        assertNull(tctx.getTenant())
    }

    @Test
    void getTenantThrowsWhenTheUserHasNoTenantList() {
        TestContext tctx = new TestContext()
        tctx.tenant = 't1'
        tctx.currentUserInfo = userInfo([login: 'no-tenants'])

        FrameworkException ex = assertThrows(FrameworkException) { tctx.getTenant() }
        assertEquals(ApplicationExceptions.TENANT_NOT_ALLOWED.code, ex.code)
    }

    @Test
    void getTenantThrowsWhenTheUserIsNotAMemberOfTheTenant() {
        TestContext tctx = new TestContext()
        tctx.tenant = 't1'
        tctx.currentUserInfo = userInfo([tenants: ['t2']])

        FrameworkException ex = assertThrows(FrameworkException) { tctx.getTenant() }
        assertEquals(ApplicationExceptions.TENANT_NOT_ALLOWED.code, ex.code)
    }

    @Test
    void getTenantAuthorizesOnceAndThenCachesTheDecision() {
        TestContext tctx = new TestContext()
        tctx.tenant = 't1'
        tctx.currentUserInfo = userInfo([tenants: ['t1']])

        assertEquals('t1', tctx.getTenant())
        tctx.currentUserInfo = null
        tctx.applicationContext = null

        assertEquals('t1', tctx.getTenant())
        assertTrue(tctx.tenantAuthorized)
    }

    @Test
    void resetTenantClearsTheResolvedTenant() {
        TestContext tctx = new TestContext()
        tctx.tenant = 't1'
        tctx.currentUserInfo = userInfo([tenants: ['t1']])
        assertEquals('t1', tctx.getTenant())

        tctx.resetTenant()

        assertFalse(tctx.isTenantAuthorized())
        assertNull(tctx.getTenant())
    }

    @Test
    void getTimeZoneUsesTheTimeZoneHeader() {
        TestContext tctx = new TestContext()
        useHttpContext(tctx, httpContext((HttpServletRequest) requestWithHeader('X-TimeZone', 'Europe/Prague')))

        assertEquals(ZoneId.of('Europe/Prague'), tctx.getTimeZone())
    }

    @Test
    void getTimeZoneFallsBackToTheUserInfoThenTheDefault() {
        ApplicationEnvironmentTestSupport.setDefaultTimeZone(ZoneId.of('Europe/Bratislava'))
        TestContext tctx = new TestContext()
        tctx.currentUserInfo = userInfo([timeZone: 'America/New_York'])

        assertEquals(ZoneId.of('America/New_York'), tctx.getTimeZone())
        assertEquals(ZoneId.of('Europe/Bratislava'), new TestContext().getTimeZone())
    }

    @Test
    void getTimeZoneCachesTheFirstResult() {
        TestContext tctx = new TestContext()
        useHttpContext(tctx, httpContext((HttpServletRequest) requestWithHeader('X-TimeZone', 'Europe/Prague')))
        ZoneId first = tctx.getTimeZone()

        useHttpContext(tctx, httpContext((HttpServletRequest) requestWithHeader('X-TimeZone', 'UTC')))

        assertSame(first, tctx.getTimeZone())
    }

    // =====================================================================
    // getTransactionId / getClientCallId / getCorrelationId / getServerCallId /
    // setCorrelationId
    // =====================================================================

    @Test
    void getTransactionIdReturnsTheAssignedId() {
        TestContext tctx = new TestContext()
        ObjectId id = new ObjectId()
        tctx.transactionId = id

        assertSame(id, tctx.getTransactionId())
    }

    @Test
    void mdcBackedIdsRoundTripThroughTheTransactionContext() {
        TestContext tctx = new TestContext()
        MdcLog.setClientCallId('client-1')
        MdcLog.setServerCallId('server-1')

        assertEquals('client-1', tctx.getClientCallId())
        assertEquals('server-1', tctx.getServerCallId())

        tctx.setCorrelationId('correlation-1')

        assertEquals('correlation-1', tctx.getCorrelationId())
    }

    // =====================================================================
    // setCurrentLogin / setCurrentUser
    // =====================================================================

    @Test
    void setCurrentLoginClearsTheResolvedUserWhenTheLoginChanges() {
        TestContext tctx = new TestContext()
        tctx.currentLogin = 'old'
        tctx.setUserDirect('user-1')
        tctx.currentUserInfo = userInfo([:])

        tctx.setCurrentLogin('new')

        assertEquals('new', tctx.currentLogin)
        assertNull(tctx.getCurrentUserRaw())
        assertNull(tctx.getCurrentUserInfoRaw())
    }

    @Test
    void setCurrentLoginKeepsTheResolvedUserWhenTheLoginIsUnchanged() {
        TestContext tctx = new TestContext()
        tctx.currentLogin = 'same'
        tctx.setUserDirect('user-1')
        tctx.currentUserInfo = userInfo([:])

        tctx.setCurrentLogin('same')

        assertEquals('user-1', tctx.getCurrentUserRaw())
        assertNotNull(tctx.getCurrentUserInfoRaw())
    }

    @Test
    void setCurrentUserResolvesTheUserInfoAndClearsTheLogin() {
        TestContext tctx = new TestContext()
        MapExt info = userInfo([login: 'login-2'])
        UserInfoRepository repository = mock(UserInfoRepository)
        when(repository.getServiceUsers()).thenReturn(['user-2': info])
        when(repository.login(info)).thenReturn('login-2')
        tctx.applicationContext = applicationContextWith(repository)
        tctx.currentLogin = 'old-login'

        tctx.setCurrentUser('user-2')

        assertEquals('user-2', tctx.currentUser)
        assertEquals('login-2', tctx.currentLogin)
        assertSame(info, tctx.currentUserInfo)
    }

    @Test
    void setCurrentUserIsANoOpForTheSameUser() {
        TestContext tctx = new TestContext()
        tctx.currentLogin = 'login-1'
        tctx.setUserDirect('user-1')

        tctx.setCurrentUser('user-1')

        assertEquals('login-1', tctx.currentLogin)
        assertNull(tctx.getCurrentUserInfoRaw())
    }

    @Test
    void isNoUserModeIsFalseByDefault() {
        assertFalse(new TestContext().isNoUserMode())
    }

    @Test
    void setCurrentLoginToNullEnablesNoUserMode() {
        TestContext tctx = new TestContext()
        tctx.currentLogin = 'old'
        tctx.setUserDirect('user-1')
        tctx.currentUserInfo = userInfo([:])

        tctx.setCurrentLogin(null)

        assertTrue(tctx.isNoUserMode())
        assertNull(tctx.currentLogin)
        assertNull(tctx.getCurrentUserRaw())
        assertNull(tctx.getCurrentUserInfoRaw())
    }

    @Test
    void setCurrentLoginToNonNullDisablesNoUserMode() {
        TestContext tctx = new TestContext()
        tctx.currentLogin = 'old'
        tctx.setCurrentLogin(null)

        tctx.setCurrentLogin('new')

        assertFalse(tctx.isNoUserMode())
        assertEquals('new', tctx.currentLogin)
    }

    /**
     * QUIRK: no-user mode is only updated when the login value actually changes; calling
     * setCurrentLogin(null) on a fresh context is a no-op and leaves no-user mode off.
     */
    @Test
    void setCurrentLoginToNullWhenAlreadyNullLeavesNoUserModeOff() {
        TestContext tctx = new TestContext()

        tctx.setCurrentLogin(null)

        assertFalse(tctx.isNoUserMode())
        assertNull(tctx.currentLogin)
    }

    @Test
    void setCurrentUserToNullEnablesNoUserMode() {
        TestContext tctx = new TestContext()
        tctx.currentLogin = 'login-1'
        tctx.setUserDirect('user-1')

        tctx.setCurrentUser(null)

        assertTrue(tctx.isNoUserMode())
        assertNull(tctx.currentLogin)
        assertNull(tctx.getCurrentUserRaw())
    }

    @Test
    void setCurrentUserToNonNullDisablesNoUserMode() {
        TestContext tctx = new TestContext()
        tctx.setUserDirect('user-1')
        tctx.setCurrentUser(null)
        MapExt info = userInfo([login: 'login-2'])
        UserInfoRepository repository = mock(UserInfoRepository)
        when(repository.getServiceUsers()).thenReturn(['user-2': info])
        when(repository.login(info)).thenReturn('login-2')
        tctx.applicationContext = applicationContextWith(repository)

        tctx.setCurrentUser('user-2')

        assertFalse(tctx.isNoUserMode())
        assertEquals('user-2', tctx.currentUser)
        assertEquals('login-2', tctx.currentLogin)
    }

    /**
     * QUIRK: no-user mode is only updated when the user value actually changes; calling
     * setCurrentUser(null) on a fresh context is a no-op and leaves no-user mode off.
     */
    @Test
    void setCurrentUserToNullWhenAlreadyNullLeavesNoUserModeOff() {
        TestContext tctx = new TestContext()

        tctx.setCurrentUser(null)

        assertFalse(tctx.isNoUserMode())
        assertNull(tctx.getCurrentUserRaw())
    }

    // =====================================================================
    // getCurrentLogin / coreAuthSuccessListener / getCurrentUser
    // =====================================================================

    @Test
    void getCurrentLoginIsNullWithoutAuthentication() {
        assertNull(new TestContext().getCurrentLogin())
    }

    @Test
    void getCurrentLoginIsNullForAnAnonymousAuthentication() {
        SecurityContextHolder.getContext().authentication = new AnonymousAuthenticationToken(
                'key', 'anonymous', [new SimpleGrantedAuthority('ROLE_ANONYMOUS')])

        assertNull(new TestContext().getCurrentLogin())
    }

    @Test
    void getCurrentLoginReadsCoreUserDetailsAndCachesTheLogin() {
        TestContext tctx = new TestContext()
        tctx.applicationContext = applicationContextWith(null)
        CoreUserDetails details = new CoreUserDetails()
        details.username = 'John'
        details.code = 'user-1'
        details.authorities = []
        SecurityContextHolder.getContext().authentication =
                new UsernamePasswordAuthenticationToken(details, null, details.authorities)

        assertEquals('john', tctx.getCurrentLogin())
        assertEquals('user-1', tctx.currentUser)
        assertEquals('john', MDC.get(MdcLog.userId))
    }

    @Test
    void getCurrentLoginUsesTheServiceUserForAKnownClientId() {
        TestContext tctx = new TestContext()
        MapExt serviceUser = userInfo([login: 'svc-login'])
        UserInfoRepository repository = mock(UserInfoRepository)
        when(repository.getServiceUsers()).thenReturn(['client-1': serviceUser])
        when(repository.login(serviceUser)).thenReturn('svc-login')
        when(repository.entityId(serviceUser)).thenReturn('svc-user')
        tctx.applicationContext = applicationContextWith(repository)
        SecurityContextHolder.getContext().authentication = jwtAuthentication(
                [clientId: 'client-1', preferred_username: 'ignored'] as Map<String, Object>)

        assertEquals('svc-login', tctx.getCurrentLogin())
        assertEquals('svc-user', tctx.getCurrentUserRaw())
        assertSame(serviceUser, tctx.getCurrentUserInfoRaw())
    }

    @Test
    void getCurrentLoginFallsBackToPreferredUsernameForAnUnknownClientId() {
        TestContext tctx = new TestContext()
        UserInfoRepository repository = mock(UserInfoRepository)
        when(repository.getServiceUsers()).thenReturn(['other-client': userInfo([:])])
        tctx.applicationContext = applicationContextWith(repository)
        SecurityContextHolder.getContext().authentication = jwtAuthentication(
                [clientId: 'client-1', preferred_username: 'John.Doe'] as Map<String, Object>)

        assertEquals('John.Doe', tctx.getCurrentLogin())
    }

    @Test
    void getCurrentLoginUsesThePreferredUsernameWithoutAClientId() {
        TestContext tctx = new TestContext()
        tctx.applicationContext = applicationContextWith(null)
        SecurityContextHolder.getContext().authentication = jwtAuthentication(
                [preferred_username: 'jane.doe'] as Map<String, Object>)

        assertEquals('jane.doe', tctx.getCurrentLogin())
    }

    /**
     * QUIRK: a service-account token carrying neither clientId nor preferred_username resolves the
     * login to the literal string "null", because Groovy stringifies the missing claim instead of
     * failing.
     */
    @Test
    void getCurrentLoginResolvesTheLiteralNullWithoutAPreferredUsername() {
        TestContext tctx = new TestContext()
        tctx.applicationContext = applicationContextWith(null)
        SecurityContextHolder.getContext().authentication = jwtAuthentication([sub: 'svc-account'] as Map<String, Object>)

        assertEquals('null', tctx.getCurrentLogin())
    }

    @Test
    void getCurrentLoginUsesTheListenerUserNameAttributeClaim() {
        TestContext tctx = new TestContext()
        CoreAuthSuccessListener listener = mock(CoreAuthSuccessListener)
        when(listener.getUserNameAttribute()).thenReturn('user_name')
        ApplicationContext context = mock(ApplicationContext)
        when(context.getBeansOfType(CoreAuthSuccessListener)).thenReturn([listener: listener])
        tctx.applicationContext = context
        SecurityContextHolder.getContext().authentication = jwtAuthentication(
                [user_name: 'John.Doe', preferred_username: 'ignored'] as Map<String, Object>)

        assertEquals('John.Doe', tctx.getCurrentLogin())
    }

    @Test
    void getCurrentLoginLowercasesTheAuthenticationNameForANonCorePrincipal() {
        TestContext tctx = new TestContext()
        tctx.applicationContext = applicationContextWith(null)
        SecurityContextHolder.getContext().authentication =
                new UsernamePasswordAuthenticationToken('John.Doe', 'secret', [])

        assertEquals('john.doe', tctx.getCurrentLogin())
        assertNull(tctx.getCurrentUserRaw())
    }

    @Test
    void getCurrentLoginDoesNotResolveFromTheSecurityContextInNoUserMode() {
        TestContext tctx = new TestContext()
        tctx.applicationContext = applicationContextWith(null)
        CoreUserDetails details = new CoreUserDetails()
        details.username = 'John'
        details.code = 'user-1'
        details.authorities = []
        SecurityContextHolder.getContext().authentication =
                new UsernamePasswordAuthenticationToken(details, null, details.authorities)
        tctx.currentLogin = 'old'
        tctx.setCurrentLogin(null)

        assertNull(tctx.getCurrentLogin())
        assertNull(MDC.get(MdcLog.userId))
    }

    @Test
    void getCurrentUserIsNullInNoUserMode() {
        TestContext tctx = new TestContext()
        tctx.applicationContext = applicationContextWith(null)
        CoreUserDetails details = new CoreUserDetails()
        details.username = 'John'
        details.code = 'user-1'
        details.authorities = []
        SecurityContextHolder.getContext().authentication =
                new UsernamePasswordAuthenticationToken(details, null, details.authorities)
        tctx.currentLogin = 'old'
        tctx.setCurrentLogin(null)

        assertNull(tctx.getCurrentUser())
    }

    @Test
    void coreAuthSuccessListenerIsEmptyWithoutRegisteredBeansAndIsCached() {
        TestContext tctx = new TestContext()
        ApplicationContext context = mock(ApplicationContext)
        when(context.getBeansOfType(CoreAuthSuccessListener)).thenReturn([:])
        tctx.applicationContext = context

        assertFalse(tctx.coreAuthSuccessListener().isPresent())
        assertFalse(tctx.coreAuthSuccessListener().isPresent())
        verify(context, times(1)).getBeansOfType(CoreAuthSuccessListener)
    }

    @Test
    void coreAuthSuccessListenerReturnsTheRegisteredBean() {
        TestContext tctx = new TestContext()
        CoreAuthSuccessListener listener = mock(CoreAuthSuccessListener)
        ApplicationContext context = mock(ApplicationContext)
        when(context.getBeansOfType(CoreAuthSuccessListener)).thenReturn([listener: listener])
        tctx.applicationContext = context

        assertSame(listener, tctx.coreAuthSuccessListener().get())
    }

    @Test
    void getCurrentUserReturnsTheAlreadyResolvedCode() {
        TestContext tctx = new TestContext()
        tctx.setUserDirect('user-1')

        assertEquals('user-1', tctx.getCurrentUser())
    }

    @Test
    void getCurrentUserIsNullWithoutAnyLogin() {
        assertNull(new TestContext().getCurrentUser())
    }

    @Test
    void getCurrentUserResolvesTheCodeThroughTheEnumCache() {
        TestContext tctx = new TestContext()
        TypedEnumCache<LoginCode> typed = (TypedEnumCache<LoginCode>) mock(TypedEnumCache)
        when(typed.get('john')).thenReturn(new LoginCode('john', 'user-1'))
        tctx.applicationContext = applicationContextWithEnumCache(typed)
        tctx.currentLogin = 'john'

        assertEquals('user-1', tctx.getCurrentUser())
        assertEquals('user-1', tctx.currentUser)
    }

    @Test
    void getCurrentUserStaysNullWhenTheEnumCacheHasNoCodeAndNoListener() {
        TestContext tctx = new TestContext()
        TypedEnumCache<LoginCode> typed = (TypedEnumCache<LoginCode>) mock(TypedEnumCache)
        when(typed.get('john')).thenReturn(new LoginCode('john', null))
        tctx.applicationContext = applicationContextWithEnumCache(typed)
        tctx.currentLogin = 'john'

        assertNull(tctx.getCurrentUser())
    }

    @Test
    void getCurrentUserInvokesTheListenerAndRefreshesTheResolvedCode() {
        TestContext tctx = new TestContext()
        TypedEnumCache<LoginCode> typed = (TypedEnumCache<LoginCode>) mock(TypedEnumCache)
        when(typed.get('john')).thenReturn(new LoginCode('john', null), new LoginCode('john', 'user-1'))
        UserInfoRepository repository = mock(UserInfoRepository)
        TypedEnumCache<MapExt> repositoryCache = (TypedEnumCache<MapExt>) mock(TypedEnumCache)
        when(repository.cache()).thenReturn(repositoryCache)
        MapExt info = userInfo([login: 'john'])
        when(repository.getByEntityId('user-1')).thenReturn(info)
        CoreAuthSuccessListener listener = mock(CoreAuthSuccessListener)
        tctx.applicationContext = applicationContextWithEnumCache(typed, listener, repository)
        tctx.currentLogin = 'john'
        Authentication authentication = new UsernamePasswordAuthenticationToken('john', 'secret', [])
        SecurityContextHolder.getContext().authentication = authentication

        assertEquals('user-1', tctx.getCurrentUser())
        assertEquals('user-1', tctx.getCurrentUserRaw())
        assertSame(info, tctx.getCurrentUserInfoRaw())
        verify(listener).onApplicationEvent(authentication)
        verify(repositoryCache).release()
        verify(typed).release()
    }

    /**
     * QUIRK: the re-entrancy guard sits behind the enum-cache lookup, so a listener that calls back
     * into getCurrentUser gets the login instead of recursing.
     */
    @Test
    void getCurrentUserReturnsTheLoginWhenTheListenerReenters() {
        TestContext tctx = new TestContext()
        TypedEnumCache<LoginCode> typed = (TypedEnumCache<LoginCode>) mock(TypedEnumCache)
        when(typed.get('john')).thenReturn(new LoginCode('john', null))
        UserInfoRepository repository = mock(UserInfoRepository)
        TypedEnumCache<MapExt> repositoryCache = (TypedEnumCache<MapExt>) mock(TypedEnumCache)
        when(repository.cache()).thenReturn(repositoryCache)
        ReentrantListener listener = new ReentrantListener(context: tctx)
        tctx.applicationContext = applicationContextWithEnumCache(typed, listener, repository)
        tctx.currentLogin = 'john'
        SecurityContextHolder.getContext().authentication =
                new UsernamePasswordAuthenticationToken('john', 'secret', [])

        assertNull(tctx.getCurrentUser())
        assertEquals(['john'], listener.observed)
    }

    // =====================================================================
    // setLocalTime / getLocalDate / getLocalDateTime
    // =====================================================================

    @Test
    void setLocalTimeReturnsNullForANullDate() {
        assertNull(new TestContext().setLocalTime((LocalDate) null, LocalTime.NOON))
    }

    @Test
    void setLocalTimeRejectsANullTime() {
        TestContext tctx = new TestContext()
        tctx.timeZone = ZoneId.of('Europe/Bratislava')

        IllegalArgumentException ex = assertThrows(IllegalArgumentException) {
            tctx.setLocalTime(LocalDate.of(2024, 1, 15), null)
        }

        assertEquals('Local date time is required', ex.message)
    }

    @Test
    void setLocalTimeConvertsWinterWallTimeToUtc() {
        TestContext tctx = new TestContext()
        tctx.timeZone = ZoneId.of('Europe/Bratislava')

        LocalDateTime utc = tctx.setLocalTime(LocalDate.of(2024, 1, 15), LocalTime.of(12, 0))

        assertEquals(LocalDateTime.of(2024, 1, 15, 11, 0), utc)
    }

    @Test
    void setLocalTimeConvertsSummerWallTimeToUtc() {
        TestContext tctx = new TestContext()
        tctx.timeZone = ZoneId.of('Europe/Bratislava')

        LocalDateTime utc = tctx.setLocalTime(LocalDate.of(2024, 7, 15), LocalTime.of(12, 0))

        assertEquals(LocalDateTime.of(2024, 7, 15, 10, 0), utc)
    }

    @Test
    void getLocalDateReturnsNullForANullValue() {
        assertNull(new TestContext().getLocalDate(null))
    }

    @Test
    void getLocalDateConvertsTheUtcInstantIntoTheTransactionZone() {
        TestContext tctx = new TestContext()
        tctx.timeZone = ZoneId.of('Europe/Bratislava')

        assertEquals(LocalDate.of(2024, 1, 2),
                tctx.getLocalDate(LocalDateTime.of(2024, 1, 1, 23, 30)))
    }

    @Test
    void getLocalDateTimeReturnsNullForANullDate() {
        assertNull(new TestContext().getLocalDateTime(null))
    }

    @Test
    void getLocalDateTimeMapsLocalMidnightToUtc() {
        TestContext tctx = new TestContext()
        tctx.timeZone = ZoneId.of('Europe/Bratislava')

        assertEquals(LocalDateTime.of(2024, 1, 14, 23, 0),
                tctx.getLocalDateTime(LocalDate.of(2024, 1, 15)))
    }

    @Test
    void setLocalTimeWithDateTimeUsesTheDatePart() {
        TestContext tctx = new TestContext()
        tctx.timeZone = ZoneId.of('Europe/Bratislava')

        LocalDateTime utc = tctx.setLocalTime(LocalDateTime.of(2024, 1, 15, 5, 0), LocalTime.of(12, 0))

        assertEquals(LocalDateTime.of(2024, 1, 15, 11, 0), utc)
    }

    // =====================================================================
    // getUniqueEntityName / set / get (repository-scoped extensions)
    // =====================================================================

    @Test
    void setAndGetUseTheRepositoryScopedExtensionName() {
        TestContext tctx = new TestContext()
        EntityRepository repo = repository('proj', 'E1')
        MapExt entity = new MapExt(new DslObject())

        assertSame(tctx, tctx.set(repo, entity, 'flag', true))

        assertTrue((boolean) tctx.get(repo, entity, 'flag'))
        assertTrue((boolean) tctx.get('flag-proj-E1'))
        EntityRepository other = repository('other', 'E1')
        assertNull(tctx.get(other, entity, 'flag'))
    }

    @Test
    void setWithNullValueRemovesTheExtension() {
        TestContext tctx = new TestContext()
        EntityRepository repo = repository('proj', 'E1')
        MapExt entity = new MapExt(new DslObject())
        tctx.set(repo, entity, 'flag', true)

        tctx.set(repo, entity, 'flag', null)

        assertNull(tctx.get(repo, entity, 'flag'))
    }

    // =====================================================================
    // putPermissionResult / getPermissionResult
    // =====================================================================

    @Test
    void permissionResultsAreNullBeforeAnyPutAndCanBeOverwritten() {
        TestContext tctx = new TestContext()

        assertNull(tctx.getPermissionResult('p'))

        tctx.putPermissionResult('p', true)
        assertEquals(Boolean.TRUE, tctx.getPermissionResult('p'))

        tctx.putPermissionResult('p', false)
        assertEquals(Boolean.FALSE, tctx.getPermissionResult('p'))
        assertNull(tctx.getPermissionResult('other'))
    }

    // =====================================================================
    // lock
    // =====================================================================

    @Test
    void lockIsIdempotentForAnAlreadyHeldLock() {
        TestContext tctx = new TestContext()
        Lock held = mock(Lock)
        tctx.distributedLocks = [L: held]

        tctx.lock('L', 5)

        assertEquals(1, tctx.distributedLocks.size())
        assertSame(held, tctx.distributedLocks['L'])
        verify(held, never()).lock(anyLong(), any(TimeUnit))
    }

    @Test
    void lockAcquiresAndStoresTheLock() {
        TestContext tctx = new TestContext()
        Lock lock = mock(Lock)
        LockManager lockManager = mock(LockManager)
        when(lockManager.getLock('L')).thenReturn(lock)
        when(lock.lock(5, TimeUnit.SECONDS)).thenReturn(true)
        tctx.applicationContext = applicationContextWithLockManager(lockManager)

        tctx.lock('L', 5)

        assertSame(lock, tctx.distributedLocks['L'])
    }

    @Test
    void lockUsesTheEnvironmentDefaultTimeout() {
        TestContext tctx = new TestContext()
        Lock lock = mock(Lock)
        LockManager lockManager = mock(LockManager)
        ApplicationEnvironment environment = mock(ApplicationEnvironment)
        when(lockManager.getLock('L')).thenReturn(lock)
        when(environment.getDefaultTransactionTimeOut()).thenReturn(42)
        when(lock.lock(42, TimeUnit.SECONDS)).thenReturn(true)
        tctx.applicationContext = applicationContextWithLockManager(lockManager, environment)

        tctx.lock('L')

        verify(lock).lock(42, TimeUnit.SECONDS)
    }

    @Test
    void lockThrowsWhenTheLockCannotBeAcquired() {
        TestContext tctx = new TestContext()
        Lock lock = mock(Lock)
        LockManager lockManager = mock(LockManager)
        when(lockManager.getLock('L')).thenReturn(lock)
        when(lock.lock(5, TimeUnit.SECONDS)).thenReturn(false)
        tctx.applicationContext = applicationContextWithLockManager(lockManager)

        FrameworkException ex = assertThrows(FrameworkException) { tctx.lock('L', 5) }

        assertEquals(ApplicationExceptions.STALE_CHECK_ERROR.code, ex.code)
        assertTrue(tctx.distributedLocks.isEmpty())
    }

    // =====================================================================
    // putCloseable / getCloseable / clearCloseables
    // =====================================================================

    @Test
    void closeablesCanBeRegisteredRetrievedAndOverwritten() {
        TestContext tctx = new TestContext()
        RecordingCloseable first = new RecordingCloseable()
        RecordingCloseable second = new RecordingCloseable()

        assertNull(tctx.getCloseable('item'))

        tctx.putCloseable('item', first)
        assertSame(first, tctx.getCloseable('item'))

        tctx.putCloseable('item', second)
        assertSame(second, tctx.getCloseable('item'))
        assertNull(tctx.getCloseable('missing'))
    }

    @Test
    void clearCloseablesClosesAndRemovesEverythingWithoutAClass() {
        TestContext tctx = new TestContext()
        RecordingCloseable first = new RecordingCloseable()
        OtherCloseable second = new OtherCloseable()
        tctx.putCloseable('a', first)
        tctx.putCloseable('b', second)

        tctx.clearCloseables()

        assertTrue(first.closed)
        assertTrue(second.closed)
        assertNull(tctx.getCloseable('a'))
        assertNull(tctx.getCloseable('b'))
    }

    @Test
    void clearCloseablesClosesOnlyAssignableCloseablesForAGivenClass() {
        TestContext tctx = new TestContext()
        RecordingCloseable first = new RecordingCloseable()
        OtherCloseable second = new OtherCloseable()
        tctx.putCloseable('a', first)
        tctx.putCloseable('b', second)

        tctx.clearCloseables(RecordingCloseable)

        assertTrue(first.closed)
        assertFalse(second.closed)
        assertNull(tctx.getCloseable('a'))
        assertSame(second, tctx.getCloseable('b'))
    }

    // =====================================================================
    // business context
    // =====================================================================

    @Test
    void businessContextEntriesCanBeAddedUpdatedAndRemoved() {
        TestContext tctx = new TestContext()

        tctx.putBusinessContext([a: 1, b: 2] as Map<String, Object>)
        assertEquals([a: 1, b: 2], tctx.businessContext)

        tctx.updateBusinessContext([b: 3, c: 'text', d: 1L, e: 1.5d, f: true] as Map<String, Object>)
        assertEquals(3, tctx.businessContext.b)
        assertEquals('text', tctx.businessContext.c)

        tctx.removeBusinessContext('a')
        assertFalse(tctx.businessContext.containsKey('a'))
        tctx.removeBusinessContext('missing')
    }

    @Test
    void withBusinessContextExposesTheValuesOnlyInsideTheClosure() {
        TestContext tctx = new TestContext()

        String result = tctx.withBusinessContext([key: 'value'] as Map<String, Object>, { ->
            assertEquals('value', tctx.businessContext.key)
            'result'
        } as Callable<String>)

        assertEquals('result', result)
        assertFalse(tctx.businessContext.containsKey('key'))
    }

    @Test
    void withBusinessContextRemovesTheKeysWhenTheClosureThrows() {
        TestContext tctx = new TestContext()
        tctx.businessContext.put('key', 'original')

        assertThrows(IllegalStateException) {
            tctx.withBusinessContext([key: 'value'] as Map<String, Object>, { ->
                throw new IllegalStateException('failure')
            } as Callable)
        }

        assertFalse(tctx.businessContext.containsKey('key'))
    }

    // =====================================================================
    // withTrace
    // =====================================================================

    @Test
    void withTracePassesTheSpanToTheClosureAndEndsIt() {
        TestContext tctx = new TestContext()
        SpanBuilder builder = mock(SpanBuilder)
        Span span = mock(Span)
        Scope scope = mock(Scope)
        when(builder.startSpan()).thenReturn(span)
        when(span.makeCurrent()).thenReturn(scope)

        String result = tctx.withTrace(builder, [key: 'value'] as Map<String, Object>, { Span current ->
            assertSame(span, current)
            assertEquals('value', tctx.businessContext.key)
            'result'
        } as Function<Span, String>)

        assertEquals('result', result)
        verify(span).end()
        verify(scope).close()
        assertFalse(tctx.businessContext.containsKey('key'))
    }

    @Test
    void withTraceWithoutValuesDelegatesWithAnEmptyMap() {
        TestContext tctx = new TestContext()
        SpanBuilder builder = mock(SpanBuilder)
        Span span = mock(Span)
        when(builder.startSpan()).thenReturn(span)
        when(span.makeCurrent()).thenReturn(mock(Scope))

        assertEquals('result', tctx.withTrace(builder, { Span current -> 'result' } as Function<Span, String>))
        verify(span).end()
    }

    @Test
    void withTraceRecordsTheExceptionAndEndsTheSpan() {
        TestContext tctx = new TestContext()
        SpanBuilder builder = mock(SpanBuilder)
        Span span = mock(Span)
        when(builder.startSpan()).thenReturn(span)
        when(span.makeCurrent()).thenReturn(mock(Scope))
        RuntimeException failure = new RuntimeException('boom')

        RuntimeException thrown = assertThrows(RuntimeException) {
            tctx.withTrace(builder, [key: 'value'] as Map<String, Object>, { Span current -> throw failure } as Function<Span, String>)
        }

        assertSame(failure, thrown)
        verify(span).setStatus(StatusCode.ERROR, 'boom')
        verify(span).recordException(failure)
        verify(span).end()
        assertFalse(tctx.businessContext.containsKey('key'))
    }

    // =====================================================================
    // local fixtures
    // =====================================================================

    private static class TestContext extends CoreTransactionContext {
        void setDistributedLocks(Map<String, Lock> value) { this.@distributedLocks = value }

        Map<String, Lock> getDistributedLocks() { this.@distributedLocks }

        void setAutoCloseables(Map<String, AutoCloseable> value) { this.@autoCloseables = value }

        Map<String, AutoCloseable> getAutoCloseables() { this.@autoCloseables }

        void setWarnings(List<Map> value) { this.@warnings = value }

        boolean isTenantAuthorized() { this.@tenantAuthorized }

        void setUserDirect(String value) { field('currentUser').set(this, value) }

        String getCurrentUserRaw() { (String) field('currentUser').get(this) }

        MapExt getCurrentUserInfoRaw() { (MapExt) field('currentUserInfo').get(this) }

        LocalDate getTransactionDateRaw() { (LocalDate) field('transactionDate').get(this) }

        private static Field field(String name) {
            Field handle = CoreTransactionContext.getDeclaredField(name)
            handle.setAccessible(true)
            handle
        }
    }

    private static class RecordingCloseable implements AutoCloseable {
        boolean closed

        @Override
        void close() { closed = true }
    }

    private static class OtherCloseable implements AutoCloseable {
        boolean closed

        @Override
        void close() { closed = true }
    }

    private static class ReentrantListener implements CoreAuthSuccessListener {
        CoreTransactionContext context
        final List<String> observed = []

        @Override
        String getUserNameAttribute() { 'user_name' }

        @Override
        void onApplicationEvent(Authentication event) {
            observed.add(context.getCurrentUser())
        }
    }

    private static class ExplodingList extends ArrayList<Map> {
        @Override
        void clear() { throw new RuntimeException('boom') }
    }

    private static MapExt entityWithRevision(ObjectId revisionId, ObjectId wsRevisionId) {
        MapExt entity = new MapExt(new DslObject())
        Map revision = [revisionId: revisionId]
        if (wsRevisionId != null) {
            revision.wsRevisionId = wsRevisionId
        }
        entity.put('_revision', revision)
        entity
    }

    private static MapExt userInfo(Map values) {
        MapExt info = new MapExt(new DslObject())
        info.putAll(values)
        info
    }

    private static JwtAuthenticationToken jwtAuthentication(Map<String, Object> claims) {
        Jwt.Builder builder = Jwt.withTokenValue('token-value').header('alg', 'none')
        for (Map.Entry<String, Object> entry : claims.entrySet()) {
            builder.claim(entry.key, entry.value)
        }
        new JwtAuthenticationToken(builder.build(), [])
    }

    private static EntityRepository repository(String name, String entityId) {
        EntityRepository repository = mock(EntityRepository)
        when(repository.getName()).thenReturn(name)
        when(repository.entityId(any())).thenReturn(entityId)
        repository
    }

    private static ApplicationContext applicationContextWith(UserInfoRepository repository) {
        ApplicationContext context = mock(ApplicationContext)
        if (repository != null) {
            when(context.getBean(UserInfoRepository)).thenReturn(repository)
        }
        when(context.getBeansOfType(CoreAuthSuccessListener)).thenReturn([:])
        context
    }

    private static ApplicationContext applicationContextWithEnumCache(TypedEnumCache<LoginCode> typed,
                                                                      CoreAuthSuccessListener listener = null,
                                                                      UserInfoRepository repository = null) {
        ApplicationContext context = mock(ApplicationContext)
        EnumCacheService enumCacheService = mock(EnumCacheService)
        when(enumCacheService.type(LoginCode)).thenReturn(typed)
        when(context.getBean(EnumCacheService)).thenReturn(enumCacheService)
        Map<String, CoreAuthSuccessListener> beans = [:]
        if (listener != null) {
            beans.put('listener', listener)
        }
        when(context.getBeansOfType(CoreAuthSuccessListener)).thenReturn(beans)
        if (repository != null) {
            when(context.getBean(UserInfoRepository)).thenReturn(repository)
        }
        context
    }

    private static ApplicationContext applicationContextWithLockManager(LockManager lockManager,
                                                                        ApplicationEnvironment environment = null) {
        ApplicationContext context = mock(ApplicationContext)
        when(context.getBean(LockManager)).thenReturn(lockManager)
        if (environment != null) {
            when(context.getBean(ApplicationEnvironment)).thenReturn(environment)
        }
        context
    }

    private static void useHttpContext(TestContext tctx, HttpContext context) {
        tctx.httpContext = context
        tctx.checkedHttpContext = true
    }

    private static HttpContext httpContext(HttpServletRequest request) {
        HttpContext context = mock(HttpContext)
        when(context.request()).thenReturn(request)
        context
    }

    private static HttpContext httpContext(String headerName, String headerValue, Map<String, String> parameters) {
        HttpServletRequest request = mock(HttpServletRequest)
        if (headerName != null) {
            when(request.getHeader(headerName)).thenReturn(headerValue)
        } else {
            when(request.getHeader(anyString())).thenReturn((String) null)
        }
        parameters.each { name, value ->
            when(request.getParameter(name)).thenReturn(value)
        }
        when(request.getCookies()).thenReturn(new Cookie[0])
        httpContext(request)
    }

    private static HttpServletRequest requestWithHeader(String name, String value) {
        HttpServletRequest request = mock(HttpServletRequest)
        when(request.getHeader(name)).thenReturn(value)
        when(request.getCookies()).thenReturn(new Cookie[0])
        request
    }
}
