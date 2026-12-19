// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.security;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.function.Predicate;

/**
 * Abstract privilege representing the right to access a target object.
 *
 * <p>The token follows the format {@code targetObject#right}, e.g. {@code quote#create},
 * {@code quote#approve} or {@code policy#read}. Subclasses implement {@link #test} to
 * evaluate whether a caller's role set satisfies the privilege.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 *
 * @param <T> type of the caller's role or permission collection
 */
@Getter
@Setter
@AllArgsConstructor // for serialization purposes
@NoArgsConstructor  // for serialization purposes
public abstract class SecurityPrivilege<T> implements Predicate<T> {

    /**
     * Token representing the right to access a target object, e.g. {@code quote#create}
     * or {@code quote#approve} or {@code quote#approveReferal} or {@code policy#read}.
     */
    private String token;

    /**
     * @param items caller-supplied roles or permissions
     * @return {@code true} if the privilege is granted for the given items
     */
    @Override
    public abstract boolean test(T items);
}
