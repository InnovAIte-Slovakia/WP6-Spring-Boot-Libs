// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces;

import com.gratex.bl.dsl.DslModelItem;
import com.gratex.bl.dsl.DslObject;
import com.gratex.bl.exception.ExceptionCode;
import com.gratex.bl.object.MapExt;

import java.util.List;
import java.util.Map;

/**
 * Shared state of one execution step of a rule, validation, workflow action or service operation.
 *
 * <p>It holds the transaction context, the metadata of the current scope, the last rule result and
 * the errors and warnings collected during the step. Errors are gathered and reported to the client
 * at once per stage (e.g. {@code input.rules} or {@code save.validations}).</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface ExecutionContext {

    /**
     * @return transaction context of the call
     */
    TransactionContext getTransactionContext();

    /**
     * @return cache scoped on the primary entity
     */
    DynamicContext getCache();

    /**
     * @return result of the last named rule, validation or predicate, or {@code null} when none ran
     */
    RuleResult getRuleResult();

    /**
     * Stores the result of the last executed rule.
     *
     * @param result rule result to store
     */
    void setRuleResult(RuleResult result);

    /**
     * @return model of the current scope
     */
    DslObject getModel();

    /**
     * Sets the model of the current scope.
     *
     * @param model model of the current scope
     */
    void setModel(DslObject model);

    /**
     * @return metadata of the current scope
     */
    DslModelItem getMeta();

    /**
     * @return collected errors, each a map with a {@code message} and, in the rule context, also the
     * {@code path} and {@code value}
     */
    List<Map> getErrors();

    /**
     * Reports an error message. The message is extended with the path and value of the execution in
     * the rule context, so business rules should report only the business reason.
     *
     * @param reason error message
     */
    void error(String reason);

    /**
     * Reports an error message and immediately fails the execution.
     *
     * @param reason error message
     * @throws com.gratex.bl.exception.FrameworkException with the collected errors
     */
    void exception(String reason);

    /**
     * Reports an error message localized by the exception code. Placeholders in the message are
     * filled from {@code paramList} with {@link java.text.MessageFormat}.
     *
     * @param exceptionCode code carrying the localized message template
     * @param paramList     values for the message placeholders
     */
    void error(ExceptionCode exceptionCode, Object... paramList);

    /**
     * Reports an error message localized by the exception code and immediately fails the execution.
     *
     * @param exceptionCode code carrying the localized message template
     * @param paramList     values for the message placeholders
     * @throws com.gratex.bl.exception.FrameworkException with the collected errors
     */
    void exception(ExceptionCode exceptionCode, Object... paramList);

    /**
     * Fails when the entity is {@code null}.
     *
     * @param entity   entity that must exist
     * @param entityId id used in the error
     * @throws com.gratex.bl.exception.FrameworkException {@code ENTITY_NOT_FOUND} when the entity is
     *                                                   {@code null}
     */
    void assertEntity(MapExt entity, Object entityId);

    /**
     * Fails with the collected errors when there is at least one.
     *
     * @throws com.gratex.bl.exception.FrameworkException {@code MODEL_VALIDATION_ERROR} when errors
     *                                                   were collected
     */
    void throwIfErrors();

    /**
     * @return collected warnings, each a map with an {@code id}, {@code message} and {@code hints}
     */
    List<Map> getWarnings();

    /**
     * Reports a warning without hints.
     *
     * @param reason warning message
     */
    void warning(String reason);

    /**
     * Reports a warning with additional hints. The path of the current scope is added to the hints
     * by the rule context.
     *
     * @param reason warning message
     * @param hints  additional warning data, may be {@code null}
     */
    void warning(String reason, Map hints);

    /**
     * Reports a warning localized by the exception code. Placeholders in the message are filled from
     * {@code paramList} with {@link java.text.MessageFormat}.
     *
     * @param exceptionCode code carrying the localized message template
     * @param hints         additional warning data, may be {@code null}
     * @param paramList     values for the message placeholders
     */
    void warning(ExceptionCode exceptionCode, Map hints, Object... paramList);
}
