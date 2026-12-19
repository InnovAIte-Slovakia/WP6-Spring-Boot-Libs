// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Result of the last executed named rule, validation or predicate.
 *
 * <p>Kept on the execution context mainly for logging and diagnostics; it is overwritten by each
 * subsequent rule.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RuleResult {

    /** name of the executed rule */
    private String name;
    /** value returned by the executed rule */
    private Object value;
}
