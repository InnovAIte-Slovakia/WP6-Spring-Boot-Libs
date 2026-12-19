// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.persistence.event;

import lombok.Value;

import java.time.LocalDateTime;

/**
 * Immutable record of a single error that occurred during event execution.
 *
 * <p>Stored in the {@code errorHistory} list of an {@link EntityEvent}.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash</p>
 */
@Value(staticConstructor = "create")
public class EventErrorInfo {

    /** human-readable error message */
    String message;

    /** transaction id from the context where the error occurred */
    Object transactionId;

    /** exception code or error code */
    String code;

    /** time when the error was recorded */
    LocalDateTime created;
}
