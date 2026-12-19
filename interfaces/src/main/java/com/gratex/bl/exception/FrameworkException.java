// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.exception;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import org.springframework.util.Assert;

import java.text.MessageFormat;
import java.util.Map;

/**
 * Application-level runtime exception carrying a structured {@link ExceptionCode}.
 *
 * <p>Besides the usual throwable cause, the exception stores the code identifier, HTTP status,
 * message substitution parameters, and optional hints. The message is formatted eagerly with
 * {@link MessageFormat} using the supplied parameters.</p>
 */
@Setter
@Getter
public class FrameworkException extends RuntimeException {

    /** Formatted, human-readable message. */
    @JsonProperty
    private String message;

    /** Wire identifier of the error code. */
    @JsonProperty
    private String code;

    /** HTTP status associated with the error code, possibly overridden by a constructor. */
    @JsonProperty
    private int responseCode;

    /** Parameters substituted into the message template. */
    @JsonProperty
    private Object[] params;

    /** Optional structured hints for the caller. */
    @JsonProperty
    private Map hints;

    /**
     * Creates an exception with the code's default status and no cause.
     *
     * @param exceptionCode the error code; must not be {@code null}
     */
    public FrameworkException(ExceptionCode exceptionCode) {
        this(exceptionCode, (Map) null, null);
    }

    /**
     * Creates an exception with the code's default status.
     *
     * @param exceptionCode the error code; must not be {@code null}
     * @param innerEx       the cause; may be {@code null}
     * @param paramList     values substituted into the message template
     */
    public FrameworkException(ExceptionCode exceptionCode, Throwable innerEx, Object... paramList) {
        this(exceptionCode, null, innerEx, paramList);
    }

    /**
     * Creates an exception with an explicit status overriding the code's default.
     *
     * @param exceptionCode the error code; must not be {@code null}
     * @param responseCode  the HTTP status to use
     * @param innerEx       the cause; may be {@code null}
     * @param paramList     values substituted into the message template
     */
    public FrameworkException(ExceptionCode exceptionCode, int responseCode, Throwable innerEx, Object... paramList) {
        this(exceptionCode, responseCode, null, innerEx, paramList);
    }

    /**
     * Creates an exception with an explicit status and hints.
     *
     * <p>This overload is part of the public API; the parameters are independent.</p>
     *
     * @param exceptionCode the error code; must not be {@code null}
     * @param responseCode  the HTTP status to use
     * @param hints         optional structured hints
     * @param innerEx       the cause; may be {@code null}
     * @param paramList     values substituted into the message template
     */
    @SuppressWarnings("PMD.ExcessiveParameterList")
    public FrameworkException(ExceptionCode exceptionCode, int responseCode, Map hints, Throwable innerEx, Object... paramList) {
        this(exceptionCode, hints, innerEx, paramList);
        this.responseCode = responseCode;
    }

    /**
     * Creates an exception with hints, inheriting the hints of a nested {@link FrameworkException}
     * when none are supplied.
     *
     * @param exceptionCode the error code; must not be {@code null}
     * @param hints         optional structured hints; inherited from {@code innerEx} when {@code null}
     * @param innerEx       the cause; may be {@code null}
     * @param paramList     values substituted into the message template
     */
    public FrameworkException(ExceptionCode exceptionCode, Map hints, Throwable innerEx, Object... paramList) {
        super(null, innerEx);
        if (innerEx instanceof FrameworkException) {
            FrameworkException fe = (FrameworkException) innerEx;
            if (hints == null) {
                hints = fe.hints;
            }
        }
        setException(exceptionCode, hints, paramList);
    }

    /**
     * Initializes the code, status, parameters, formatted message, and hints.
     *
     * <p>Private helper shared by all constructors; it validates the code before dereferencing it.</p>
     *
     * @param exceptionCode the error code; must not be {@code null}
     * @param hints         optional structured hints
     * @param paramList     values substituted into the message template
     * @throws IllegalArgumentException when {@code exceptionCode} is {@code null}
     */
    private void setException(ExceptionCode exceptionCode, Map hints, Object... paramList) {
        Assert.notNull(exceptionCode, "errorCodeEnum");

        this.code = exceptionCode.getCode();
        this.responseCode = exceptionCode.getResponseCode();
        this.params = paramList;

        String localMessage = exceptionCode.getMessage().toString();
        this.message = MessageFormat.format(localMessage, this.params);
        this.hints = hints;
    }

    /**
     * Factory kept for compatibility with the former Groovy implementation.
     *
     * @param exceptionCode the error code; must not be {@code null}
     * @param hints         optional structured hints
     * @param innerEx       the cause; may be {@code null}
     * @param paramList     values substituted into the message template
     * @return the new exception
     */
    public static FrameworkException create(ExceptionCode exceptionCode, Map hints, Throwable innerEx, Object... paramList) {
        return new FrameworkException(exceptionCode, hints, innerEx, paramList);
    }

    /**
     * Returns a single-line diagnostic representation including code, status, message, and hints.
     *
     * @return the diagnostic string
     */
    @Override
    public String toString() {
        return getClass().getSimpleName()
                + " error:" + this.code
                + " responseCode:" + this.responseCode
                + " message:" + this.message
                + " hints:" + this.hints;
    }

    /**
     * Tells whether the HTTP status denotes a client error (4xx).
     *
     * @return {@code true} when {@code 400 <= status < 500}
     */
    public boolean isClientError() {
        return responseCode >= 400 && responseCode < 500;
    }
}
