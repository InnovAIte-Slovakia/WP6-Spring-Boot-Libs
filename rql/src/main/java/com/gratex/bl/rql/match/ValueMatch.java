// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.rql.match;

import com.gratex.rqlAntlr.model.IArrayValue;
import com.gratex.rqlAntlr.model.ITypedValue;
import com.gratex.rqlAntlr.model.IValue;

import java.util.List;
import java.util.function.Predicate;

/**
 * Base class for value predicates that operate on the textual form of a typed value.
 *
 * <p>Subclasses implement {@link #test(String)}; the {@link Predicate} bridge in
 * {@link #test(IValue)} extracts the text from typed values and applies the predicate to every
 * element of array values.</p>
 */
public abstract class ValueMatch implements Predicate<IValue> {

    /** Value predicate that accepts every input. */
    public final static Predicate<IValue> acceptAll = new Predicate<>() {
        /**
         * Accepts any value.
         *
         * @param o ignored
         * @return always {@code true}
         */
        @Override
        public boolean test(IValue o) {
            return true;
        }

        /**
         * Returns the wildcard marker.
         *
         * @return {@code *}
         */
        @Override
        public String toString() {
            return "*";
        }
    };

    /**
     * Tests the textual form of a value.
     *
     * @param s textual value
     * @return {@code true} when the value is accepted
     */
    public abstract boolean test(String s);

    /**
     * Tests an RQL value node.
     *
     * <p>Typed values are tested through their text; array values are accepted only when every
     * element is accepted and the array is not {@code null}. Other value kinds are rejected.</p>
     *
     * @param iValue value node to test
     * @return {@code true} when the value is accepted
     */
    @Override
    public boolean test(IValue iValue) {
        if (iValue instanceof ITypedValue v) {
            return test(v.getValue(null));
        } else if (iValue instanceof IArrayValue av) {
            List<IValue> values = av.getValues();
            if (values == null) {
                return false;
            }

            for (IValue i : values) {
                if (!test(i)) {
                    return false;
                }
            }

            return true;
        }
        return false;
    }
}
