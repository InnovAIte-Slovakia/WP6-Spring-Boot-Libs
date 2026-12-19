// Generated/modified by AI Kilo Code 7.8.32, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.context;

import com.gratex.bl.application.ApplicationEnvironment;
import com.gratex.bl.application.ApplicationEnvironmentStatic;
import com.gratex.bl.exception.FrameworkException;
import com.gratex.bl.exception.code.ApplicationExceptions;
import com.gratex.bl.interfaces.TransactionContext;
import com.gratex.bl.interfaces.cache.EnumCacheService;
import com.gratex.bl.interfaces.cron.Lock;
import com.gratex.bl.interfaces.cron.LockManager;
import com.gratex.bl.interfaces.http.HttpContext;
import com.gratex.bl.interfaces.persistence.BulkOptions;
import com.gratex.bl.interfaces.persistence.EntityManager;
import com.gratex.bl.interfaces.persistence.EntityRepository;
import com.gratex.bl.interfaces.security.LoginCode;
import com.gratex.bl.interfaces.security.UserInfoRepository;
import com.gratex.bl.interfaces.service.CoreDynamicContext;
import com.gratex.bl.log.MdcLog;
import com.gratex.bl.manager.CoreEntityManager;
import com.gratex.bl.object.MapExt;
import com.gratex.bl.scope.ExecutionScopeFilter;
import com.gratex.bl.security.CoreAuthSuccessListener;
import com.gratex.bl.security.CoreUserDetails;
import com.gratex.bl.util.MapUtils;
import com.gratex.bl.util.RevisionUtils;
import com.gratex.bl.utils.Pair;
import com.mongodb.client.ClientSession;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanBuilder;
import io.opentelemetry.api.trace.StatusCode;
import io.opentelemetry.context.Scope;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

/**
 * Transaction scoped context: resolves the current login/user, tenant, language, timezone and
 * business context of one transaction and exposes the transaction lifecycle through the entity
 * managers of its scope stack.
 *
 * <p>{@code PMD.TooManyMethods} and {@code PMD.CyclomaticComplexity} are suppressed because the
 * class implements the whole {@link TransactionContext} contract together with the identity
 * resolution required by it; the method count and accumulated complexity are inherent to that
 * contract, not to a single oversized responsibility.</p>
 */
@SuppressWarnings({"PMD.TooManyMethods", "PMD.CyclomaticComplexity"})
@Slf4j
@NoArgsConstructor
public class CoreTransactionContext extends CoreDynamicContext
        implements TransactionContext, ApplicationContextAware {

    /**
     * Name of the HTTP header (or request parameter) carrying the optimistic-lock revision id.
     */
    public static final String xRevisionId = "X-RevisionId";

    /**
     * Login of the user impersonated while the authentication success listener runs; used to
     * short-circuit re-entrant user resolution. Unset outside that window.
     */
    private static final ThreadLocal<String> onApplicationEventUser = new ThreadLocal<>();

    /**
     * Locks acquired by {@link #lock(String, int)}, keyed by lock id; released in {@link #clear()}.
     */
    protected Map<String, Lock> distributedLocks;

    /**
     * Cached permission predicate results, keyed by predicate; cleared in {@link #clear()}.
     */
    protected Map<String, Boolean> permissionPredicateResults;

    /**
     * Id of the active transaction; assigned when the transaction scope starts.
     */
    @Setter
    private ObjectId transactionId;

    /**
     * UTC time of the transaction, set by {@link #renewTransactionTime()}.
     */
    @Setter
    private LocalDateTime transactionTime;

    /**
     * Cached local transaction date; {@code null} means it is recomputed on next access.
     */
    @Setter
    private LocalDate transactionDate;

    /**
     * Resolved time zone of the call; {@code null} until first resolution.
     */
    @Setter
    private ZoneId timeZone;

    /**
     * Resolved language of the call; {@code null} until first resolution.
     */
    @Setter
    private Locale language;

    /**
     * Resolved locale of the call; {@code null} until first resolution.
     */
    @Setter
    private Locale locale;

    /**
     * Tenant of the call, read from the request during {@link #init()}.
     */
    protected String tenant;

    /**
     * Whether {@link #tenant} was already validated against the current user's allowed tenants.
     */
    protected boolean tenantAuthorized;

    /**
     * Cached login of the current user; {@code null} until resolved.
     */
    private String currentLogin;

    /**
     * Cached entity id (code) of the current user; {@code null} until resolved.
     */
    private String currentUser;

    /**
     * Cached user info of the current user; {@code null} until resolved.
     */
    @Setter
    private MapExt currentUserInfo;

    /**
     * Whether validation also treats database-required properties as required.
     */
    @Getter
    @Setter
    private boolean saveMode;

    /**
     * Whether events are currently being processed.
     */
    @Getter
    @Setter
    private boolean eventScope;

    /**
     * Whether the context runs in batch scope.
     */
    @Getter
    @Setter
    private boolean batchScope;

    /**
     * Whether bulk insert mode is enabled.
     */
    @Getter
    @Setter
    private boolean bulkInsertMode;

    /**
     * Whether validation is enabled; enabled by default.
     */
    @Getter
    @Setter
    private boolean validateMode = true;

    /**
     * Whether asynchronous event handlers may fire outside an HTTP context.
     */
    @Getter
    @Setter
    private boolean asyncEventMode;

    /**
     * Whether explicit no-user mode is active. It is enabled when the current login or user is
     * switched to {@code null} and disabled when a non-null value is set; no-user mode suppresses
     * automatic login resolution from the security context.
     */
    @Getter
    @Setter
    private boolean noUserMode;

    /**
     * Application context used to resolve user, lock, enum-cache and listener beans.
     */
    @Getter
    @Setter
    private ApplicationContext applicationContext;

    /**
     * Cached caller name; {@code null} until resolved by {@link #getCallerName()}.
     */
    @Setter
    private String callerName;

    /**
     * Whether repositories clone cached entities before returning them.
     */
    @Setter
    private boolean cloneCachedEntity;

    /**
     * Entity id used to override the {@code Location} header of a REST response.
     */
    @Getter
    @Setter
    private String locationEntityId;

    /**
     * Closeables registered through {@link #putCloseable(String, AutoCloseable)}; closed in
     * {@link #clear()}.
     */
    protected Map<String, AutoCloseable> autoCloseables;

    /**
     * Business context values of the call; mirrored onto the current tracing span by
     * {@link #updateBusinessContext(Map)}.
     */
    @Getter
    @Setter
    private Map<String, Object> businessContext = new LinkedHashMap<>();

    /**
     * Warnings collected during the call, each a map with {@code id}, {@code message} and
     * {@code hints}; warnings can be added from any code that has the transaction context.
     */
    @Getter
    protected List<Map> warnings;

    /**
     * Whether {@link #httpContext} was already resolved from the execution scope.
     */
    @Getter
    @Setter
    private boolean checkedHttpContext = false;

    /**
     * Resolved HTTP context of the call; {@code null} for non-HTTP execution.
     */
    @Setter
    private HttpContext httpContext = null;

    /**
     * Entity-manager scope stack; the last element is the active entity manager.
     */
    @Getter
    @Setter
    private List<CoreEntityManager> managers;

    /**
     * Cached authentication success listener; {@code null} until first resolution.
     */
    private Optional<CoreAuthSuccessListener> coreAuthSuccessListener = null;

    /**
     * Adds a warning without hints.
     *
     * @param reason human-readable warning message
     */
    @Override
    public void warning(String reason) {
        warning(reason, null);
    }

    /**
     * Adds a warning with optional hints to the warning list.
     *
     * <p>Each warning is a map with a generated {@code id}, the {@code message} and the
     * {@code hints}; the list is created lazily.</p>
     *
     * @param reason human-readable warning message
     * @param hints  optional hints attached to the warning
     */
    public void warning(String reason, Map hints) {
        if (warnings == null) {
            warnings = new ArrayList<>();
        }

        Map<String, Object> warning = new LinkedHashMap<>();
        warning.put("id", new ObjectId());
        warning.put("message", reason);
        warning.put("hints", hints);
        warnings.add(warning);
    }

    /**
     * @return {@code true} when a transaction scope is active in the current entity manager
     */
    @Override
    public boolean isTransactionScope() {
        return getEntityManager().isTransactionScope();
    }

    /**
     * Returns a request header value, falling back to a cookie with the given name when the header
     * is not set.
     *
     * @param nameHeader header name to read first
     * @param nameCookie cookie name used as fallback
     * @return cookie value when the header is empty and a matching cookie exists, otherwise the
     * header value (which may be empty); {@code null} when there is no HTTP request
     */
    protected String getHeaderOrCookie(String nameHeader, String nameCookie) {
        HttpContext context = getHttpContext();
        HttpServletRequest request = context != null ? context.request() : null;
        if (request == null) {
            return null;
        }

        String value = request.getHeader(nameHeader);
        if (!MapUtils.isTruthy(value)) {
            return Optional.ofNullable(request.getCookies())
                    .stream()
                    .flatMap(Arrays::stream)
                    .filter(cookie -> cookie.getName().equals(nameCookie))
                    .findFirst()
                    .map(Cookie::getValue)
                    .orElse(value);
        }
        return value;
    }

    /**
     * Initializes the context after construction: renews the transaction time, creates the warning
     * list and the entity-manager scope stack, pre-resolves the caller name and login, and reads the
     * tenant from the {@code X-Tenant} header or {@code tenant} cookie.
     */
    @PostConstruct
    public void init() {
        renewTransactionTime();
        warnings = new ArrayList<>();
        managers = new ArrayList<>();
        managers.add(new CoreEntityManager(this));
        getCallerName();
        getCurrentLogin();
        tenant = getHeaderOrCookie("X-Tenant", "tenant");
    }

    /**
     * Resets the transaction time to the current UTC time truncated to the configured date-time
     * precision and invalidates the cached transaction date.
     */
    @Override
    public void renewTransactionTime() {
        transactionTime = LocalDateTime.now(ZoneId.of("UTC").normalized());
        switch (ApplicationEnvironmentStatic.getDateTimePrecision()) {
            case 3:
                transactionTime = transactionTime.truncatedTo(ChronoUnit.MILLIS);
                break;
            case 6:
                transactionTime = transactionTime.truncatedTo(ChronoUnit.MICROS);
                break;
            default:
                break;
        }
        transactionDate = null;
    }

    /**
     * @return current UTC time truncated to the configured date-time precision
     */
    @Override
    public LocalDateTime utcNow() {
        LocalDateTime now = LocalDateTime.now(ZoneId.of("UTC").normalized());
        switch (ApplicationEnvironmentStatic.getDateTimePrecision()) {
            case 3:
                now = now.truncatedTo(ChronoUnit.MILLIS);
                break;
            case 6:
                now = now.truncatedTo(ChronoUnit.MICROS);
                break;
            default:
                break;
        }
        return now;
    }

    /**
     * Verifies optimistic locking for the entity being updated.
     *
     * <p>The expected revision is taken from the patch; for a primary-controller request it may also
     * come from the {@code X-RevisionId} header or parameter. When no revision is provided the check
     * passes. The stored revision id or, for HTTP calls, the stored workspace revision id must match
     * the expected one, otherwise a stale-check error is raised.</p>
     *
     * @param entityId            id of the entity being updated
     * @param entity              current entity with its stored revision ids
     * @param patch               incoming patch that may carry the expected revision id
     * @param isPrimaryController whether the update goes through the primary controller
     * @throws FrameworkException with the stale-check error when the revisions differ
     */
    @Override
    public void checkStaleUpdate(Object entityId, MapExt entity, Map patch, Boolean isPrimaryController) {
        ObjectId revisionId = RevisionUtils.revisionId(patch);
        if (revisionId == null && Boolean.TRUE.equals(isPrimaryController)) {
            revisionId = revisionIdFromRequest();
        }

        if (revisionId == null) {
            return;
        }

        ObjectId wsRevisionId = getHttpContext() != null ? RevisionUtils.wsRevisionId(patch) : null;
        if (Objects.equals(RevisionUtils.revisionId(entity), revisionId)
                || (wsRevisionId != null && Objects.equals(RevisionUtils.wsRevisionId(entity), wsRevisionId))) {
            return;
        }

        throw new FrameworkException(
                ApplicationExceptions.STALE_CHECK_ERROR,
                staleCheckHints(entityId, entity, revisionId),
                null
        );
    }

    /**
     * Reads the revision id from the primary controller request header or parameter.
     *
     * @return revision id from the request or {@code null} when the request does not provide one
     * @throws FrameworkException when the provided revision id is not a valid object id
     */
    private ObjectId revisionIdFromRequest() {
        HttpContext httpCtx = getHttpContext();
        if (httpCtx == null) {
            return null;
        }

        String revisionIdStr = httpCtx.request().getHeader(xRevisionId);
        if (revisionIdStr == null) {
            revisionIdStr = httpCtx.request().getParameter(xRevisionId);
        }
        if (revisionIdStr == null) {
            return null;
        }

        try {
            return new ObjectId(revisionIdStr);
        } catch (Exception ex) {
            throw new FrameworkException(ApplicationExceptions.BAD_FORMAT_REVISIONID, ex);
        }
    }

    /**
     * Builds the hints of a stale-check error: the entity id, the expected revision id and the
     * revision ids currently stored on the entity.
     *
     * @param entityId   id of the entity being updated
     * @param entity     current entity with its stored revision ids
     * @param revisionId expected revision id
     * @return hints map of the stale-check error
     */
    private static Map<String, Object> staleCheckHints(Object entityId, MapExt entity, ObjectId revisionId) {
        Map<String, Object> expected = new LinkedHashMap<>();
        expected.put("revisionId", RevisionUtils.revisionId(entity));
        expected.put("wsRevisionId", RevisionUtils.wsRevisionId(entity));

        Map<String, Object> hints = new LinkedHashMap<>();
        hints.put("entityId", entityId);
        hints.put("revisionId", revisionId);
        hints.put("expected", expected);
        return hints;
    }

    /**
     * Releases the acquired distributed locks, closes the registered closeables and clears the
     * warnings and cached permission results. Failures of the individual unlocks or closes are
     * logged and do not abort the cleanup.
     */
    @Override
    public void clear() {
        if (distributedLocks != null) {
            for (Lock lock : distributedLocks.values()) {
                try {
                    lock.unlock();
                } catch (Exception exc) {
                    log.error(exc.getMessage(), exc);
                }
                distributedLocks = null;
            }
        }

        if (autoCloseables != null) {
            // Remove the entry before closing it: a closeable (e.g. the notification collector
            // flush) may open another transaction which registers additional closeables.
            while (!autoCloseables.isEmpty()) {
                String name = autoCloseables.keySet().iterator().next();
                AutoCloseable item = autoCloseables.remove(name);
                try {
                    item.close();
                } catch (Exception exc) {
                    log.error(exc.getMessage(), exc);
                }
            }
        }
        if (warnings != null) {
            warnings.clear();
        }
        if (permissionPredicateResults != null) {
            permissionPredicateResults.clear();
        }
    }

    /**
     * Returns the caller name of the call.
     *
     * <p>It is resolved lazily and cached: HTTP calls use {@code method#relativeUrl}, non-HTTP calls
     * use {@code Batch#Unknown}.</p>
     *
     * @return caller name of the call
     */
    @Override
    public String getCallerName() {
        if (!MapUtils.isTruthy(callerName)) {
            HttpContext hctx = getHttpContext();
            if (MapUtils.isTruthy(hctx)) {
                HttpServletRequest request = hctx.request();
                String relativeUrl = request.getRequestURI().substring(request.getContextPath().length());
                String method = request.getMethod().toLowerCase();
                callerName = method + "#" + relativeUrl;
            } else {
                return "Batch#Unknown";
            }
        }

        return callerName;
    }

    /**
     * Clears the context when the bean is destroyed. A stack overflow is logged (truncated) and any
     * failure is wrapped and rethrown.
     *
     * @throws Exception when the cleanup fails
     */
    @PreDestroy
    public void destroy() throws Exception {
        try {
            clear();
        } catch (Throwable t) {
            if (t instanceof StackOverflowError) {
                StringWriter sw = new StringWriter();
                t.printStackTrace(new PrintWriter(sw));
                String ex = sw.toString();
                log.error(ex.substring(0, Math.min(ex.length(), 2048)));
            }
            log.error(t.getMessage(), t);
            throw new Exception(t.getMessage(), t);
        }
    }

    /**
     * @return entity manager of the innermost scope
     */
    @Override
    public EntityManager getEntityManager() {
        return managers.getLast();
    }

    /**
     * Pushes a new entity manager scope onto the scope stack.
     */
    protected void pushScope() {
        managers.add(new CoreEntityManager(this));
    }

    /**
     * Removes the innermost entity manager scope from the scope stack.
     */
    protected void popScope() {
        managers.removeLast();
    }

    /**
     * Runs the closure in a new entity manager scope and restores the previous scope afterward, even
     * when the closure fails.
     *
     * @param closure code executed in the nested scope
     * @param <X>     result type
     * @return closure result
     */
    @SneakyThrows
    @Override
    public <X> X nested(Callable<X> closure) {
        try {
            pushScope();
            return closure.call();
        } finally {
            popScope();
        }
    }

    /**
     * Runs the closure in bulk mode, setting the bulk-insert flag from the options first.
     *
     * @param options bulk options of the scope
     * @param closure code executed in bulk mode
     * @param <X>     result type
     * @return closure result
     */
    @Override
    public <X> X bulk(BulkOptions options, Callable<X> closure) {
        bulkInsertMode = options.isBulkInsertMode();
        return getEntityManager().bulk(options, closure);
    }

    /**
     * Runs the closure in a non-bulk transaction scope of the current entity manager.
     *
     * @param closure code executed in the transaction scope
     * @param <X>     result type
     * @return closure result
     */
    @Override
    public <X> X withTransaction(Callable<X> closure) {
        return getEntityManager().withTransaction(false, closure);
    }

    /**
     * Runs the closure in a client scope with the given isolation level.
     *
     * @param isolationLevel isolation level of the scope
     * @param closure        code executed in the scope
     * @param <X>            result type
     * @return closure result
     */
    @Override
    public <X> X withScope(int isolationLevel, Function<ClientSession, X> closure) {
        return getEntityManager().withScope(isolationLevel, closure);
    }

    /**
     * Returns the HTTP context of the current call. It is resolved lazily from the execution scope on
     * first access and cached for the lifetime of the context.
     *
     * @return HTTP context, or {@code null} when the call does not run in an HTTP scope
     */
    @Override
    public HttpContext getHttpContext() {
        if (!checkedHttpContext) {
            checkedHttpContext = true;
            Pair<HttpServletRequest, HttpServletResponse> p = ExecutionScopeFilter.get();
            if (p != null) {
                httpContext = new CoreHttpContext(p.left(), p.right());
            }
        }
        return httpContext;
    }

    /**
     * @return transaction time assigned when the context was initialized or last renewed
     */
    @Override
    public LocalDateTime getTransactionTime() {
        return this.transactionTime;
    }

    /**
     * Returns the local date in the context time zone, computing and caching it on first access.
     *
     * @return local transaction date in the context time zone
     */
    @Override
    public LocalDate getTransactionDate() {
        if (!MapUtils.isTruthy(transactionDate)) {
            this.transactionDate = LocalDate.now(getTimeZone());
        }
        return this.transactionDate;
    }

    /**
     * Drops the cached user info and resets the tenant authorization flag.
     */
    @Override
    public void releaseCurrentUserInfo() {
        this.currentUserInfo = null;
        this.tenantAuthorized = false;
    }

    /**
     * Returns the user info of the current user, loading and caching it on first access.
     *
     * <p>Service users are looked up by their code first, then the user repository is queried; the
     * login is derived from the user info when it is not known yet.</p>
     *
     * @return user info of the current user, or {@code null} when no user can be resolved
     */
    @Override
    public MapExt getCurrentUserInfo() {
        if (currentUserInfo == null || currentUserInfo.isEmpty()) {
            String user = getCurrentUser();
            if (user == null) {
                return null;
            }

            UserInfoRepository repo = applicationContext.getBean(UserInfoRepository.class);
            Map<String, MapExt> serviceUsers = repo.getServiceUsers();
            if (serviceUsers != null) {
                currentUserInfo = serviceUsers.get(user);
            }

            if (currentUserInfo == null) {
                currentUserInfo = repo.getByEntityId(user);
            }
            if (currentLogin == null) {
                currentLogin = repo.login(currentUserInfo);
            }
        }
        return currentUserInfo;
    }

    /**
     * Returns the language of the call, resolving and caching it on first access.
     *
     * <p>An allowed request header or cookie value wins; when absent, the user setting is used, and
     * otherwise the application default applies. A header value that is not allowed falls back to
     * the default language.</p>
     *
     * @return language of the call
     */
    @Override
    public Locale getLanguage() {
        if (language != null) {
            return language;
        }

        String languageId = getHeaderOrCookie("X-Language", "language");
        if (MapUtils.isTruthy(languageId)) {
            languageId = allowedLanguageId(languageId);
        } else {
            MapExt info = getCurrentUserInfo();
            languageId = info != null ? (String) info.get("language") : null;
        }

        language = MapUtils.isTruthy(languageId)
                ? Locale.forLanguageTag(languageId)
                : ApplicationEnvironmentStatic.getDefaultLanguage();
        return language;
    }

    /**
     * Normalizes the requested language id and falls back to the configured default when the
     * language is not allowed.
     *
     * @param languageId requested language id
     * @return allowed language id, or the default language tag when the request is not allowed
     */
    private static String allowedLanguageId(String languageId) {
        String normalized = languageId.replace('_', '-');
        return ApplicationEnvironment.getAllowedLanguageIds().contains(normalized)
                ? normalized
                : ApplicationEnvironmentStatic.getDefaultLanguage().toLanguageTag();
    }


    /**
     * Returns the locale of the call, resolving and caching it on first access.
     *
     * <p>The request header or cookie is preferred, then the user setting, then the application
     * default.</p>
     *
     * @return locale of the call
     */
    @Override
    public Locale getLocale() {
        if (locale == null) {
            String localeId = getHeaderOrCookie("X-Locale", "locale");
            if (MapUtils.isTruthy(localeId)) {
                localeId = localeId.replace('_', '-');
            } else {
                MapExt info = getCurrentUserInfo();
                localeId = info != null ? (String) info.get("locale") : null;
            }
            locale = MapUtils.isTruthy(localeId)
                    ? Locale.forLanguageTag(localeId)
                    : ApplicationEnvironmentStatic.getDefaultLocale();
        }
        return locale;
    }

    /**
     * Returns the tenant of the call, validating it against the tenants allowed for the current user
     * the first time it is requested.
     *
     * @return tenant of the call, or {@code null} for a batch user
     * @throws FrameworkException when the tenant is not allowed for the current user
     */
    @Override
    public String getTenant() {
        if (tenant != null && !tenantAuthorized) {
            Map<String, Object> user = getCurrentUserInfo();
            if (user == null) { //case batch user
                return null;
            }

            List<String> tenants = (List<String>) user.get("tenants");
            if (tenants == null || !tenants.contains(tenant)) {
                throw new FrameworkException(ApplicationExceptions.TENANT_NOT_ALLOWED, null);
            }
            tenantAuthorized = true;

        }
        return tenant;
    }

    /**
     * Clears the tenant and its authorization flag.
     */
    @Override
    public void resetTenant() {
        this.tenant = null;
        this.tenantAuthorized = false;
    }

    /**
     * Returns the time zone of the call, resolving and caching it on first access.
     *
     * <p>The request header or cookie is preferred, then the user setting, then the application
     * default. An invalid time zone id from the request or user settings propagates a date-time
     * exception.</p>
     *
     * @return time zone of the call
     */
    @Override
    public ZoneId getTimeZone() {
        if (timeZone == null) {
            String timeZoneId = getHeaderOrCookie("X-TimeZone", "timezone");
            if (!MapUtils.isTruthy(timeZoneId)) {
                MapExt info = getCurrentUserInfo();
                timeZoneId = info != null ? (String) info.get("timeZone") : null;
            }
            timeZone = MapUtils.isTruthy(timeZoneId)
                    ? ZoneId.of(timeZoneId)
                    : ApplicationEnvironmentStatic.getDefaultTimeZone();
        }
        return timeZone;

    }

    /**
     * @return transaction id assigned when the transaction scope starts, or {@code null} outside an
     * active transaction
     */
    @Override
    public ObjectId getTransactionId() {
        return this.transactionId;
    }

    /**
     * @return client call id taken from the logging MDC, or {@code null} when the client did not
     * provide one
     */
    @Override
    public String getClientCallId() {
        return MdcLog.clientCallId();
    }

    /**
     * @return correlation id taken from the logging MDC
     */
    @Override
    public String getCorrelationId() {
        return MdcLog.correlationId();
    }

    /**
     * @return server call id taken from the logging MDC
     */
    @Override
    public String getServerCallId() {
        return MdcLog.serverCallId();
    }

    /**
     * Sets the correlation id in the logging MDC.
     *
     * @param correlationId correlation id to propagate
     */
    @Override
    public void setCorrelationId(String correlationId) {
        MdcLog.setCorrelationId(correlationId);
    }

    /**
     * Sets the current login and invalidates the cached user code and user info when the login
     * changes. Switching to a {@code null} login enables no-user mode; switching to a non-null login
     * disables it.
     *
     * @param login new login
     */
    @Override
    public void setCurrentLogin(String login) {
        if (!Objects.equals(login, currentLogin)) {
            currentLogin = login;
            noUserMode = (login == null);
            currentUser = null;
            currentUserInfo = null;
        }
    }

    /**
     * Switches the current user and invalidates the cached login and user info, then eagerly loads
     * and validates the new user info. Switching to a {@code null} user enables no-user mode;
     * switching to a non-null user disables it.
     *
     * @param user user entity id (code)
     */
    @Override
    public void setCurrentUser(String user) {
        if (!Objects.equals(user, currentUser)) {
            currentLogin = null;
            currentUser = user;
            noUserMode = (user == null);
            currentUserInfo = null;
            getCurrentUserInfo(); //check and cache user info
        }
    }

    /**
     * Returns the login of the current user, resolving it lazily from the Spring Security context
     * and caching it. In no-user mode the login is not resolved and stays {@code null}. Anonymous
     * or missing authentication yields {@code null}.
     *
     * @return current login, or {@code null} when there is no authenticated user or no-user mode is
     * active
     */
    @Override
    public String getCurrentLogin() {
        if (currentLogin == null && !noUserMode) {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && !(authentication instanceof AnonymousAuthenticationToken)) {
                resolveCurrentLogin(authentication);
                MdcLog.setUserId(currentLogin);
            }
        }
        return currentLogin;
    }

    /**
     * Resolves the login from the authentication, trying the JWT principal, the JWT token credentials
     * and finally the authentication name.
     *
     * @param authentication authentication of the current request
     */
    private void resolveCurrentLogin(Authentication authentication) {
        Optional<CoreAuthSuccessListener> authListener = coreAuthSuccessListener();
        resolveLoginFromPrincipal(authentication, authListener);

        if (currentLogin == null) {
            resolveLoginFromJwtToken(authentication, authListener);
        }

        if (currentLogin == null) {
            resolveLoginFromAuthenticationName(authentication);
        }
    }

    /**
     * Resolves the login from a JWT held as the authentication principal, using the user-name claim
     * configured by the authentication success listener.
     *
     * @param authentication authentication of the current request
     * @param authListener   configured authentication success listener, if any
     */
    private void resolveLoginFromPrincipal(Authentication authentication,
                                           Optional<CoreAuthSuccessListener> authListener) {
        if (authListener.isPresent() && authentication.getPrincipal() instanceof Jwt) {
            Jwt jwt = (Jwt) authentication.getPrincipal();
            currentLogin = LoginMapperContext.mapLogin(String.valueOf(
                    jwt.getClaims().get(authListener.get().getUserNameAttribute()))
            );
        }
    }

    /**
     * Resolves the login from JWT credentials, which is the case for service accounts.
     *
     * <p>The service account is resolved first, then the configured user-name claim is used, and
     * finally the {@code preferred_username} claim.</p>
     *
     * @param authentication authentication of the current request
     * @param authListener   configured authentication success listener, if any
     */
    private void resolveLoginFromJwtToken(Authentication authentication,
                                          Optional<CoreAuthSuccessListener> authListener) {
        if (!(authentication instanceof JwtAuthenticationToken) || !(authentication.getCredentials() instanceof Jwt)) {
            return;
        }

        // special branch for jwt tokens used with service accounts
        Jwt jwt = (Jwt) authentication.getCredentials();
        Map<String, Object> claims = jwt.getClaims();
        if (claims == null) {
            return;
        }

        resolveLoginFromServiceAccount(claims);
        if (currentLogin != null) {
            return;
        }

        if (authListener.isPresent() && authentication.getPrincipal() instanceof Jwt) {
            currentLogin = LoginMapperContext.mapLogin(String.valueOf(
                    claims.get(authListener.get().getUserNameAttribute()))
            );
        }

        if (currentLogin == null) {
            currentLogin = LoginMapperContext.mapLogin(String.valueOf(claims.get("preferred_username")));
        }
    }

    /**
     * Resolves the login, user code and user info of a service account from the {@code clientId}
     * claim.
     *
     * @param claims JWT claims containing the service account client id
     */
    private void resolveLoginFromServiceAccount(Map<String, Object> claims) {
        String clientId = (String) claims.get("clientId");
        if (clientId == null) {
            return;
        }

        UserInfoRepository repo = applicationContext.getBean(UserInfoRepository.class);
        Map<String, MapExt> serviceUsers = repo.getServiceUsers();
        if (serviceUsers != null && serviceUsers.containsKey(clientId)) {
            currentUserInfo = serviceUsers.get(clientId);
            currentLogin = repo.login(currentUserInfo);
            currentUser = repo.entityId(currentUserInfo);
        }
    }

    /**
     * Resolves the login from the authentication name, or from the user details when a custom user
     * details service is used.
     *
     * @param authentication authentication of the current request
     */
    private void resolveLoginFromAuthenticationName(Authentication authentication) {
        Object principal = authentication.getPrincipal();

        if (principal instanceof CoreUserDetails) {
            //case userdetails service is overridden
            CoreUserDetails details = (CoreUserDetails) principal;
            String username = details.getUsername();
            currentLogin = username != null ? username.toLowerCase() : null;
            currentUser = details.getCode();
        } else {
            String name = authentication.getName();
            currentLogin = LoginMapperContext.mapLogin(name != null ? name.toLowerCase() : null);
        }
    }

    /**
     * Returns the configured authentication success listener, resolving and caching it on first use.
     *
     * @return the listener when a bean of that type exists, otherwise an empty optional
     */
    public Optional<CoreAuthSuccessListener> coreAuthSuccessListener() {
        if (coreAuthSuccessListener == null) {
            Map<String, CoreAuthSuccessListener> beans = applicationContext.getBeansOfType(CoreAuthSuccessListener.class);
            if (beans.isEmpty()) {
                coreAuthSuccessListener = Optional.empty();
            } else {
                coreAuthSuccessListener = Optional.of(beans.values().iterator().next());
            }
        }
        return coreAuthSuccessListener;
    }

    /**
     * Returns the code (identity) of the current user, resolving it lazily from the login code cache.
     *
     * <p>When the login code is not cached yet, the authentication success listener is fired to let
     * it populate the cache. While that listener runs, the thread-local event user is returned
     * directly to avoid re-entrant resolution.</p>
     *
     * @return user code of the current user, or {@code null} when there is no current user
     */
    @Override
    public String getCurrentUser() {
        // lazy load of user code, depends on how spring initializes beans
        if (MapUtils.isTruthy(currentUser) || getCurrentLogin() == null) {
            return currentUser;
        }

        EnumCacheService enumCacheService = applicationContext.getBean(EnumCacheService.class);
        LoginCode lc = enumCacheService.type(LoginCode.class).get(currentLogin);

        if (lc.getCode() == null) {
            String eventUser = onApplicationEventUser.get();
            if (eventUser != null) {
                return eventUser;
            }
            lc = triggerAuthSuccessEvent(lc, enumCacheService);
        }

        currentUser = lc.getCode();
        return currentUser;
    }

    /**
     * Fires the configured authentication success listener to let it populate the login code cache,
     * then re-reads the login code and caches the matching user info.
     *
     * @param lc               login code resolved before the listener ran
     * @param enumCacheService enum cache holding the login codes
     * @return the refreshed login code of the current login, or the given one when no listener is
     * configured
     */
    private LoginCode triggerAuthSuccessEvent(LoginCode lc, EnumCacheService enumCacheService) {
        Optional<CoreAuthSuccessListener> authListener = coreAuthSuccessListener();
        if (authListener.isEmpty()) {
            return lc;
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        onApplicationEventUser.set(lc.getLogin());
        try {
            authListener.get().onApplicationEvent(authentication);
        } finally {
            onApplicationEventUser.remove();
        }

        UserInfoRepository repos = applicationContext.getBean(UserInfoRepository.class);
        repos.cache().release();

        enumCacheService.type(LoginCode.class).release();

        LoginCode refreshed = enumCacheService.type(LoginCode.class).get(currentLogin);
        if (MapUtils.isTruthy(refreshed.getCode())) {
            currentUserInfo = repos.getByEntityId(refreshed.getCode());
        }
        return refreshed;
    }

    /**
     * Converts a local date and time in the context time zone to a UTC date-time that can be stored
     * in the database.
     *
     * @param date local date that came from the UI or from the database
     * @param time local time, usually a constant or configuration from the database
     * @return UTC date-time that can be stored in the database, or {@code null} when the date is
     * {@code null}
     * @throws IllegalArgumentException when the date is not {@code null} and the time is {@code null}
     */
    @Override
    public LocalDateTime setLocalTime(LocalDate date, LocalTime time) {
        if (date == null) {
            return null;
        }

        if (time == null) {
            throw new IllegalArgumentException("Local date time is required");
        }

        ZonedDateTime dt = ZonedDateTime.of(date, time, this.getTimeZone());
        return LocalDateTime.ofEpochSecond(dt.toEpochSecond(), 0, ZoneOffset.UTC);
    }

    /**
     * Converts a UTC date-time to a local date in the context time zone.
     *
     * @param date UTC date-time that came from the database
     * @return local date that can be used in database queries, or {@code null} when the input is
     * {@code null}
     */
    @Override
    public LocalDate getLocalDate(LocalDateTime date) {
        if (date == null) {
            return null;
        }
        return date.atZone(ZoneId.of("UTC").normalized()).withZoneSameInstant(this.getTimeZone()).toLocalDate();
    }

    /**
     * Converts a local date to a UTC date-time at midnight of the context time zone.
     *
     * @param date local date that came from the UI or from the database
     * @return UTC date-time that can be used in database queries, or {@code null} when the date is
     * {@code null}
     */
    @Override
    public LocalDateTime getLocalDateTime(LocalDate date) {
        if (date == null) {
            return null;
        }
        return setLocalTime(date, LocalTime.of(0, 0, 0));
    }

    /**
     * Converts the local date of the given date-time and the supplied local time in the context time
     * zone to a UTC date-time that can be stored in the database.
     *
     * @param date local date-time that came from the UI or from the database
     * @param time local time, usually a constant or configuration from the database
     * @return UTC date-time that can be stored in the database, or {@code null} when the date is
     * {@code null}
     * @throws IllegalArgumentException when the date is not {@code null} and the time is {@code null}
     */
    @Override
    public LocalDateTime setLocalTime(LocalDateTime date, LocalTime time) {
        return setLocalTime(getLocalDate(date), time);
    }

    /**
     * Builds the context key of an entity-specific value from the name, repository name and entity
     * id.
     *
     * @param repository repository of the entity
     * @param entity     entity the value belongs to
     * @param name       value name
     * @return unique context key of the value
     */
    protected String getUniqueEntityName(EntityRepository repository, MapExt entity, String name) {
        return name + "-" + repository.getName() + "-" + repository.entityId(entity);
    }

    /**
     * Stores an entity-specific value in the context under its unique key.
     *
     * @param repository repository of the entity
     * @param entity     entity the value belongs to
     * @param name       value name
     * @param value      value to store
     * @return this context, for chaining
     */
    @Override
    public TransactionContext set(EntityRepository repository, MapExt entity, String name, Object value) {
        String entityName = getUniqueEntityName(repository, entity, name);
        set(entityName, value);
        return this;
    }

    /**
     * Gets an entity-specific value from the context by its unique key.
     *
     * @param repository repository of the entity
     * @param entity     entity the value belongs to
     * @param name       value name
     * @return stored value, or {@code null} when none is stored
     */
    @Override
    public Object get(EntityRepository repository, MapExt entity, String name) {
        String entityName = getUniqueEntityName(repository, entity, name);
        return get(entityName);
    }

    /**
     * Caches the result of a permission predicate, creating the cache on first use.
     *
     * @param predicate permission predicate
     * @param result    evaluated result
     */
    @Override
    public void putPermissionResult(String predicate, Boolean result) {
        if (permissionPredicateResults == null) {
            permissionPredicateResults = new LinkedHashMap<>();
        }
        permissionPredicateResults.put(predicate, result);
    }

    /**
     * Returns the cached result of a permission predicate.
     *
     * @param predicate permission predicate
     * @return cached result, or {@code null} when the predicate was not evaluated yet
     */
    @Override
    public Boolean getPermissionResult(String predicate) {
        if (permissionPredicateResults == null) {
            return null;
        }
        return permissionPredicateResults.get(predicate);
    }

    /**
     * Acquires a distributed lock with the configured default timeout.
     *
     * @param lockId unique lock id
     */
    @Override
    public void lock(String lockId) {
        lock(lockId, -1);
    }

    /**
     * Acquires a distributed lock and keeps it until the context is cleared.
     *
     * <p>Acquiring an already held lock id is a no-op. A timeout of {@code -1} uses the configured
     * default transaction timeout.</p>
     *
     * @param lockId           unique lock id
     * @param timeoutInSeconds timeout in seconds, {@code -1} for the configured default
     * @throws RuntimeException   when the thread is interrupted while waiting for the lock
     * @throws FrameworkException with the stale-check error when the lock cannot be acquired
     */
    @Override
    public void lock(String lockId, int timeoutInSeconds) {
        if (distributedLocks == null) {
            distributedLocks = new LinkedHashMap<>();
        }

        if (distributedLocks.containsKey(lockId)) {
            return;
        }

        LockManager lockManager = applicationContext.getBean(LockManager.class);
        if (timeoutInSeconds == -1) {
            ApplicationEnvironment applicationEnvironment = applicationContext.getBean(ApplicationEnvironment.class);
            timeoutInSeconds = applicationEnvironment.getDefaultTransactionTimeOut();
        }

        Lock lock = lockManager.getLock(lockId);
        boolean result;
        try {
            result = lock.lock(timeoutInSeconds, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        if (result) {
            distributedLocks.put(lockId, lock);
        } else {
            throw new FrameworkException(ApplicationExceptions.STALE_CHECK_ERROR, null);
        }
    }

    /**
     * Registers a closeable that is closed when the context is cleared.
     *
     * @param name  closeable name
     * @param value closeable to register
     */
    @Override
    public void putCloseable(String name, AutoCloseable value) {
        if (autoCloseables == null) {
            autoCloseables = new LinkedHashMap<>();
        }
        autoCloseables.put(name, value);
    }

    /**
     * Returns a registered closeable.
     *
     * @param name closeable name
     * @return registered closeable, or {@code null} when none is registered
     */
    @Override
    public AutoCloseable getCloseable(String name) {
        return autoCloseables != null ? autoCloseables.get(name) : null;
    }

    /**
     * Closes and removes all registered closeables.
     */
    @Override
    public void clearCloseables() {
        clearCloseables(null);
    }

    /**
     * Closes and removes the registered closeables that are instances of the given class; a
     * {@code null} class closes all of them.
     *
     * @param cls class of the closeables to clear, or {@code null} for all
     * @throws RuntimeException when closing a closeable fails
     */
    @Override
    public void clearCloseables(Class<?> cls) {
        if (autoCloseables != null) {
            while (true) {
                Map.Entry<String, AutoCloseable> selected = null;
                for (Map.Entry<String, AutoCloseable> entry : autoCloseables.entrySet()) {
                    AutoCloseable v = entry.getValue();
                    if (cls == null || cls.isAssignableFrom(v.getClass())) {
                        selected = entry;
                        break;
                    }
                }
                if (selected == null)
                    break;
                autoCloseables.remove(selected.getKey());
                try {
                    selected.getValue().close();
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        }
    }

    /**
     * Merges the given values into the business context.
     *
     * @param values values to add
     */
    @Override
    public void putBusinessContext(Map<String, Object> values) {
        businessContext.putAll(values);
    }

    /**
     * Removes one entry from the business context.
     *
     * @param key entry name
     */
    @Override
    public void removeBusinessContext(String key) {
        businessContext.remove(key);
    }

    /**
     * Merges the given values into the business context and, when a valid span is current, mirrors
     * the whole business context onto that span.
     *
     * <p>{@link Integer} and {@link Long} values become long attributes, {@link Double} values
     * double attributes and {@link Boolean} values boolean attributes; every other value is set as
     * a string.</p>
     *
     * @param values values to add
     */
    @Override
    public void updateBusinessContext(Map<String, Object> values) {
        putBusinessContext(values);
        Span currentSpan = Span.current();

        if (currentSpan != null && currentSpan.getSpanContext().isValid()) {
            for (Map.Entry<String, Object> entry : businessContext.entrySet()) {
                String key = entry.getKey();
                Object val = entry.getValue();
                switch (val) {
                    case Integer i -> currentSpan.setAttribute(key, i.longValue());
                    case Long l -> currentSpan.setAttribute(key, l);
                    case Double v -> currentSpan.setAttribute(key, v);
                    case Boolean b -> currentSpan.setAttribute(key, b);
                    case null, default -> currentSpan.setAttribute(key, String.valueOf(val));
                }
            }
        }
    }

    /**
     * Adds the given values to the business context for the duration of the closure and removes them
     * afterward.
     *
     * @param values  values available in the closure
     * @param closure code executed with the values
     * @param <V>     result type
     * @return closure result
     */
    @SneakyThrows
    @Override
    public <V> V withBusinessContext(Map<String, Object> values, Callable<V> closure) {
        try {
            updateBusinessContext(values);
            return closure.call();
        } finally {
            for (String key : values.keySet()) {
                removeBusinessContext(key);
            }
        }
    }

    /**
     * Runs the closure in a new tracing span without additional business-context values.
     *
     * @param builder span builder of the new span
     * @param closure code executed in the span
     * @param <V>     result type
     * @return closure result
     */
    @Override
    public <V> V withTrace(SpanBuilder builder, Function<Span, V> closure) {
        return withTrace(builder, new HashMap<>(), closure);
    }

    /**
     * Runs the closure in a new tracing span, adding the given values to the business context for the
     * duration of the closure.
     *
     * <p>Exceptions are recorded on the span and rethrown; the span ends and the added values are
     * removed afterward.</p>
     *
     * @param builder span builder of the new span
     * @param values  values added to the business context in the span
     * @param closure code executed in the span
     * @param <V>     result type
     * @return closure result
     */
    @Override
    public <V> V withTrace(SpanBuilder builder, Map<String, Object> values, Function<Span, V> closure) {
        Span span = builder.startSpan();
        try (Scope ignored = span.makeCurrent()) {
            updateBusinessContext(values);
            return closure.apply(span);
        } catch (Exception ex) {
            span.setStatus(StatusCode.ERROR, ex.getMessage());
            span.recordException(ex);
            throw ex;
        } finally {
            span.end();
            for (String key : values.keySet()) {
                removeBusinessContext(key);
            }
        }
    }

    /**
     * Switches the current user for the duration of the closure and restores the previous login
     * afterward.
     *
     * @param userCode user entity id (code) to switch to
     * @param closure  code executed as the given user
     * @param <V>      result type
     * @return closure result
     */
    public <V> V withUser(String userCode, Function<String, V> closure) {
        String existingLogin = this.currentLogin;
        this.setCurrentUser(userCode);
        try {
            return closure.apply(userCode);
        } finally {
            this.setCurrentLogin(existingLogin);
        }
    }

    /**
     * @return {@code true} when repositories clone cached entities before returning them
     */
    @Override
    public boolean getCloneCachedEntity() {
        return cloneCachedEntity;
    }
}
