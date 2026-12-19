// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces;

import com.gratex.bl.interfaces.http.HttpContext;
import com.gratex.bl.interfaces.persistence.BulkOptions;
import com.gratex.bl.interfaces.persistence.EntityManager;
import com.gratex.bl.interfaces.persistence.EntityRepository;
import com.gratex.bl.object.MapExt;
import com.mongodb.client.ClientSession;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanBuilder;
import org.bson.types.ObjectId;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.function.Function;

/**
 * Transaction context of a single call.
 *
 * <p>It is the central per-call state shared by the persistence, security, localization and
 * observability layers. Beyond the arbitrary attributes inherited from {@link DynamicContext}, it
 * provides the entity manager of the current scope, the current user and tenant, language, locale
 * and time-zone resolution, transaction time helpers, distributed locks, closeables, cached
 * permission results, business context and tracing helpers.</p>
 *
 * <p>Implementations are thread scoped: one context belongs to the thread executing the call.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface TransactionContext extends DynamicContext {

    /**
     * @return warnings collected during the call, in insertion order
     */
    List<Map> getWarnings();

    /**
     * Adds a warning for the current call. Warnings are exposed to the client and cleared when the
     * context is cleared.
     *
     * @param reason human-readable warning message
     */
    void warning(String reason);

    /**
     * Verifies optimistic locking for the entity being updated.
     *
     * <p>The expected revision is taken from the patch; for a primary-controller HTTP request it may
     * also come from the {@code X-RevisionId} header or request parameter. When the stored revision
     * differs, a stale-update error is raised.</p>
     *
     * @param entityId            id of the entity being updated
     * @param entity              current entity with its stored revision ids
     * @param patch               incoming patch that may carry the expected revision id
     * @param isPrimaryController whether the update goes through the primary controller (enables the
     *                            header/parameter fallback)
     */
    void checkStaleUpdate(Object entityId, MapExt entity, Map patch, Boolean isPrimaryController);

    /**
     * Unlocks the acquired distributed locks, closes the registered closeables and clears warnings
     * and cached permission results.
     *
     * <p>Called internally when the transaction ends; regular business code does not need to call
     * it.</p>
     */
    void clear();

    /**
     * @return entity manager of the innermost scope
     */
    EntityManager getEntityManager();

    /**
     * Runs the closure with a new entity manager scope pushed on top of the current one, so the
     * closure gets a fresh entity cache. The previous scope is restored afterward.
     *
     * @param closure code executed in the nested scope
     * @param <X>     result type
     * @return closure result
     */
    <X> X nested(Callable<X> closure);

    /**
     * Runs the closure in bulk mode and sets the bulk-insert flag from the options.
     *
     * @param options bulk options of the scope
     * @param closure code executed in bulk mode
     * @param <X>     result type
     * @return closure result
     */
    <X> X bulk(BulkOptions options, Callable<X> closure);

    /**
     * Runs the closure in a non-bulk transaction scope of the current entity manager.
     *
     * @param closure code executed in the transaction scope
     * @param <X>     result type
     * @return closure result
     */
    <X> X withTransaction(Callable<X> closure);

    /**
     * Runs the closure in a client scope with the given isolation level.
     *
     * @param isolationLevel isolation level of the scope
     * @param closure        code executed in the scope
     * @param <X>            result type
     * @return closure result
     */
    <X> X withScope(int isolationLevel, Function<ClientSession, X> closure);

    /**
     * @return HTTP context of the current call, or {@code null} when the call does not run in an
     * HTTP scope (e.g. batch processing)
     */
    HttpContext getHttpContext();

    /**
     * @return UTC time when the context was created
     */
    LocalDateTime getTransactionTime();

    /**
     * Resets the transaction time to the current UTC time and invalidates the cached transaction
     * date.
     */
    void renewTransactionTime();

    /**
     * @return current UTC time truncated to the configured date-time precision
     */
    LocalDateTime utcNow();

    /**
     * @return local date in the user's time zone, computed lazily and cached for the transaction
     */
    LocalDate getTransactionDate();

    /**
     * Resolves the language from the request header or cookie, otherwise from the user settings,
     * otherwise from the application default. Header values are validated against the allowed
     * languages and replaced with the default when not allowed.
     *
     * @return language of the current call
     */
    Locale getLanguage();

    /**
     * Resolves the locale from the request header or cookie, then from the user settings and finally
     * from the application default.
     *
     * @return locale of the current call
     */
    Locale getLocale();

    /**
     * Resolves the time zone from the request header or cookie, then from the user settings and
     * finally from the application default.
     *
     * @return time zone of the current call
     */
    ZoneId getTimeZone();

    /**
     * @return transaction id assigned when the transaction scope starts, or {@code null} outside an
     * active transaction
     */
    ObjectId getTransactionId();

    /**
     * @return client call id propagated through the logging MDC, or {@code null} when the client did
     * not provide one
     */
    String getClientCallId();

    /**
     * @return server call id generated for the current call
     */
    String getServerCallId();

    /**
     * @return correlation id linking this call with related calls
     */
    String getCorrelationId();

    /**
     * Sets the correlation id used to link related calls.
     *
     * @param correlationId correlation id to propagate
     */
    void setCorrelationId(String correlationId);

    /**
     * @return identity (column code) of the current user
     */
    String getCurrentUser();

    /**
     * Switches the current user for the rest of the transaction and invalidates the cached login and
     * user info. Switching to a {@code null} user enables no-user mode; switching to a non-null user
     * disables it.
     *
     * @param user user entity id (code)
     */
    void setCurrentUser(String user);

    /**
     * @return full user info of the current user, loaded lazily from the user repository, or
     * {@code null} when the user is unknown
     */
    MapExt getCurrentUserInfo();

    /**
     * Drops the cached user info and tenant authorization.
     */
    void releaseCurrentUserInfo();

    /**
     * Returns the login name of the current user. It is resolved from the security context when it
     * is not already set and no-user mode is not active.
     *
     * @return login name of the current user, or {@code null} when there is no authenticated user
     * or no-user mode suppresses the resolution
     */
    String getCurrentLogin();

    /**
     * Sets the current login and invalidates the cached user and user info. Switching to a
     * {@code null} login enables no-user mode; switching to a non-null login disables it.
     *
     * @param login new login for the transaction
     */
    void setCurrentLogin(String login);

    /**
     * Returns the tenant of the current call, validating it against the user's allowed tenants.
     *
     * @return tenant of the current call, or {@code null} in a batch context
     */
    String getTenant();

    /**
     * Clears the tenant and its authorization flag.
     */
    void resetTenant();

    /**
     * @return {@code true} when a transaction scope is active on the current thread
     */
    boolean isTransactionScope();

    /**
     * Returns whether the context was explicitly switched to no-user mode by setting the current
     * login or user to {@code null}.
     *
     * <p>In no-user mode the login is not resolved from the security context automatically, and
     * permission checks may pass without a current user, similarly to batch calls.</p>
     *
     * @return {@code true} when no-user mode is active
     */
    boolean isNoUserMode();

    /**
     * @return {@code true} while events are being processed
     */
    boolean isEventScope();

    /**
     * Marks whether events are being processed.
     *
     * @param value {@code true} to mark event processing
     */
    void setEventScope(boolean value);

    /**
     * @return {@code true} while the context runs in batch scope
     */
    boolean isBatchScope();

    /**
     * Marks whether the context runs in batch scope.
     *
     * @param value {@code true} to mark batch scope
     */
    void setBatchScope(boolean value);

    /**
     * @return {@code true} when bulk insert mode is enabled
     */
    boolean isBulkInsertMode();

    /**
     * Enables or disables bulk insert mode.
     *
     * @param value {@code true} to enable bulk insert mode
     */
    void setBulkInsertMode(boolean value);

    /**
     * @return {@code true} when validation is enabled (default)
     */
    boolean isValidateMode();

    /**
     * Enables or disables validation.
     *
     * @param value {@code true} to enable validation
     */
    void setValidateMode(boolean value);

    /**
     * @return {@code true} when asynchronous event handlers may fire outside an HTTP context (e.g.
     * in batch processing)
     */
    boolean isAsyncEventMode();

    /**
     * Allows asynchronous event handlers to fire outside an HTTP context.
     *
     * @param value {@code true} to allow asynchronous handlers outside an HTTP context
     */
    void setAsyncEventMode(boolean value);

    /**
     * @return {@code true} when validation also treats database-required properties as required
     */
    boolean isSaveMode();

    /**
     * Enables or disables save mode.
     *
     * @param value {@code true} to also enforce database-required properties
     */
    void setSaveMode(boolean value);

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
    LocalDateTime setLocalTime(LocalDate date, LocalTime time);

    /**
     * Converts the local date of the given date-time and the supplied local time in the context time
     * zone to a UTC date-time that can be stored in the database.
     *
     * @param dateTime local date-time that came from the UI or from the database
     * @param time     local time, usually a constant or configuration from the database
     * @return UTC date-time that can be stored in the database, or {@code null} when the date is
     * {@code null}
     * @throws IllegalArgumentException when the date is not {@code null} and the time is {@code null}
     */
    LocalDateTime setLocalTime(LocalDateTime dateTime, LocalTime time);

    /**
     * Converts a UTC date-time to a local date in the context time zone.
     *
     * @param dateTime UTC date-time that came from the database
     * @return local date that can be used in database queries, or {@code null} when the input is
     * {@code null}
     */
    LocalDate getLocalDate(LocalDateTime dateTime);

    /**
     * Converts a local date to a UTC date-time at midnight of the context time zone.
     *
     * @param date local date that came from the UI or from the database
     * @return UTC date-time that can be used in database queries, or {@code null} when the date is
     * {@code null}
     */
    LocalDateTime getLocalDateTime(LocalDate date);

    /**
     * Stores an entity-specific value in the transaction context. The entry is keyed by the name
     * combined with the repository name and the entity id.
     *
     * @param repository repository of the entity
     * @param entity     entity the value belongs to
     * @param name       value name
     * @param value      value to store
     * @return this context, for chaining
     */
    TransactionContext set(EntityRepository repository, MapExt entity, String name, Object value);

    /**
     * Gets an entity-specific value from the transaction context. The entry is keyed by the name
     * combined with the repository name and the entity id.
     *
     * @param repository repository of the entity
     * @param entity     entity the value belongs to
     * @param name       value name
     * @return stored value, or {@code null} when none is stored
     */
    Object get(EntityRepository repository, MapExt entity, String name);

    /**
     * Acquires a distributed lock across all application servers with the default timeout from the
     * configuration.
     *
     * <p>Business code may require the lock when data is validated across several records. The lock
     * is released automatically when the transaction context is cleared, so business code does not
     * have to unlock it. When the lock is held by another thread or server, a stale-update error is
     * raised.</p>
     *
     * @param lockId unique lock id, typically containing the repository name and optionally the
     *               entity or version id
     */
    void lock(String lockId);

    /**
     * Acquires a distributed lock across all application servers with the given timeout. The lock is
     * released automatically when the transaction context is cleared. When the lock is held by
     * another thread or server, a stale-update error is raised.
     *
     * @param lockId           unique lock id, typically containing the repository name and optionally
     *                         the entity or version id
     * @param timeoutInSeconds timeout in seconds; {@code -1} uses the configured default
     */
    void lock(String lockId, int timeoutInSeconds);

    /**
     * @return caller name of the call; HTTP calls resolve to {@code method#relativeUrl}, non-HTTP
     * calls to {@code Batch#Unknown}
     */
    String getCallerName();

    /**
     * Overrides the caller name of the call.
     *
     * @param name caller name to use
     */
    void setCallerName(String name);

    /**
     * @return {@code true} when repositories clone cached entities before returning them
     */
    boolean getCloneCachedEntity();

    /**
     * Enables or disables cloning of cached entities returned by repositories.
     *
     * @param enable {@code true} to clone cached entities
     */
    void setCloneCachedEntity(boolean enable);

    /**
     * Registers an {@link AutoCloseable} that is closed when the transaction context is cleared.
     *
     * @param name  closeable name
     * @param value closeable to register
     */
    void putCloseable(String name, AutoCloseable value);

    /**
     * @param name closeable name
     * @return registered closeable, or {@code null} when none is registered
     */
    AutoCloseable getCloseable(String name);

    /**
     * Closes and removes all registered closeables.
     */
    void clearCloseables();

    /**
     * Closes and removes the registered closeables that are instances of the given class; a
     * {@code null} class closes all of them.
     *
     * @param cls class of the closeables to clear, or {@code null} for all
     */
    void clearCloseables(Class<?> cls);

    /**
     * Caches the result of a permission predicate for the transaction.
     *
     * @param predicate permission predicate
     * @param result    evaluated result
     */
    void putPermissionResult(String predicate, Boolean result);

    /**
     * @param predicate permission predicate
     * @return cached result of the predicate, or {@code null} when it was not evaluated yet
     */
    Boolean getPermissionResult(String predicate);

    /**
     * @return entity id used to override the id placed in the {@code Location} header of a REST
     * response
     */
    String getLocationEntityId();

    /**
     * Overrides the entity id placed in the {@code Location} header of a REST response.
     *
     * @param entityId entity id to use
     */
    void setLocationEntityId(String entityId);

    /**
     * Merges the given values into the business context.
     *
     * @param values values to add
     */
    void putBusinessContext(Map<String, Object> values);

    /**
     * Removes one entry from the business context.
     *
     * @param key entry name
     */
    void removeBusinessContext(String key);

    /**
     * Merges the given values into the business context and, when a valid span is current, mirrors
     * the whole business context onto that tracing span.
     *
     * @param values values to add
     */
    void updateBusinessContext(Map<String, Object> values);

    /**
     * Adds the given values to the business context for the duration of the closure and removes
     * them afterward.
     *
     * @param values  values available in the closure
     * @param closure code executed with the values
     * @param <V>     result type
     * @return closure result
     */
    <V> V withBusinessContext(Map<String, Object> values, Callable<V> closure);


    /**
     * @return live business context map
     */
    Map<String, Object> getBusinessContext();

    /**
     * Runs the closure in a new tracing span, adding the given values to the business context for
     * the duration of the closure.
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
    <V> V withTrace(SpanBuilder builder, Map<String, Object> values, Function<Span, V> closure);

    /**
     * Runs the closure in a new tracing span without additional business-context values.
     *
     * @param builder span builder of the new span
     * @param closure code executed in the span
     * @param <V>     result type
     * @return closure result
     */
    <V> V withTrace(SpanBuilder builder, Function<Span, V> closure);

    /**
     * Switches the current user for the duration of the closure and restores the previous login
     * afterward.
     *
     * @param userCode user entity id (code) to switch to
     * @param closure  code executed as the given user
     * @param <V>      result type
     * @return closure result
     */
    <V> V withUser(String userCode, Function<String, V> closure);
}
