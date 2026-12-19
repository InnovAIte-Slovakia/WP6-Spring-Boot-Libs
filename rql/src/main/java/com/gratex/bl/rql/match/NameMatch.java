// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.rql.match;

import com.gratex.rqlAntlr.model.IArgument;
import com.gratex.rqlAntlr.model.ICallOperator;
import com.gratex.rqlAntlr.model.IComparison;
import com.gratex.rqlAntlr.model.ITraverse;
import com.gratex.rqlAntlr.model.ITypedValue;
import com.gratex.rqlAntlr.model.IValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Objects;
import java.util.function.Predicate;

/**
 * Predicate matching any comparison or two-argument call whose attribute name equals a fixed name
 * and whose value satisfies a value predicate.
 *
 * <p>The operator itself is not constrained; use {@link ItemsMatch} or {@link ItemMatch} when the
 * operator matters.</p>
 */
@Getter
@RequiredArgsConstructor
public class NameMatch implements Predicate<ITraverse> {

    /** Required attribute name. */
    private final String nm;

    /** Predicate applied to the compared value. */
    private final Predicate<IValue> val;

    /**
     * Tests a traverse node.
     *
     * @param t node to test
     * @return {@code true} for a matching comparison, or for a two-argument call whose first
     *         argument is the required name and whose second argument satisfies the value
     *         predicate
     */
    @Override
    public boolean test(ITraverse t) {
        if (t instanceof IComparison cp) {
            return val.test(cp.getValue()) && Objects.equals(nm, cp.getName());
        } else if (t instanceof ICallOperator co) {
            if (co.getArguments().size() == 2) {
                IArgument na = co.getArguments().get(0);
                IArgument va = co.getArguments().get(1);
                return (na instanceof ITypedValue && Objects.equals(((ITypedValue) na).getValue(null), nm))
                        && va instanceof IValue && val.test((IValue) va);
            }
            return false;
        }
        return false;
    }

    /**
     * Returns a debug representation in the form {@code *(name,valuePredicate)}.
     *
     * @return textual representation of this matcher
     */
    @Override
    public String toString() {
        return "*(" + nm + "," + val + ")";
    }
}
