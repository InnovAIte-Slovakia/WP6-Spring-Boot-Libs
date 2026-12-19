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
 * Predicate matching a comparison or two-argument call with one exact operator, an optional
 * attribute name and a value predicate.
 */
@Getter
@RequiredArgsConstructor
public class ItemMatch implements Predicate<ITraverse> {

    /** Required operator name. */
    private final String op;

    /** Required attribute name, or {@code null} to accept any name. */
    private final String nm;

    /** Predicate applied to the compared value. */
    private final Predicate<IValue> val;

    /**
     * Tests a traverse node.
     *
     * @param t node to test
     * @return {@code true} when the node matches the operator, the optional name and the value
     *         predicate
     */
    @Override
    public boolean test(ITraverse t) {
        if (t instanceof IComparison cp) {
            return Objects.equals(cp.getType().getName(), op)
                    && val.test(cp.getValue())
                    && (nm == null || Objects.equals(nm, cp.getName()));
        } else if (t instanceof ICallOperator co) {
            if (Objects.equals(co.getType().getName(), op) && co.getArguments().size() == 2) {
                IArgument na = co.getArguments().get(0);
                IArgument va = co.getArguments().get(1);
                return (nm == null || (na instanceof ITypedValue && Objects.equals(((ITypedValue) na).getValue(null), nm)))
                        && va instanceof IValue && val.test((IValue) va);
            }
            return false;
        }
        return false;
    }

    /**
     * Returns a debug representation in the form {@code operator(name,valuePredicate)}.
     *
     * @return textual representation of this matcher
     */
    @Override
    public String toString() {
        return op + "(" + nm + "," + val + ")";
    }
}
