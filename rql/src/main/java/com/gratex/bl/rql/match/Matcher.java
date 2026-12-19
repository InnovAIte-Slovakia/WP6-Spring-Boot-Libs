// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.rql.match;

import com.gratex.rqlAntlr.model.ITraverse;
import com.gratex.rqlAntlr.model.ITypedValue;
import com.gratex.rqlAntlr.model.IValue;
import com.gratex.rqlAntlr.model.Perdicate;
import lombok.experimental.UtilityClass;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.function.Predicate;

import static java.util.stream.Collectors.joining;

/**
 * Factory for the predicates used to inspect RQL traverses.
 *
 * <p>The methods fall into three groups: value predicates ({@link #regex(String)},
 * {@link #minLength(int)}), item/name matchers ({@link #op(Collection)},
 * {@link #anyOp(String)}, {@code $eq}, {@code $ne}, ...), and tree combinators
 * ({@link #anyAnd}, {@link #allOf}, {@link #$and}, ...). All returned predicates are immutable and
 * safe to reuse.</p>
 */
@UtilityClass
@SuppressWarnings("PMD.TooManyMethods")
public class Matcher {

    /**
     * Creates a value predicate that accepts typed values whose text matches a regular expression.
     *
     * @param r regular expression
     * @return value predicate matching {@code r}
     */
    public static Predicate<IValue> regex(String r) {
        return new Predicate<>() {
            /**
             * Accepts typed values matching the regular expression.
             *
             * @param iValue value node to test
             * @return {@code true} when the text matches
             */
            @Override
            public boolean test(IValue iValue) {
                return iValue instanceof ITypedValue && ((ITypedValue) iValue).getValue(null).matches(r);
            }

            /**
             * Returns the debug representation of the regex.
             *
             * @return regex marker text
             */
            @Override
            public String toString() {
                return "/(" + r + "/";
            }
        };
    }

    /**
     * Creates a name matcher accepting any operator with the given attribute name.
     *
     * @param name attribute name
     * @return name matcher
     */
    public static NameMatch anyOp(String name) {
        return anyOp(name, ValueMatch.acceptAll);
    }

    /**
     * Creates a name matcher accepting any operator with the given attribute name and value.
     *
     * @param name attribute name
     * @param value value predicate
     * @return name matcher
     */
    public static NameMatch anyOp(String name, Predicate<IValue> value) {
        return new NameMatch(name, value);
    }

    /**
     * Creates an item matcher accepting any of the supplied operators, with any attribute name and
     * value.
     *
     * @param ops accepted operator names
     * @return item matcher
     */
    public static ItemsMatch op(Collection<String> ops) {
        return op(ops, null, ValueMatch.acceptAll);
    }

    /**
     * Creates an item matcher accepting any of the supplied operators and the given attribute name.
     *
     * @param ops accepted operator names
     * @param name attribute name
     * @return item matcher
     */
    public static ItemsMatch op(Collection<String> ops, String name) {
        return op(ops, name, ValueMatch.acceptAll);
    }

    /**
     * Creates an item matcher accepting any of the supplied operators, the given attribute name and
     * value.
     *
     * @param ops accepted operator names
     * @param name attribute name, or {@code null} for any name
     * @param value value predicate
     * @return item matcher
     */
    public static ItemsMatch op(Collection<String> ops, String name, Predicate<IValue> value) {
        return new ItemsMatch(new LinkedHashSet<>(ops), name, value);
    }

    /**
     * Creates an {@code eq} matcher accepting any attribute name and value.
     *
     * @return {@code eq} matcher
     */
    public static ItemMatch $eq() {
        return $eq(null, ValueMatch.acceptAll);
    }

    /**
     * Creates an {@code eq} matcher accepting the given attribute name and any value.
     *
     * @param name attribute name
     * @return {@code eq} matcher
     */
    public static ItemMatch $eq(String name) {
        return $eq(name, ValueMatch.acceptAll);
    }

    /**
     * Creates an {@code eq} matcher accepting the given attribute name and value.
     *
     * @param name attribute name
     * @param value value predicate
     * @return {@code eq} matcher
     */
    public static ItemMatch $eq(String name, Predicate<IValue> value) {
        return new ItemMatch("eq", name, value);
    }

    /**
     * Creates a {@code ne} matcher accepting any attribute name and value.
     *
     * @return {@code ne} matcher
     */
    public static ItemMatch $ne() {
        return $ne(null, ValueMatch.acceptAll);
    }

    /**
     * Creates a {@code ne} matcher accepting the given attribute name and any value.
     *
     * @param name attribute name
     * @return {@code ne} matcher
     */
    public static ItemMatch $ne(String name) {
        return $ne(name, ValueMatch.acceptAll);
    }

    /**
     * Creates a {@code ne} matcher accepting the given attribute name and value.
     *
     * @param name attribute name
     * @param value value predicate
     * @return {@code ne} matcher
     */
    public static ItemMatch $ne(String name, Predicate<IValue> value) {
        return new ItemMatch("ne", name, value);
    }

    /**
     * Creates a {@code lt} matcher accepting any attribute name and value.
     *
     * @return {@code lt} matcher
     */
    public static ItemMatch $lt() {
        return $lt(null, ValueMatch.acceptAll);
    }

    /**
     * Creates a {@code lt} matcher accepting the given attribute name and any value.
     *
     * @param name attribute name
     * @return {@code lt} matcher
     */
    public static ItemMatch $lt(String name) {
        return $lt(name, ValueMatch.acceptAll);
    }

    /**
     * Creates a {@code lt} matcher accepting the given attribute name and value.
     *
     * @param name attribute name
     * @param value value predicate
     * @return {@code lt} matcher
     */
    public static ItemMatch $lt(String name, Predicate<IValue> value) {
        return new ItemMatch("lt", name, value);
    }

    /**
     * Creates a {@code gt} matcher accepting any attribute name and value.
     *
     * @return {@code gt} matcher
     */
    public static ItemMatch $gt() {
        return $gt(null, ValueMatch.acceptAll);
    }

    /**
     * Creates a {@code gt} matcher accepting the given attribute name and any value.
     *
     * @param name attribute name
     * @return {@code gt} matcher
     */
    public static ItemMatch $gt(String name) {
        return $gt(name, ValueMatch.acceptAll);
    }

    /**
     * Creates a {@code gt} matcher accepting the given attribute name and value.
     *
     * @param name attribute name
     * @param value value predicate
     * @return {@code gt} matcher
     */
    public static ItemMatch $gt(String name, Predicate<IValue> value) {
        return new ItemMatch("gt", name, value);
    }

    /**
     * Creates a {@code le} matcher accepting any attribute name and value.
     *
     * @return {@code le} matcher
     */
    public static ItemMatch $le() {
        return $le(null, ValueMatch.acceptAll);
    }

    /**
     * Creates a {@code le} matcher accepting the given attribute name and any value.
     *
     * @param name attribute name
     * @return {@code le} matcher
     */
    public static ItemMatch $le(String name) {
        return $le(name, ValueMatch.acceptAll);
    }

    /**
     * Creates a {@code le} matcher accepting the given attribute name and value.
     *
     * @param name attribute name
     * @param value value predicate
     * @return {@code le} matcher
     */
    public static ItemMatch $le(String name, Predicate<IValue> value) {
        return new ItemMatch("le", name, value);
    }

    /**
     * Creates a {@code ge} matcher accepting any attribute name and value.
     *
     * @return {@code ge} matcher
     */
    public static ItemMatch $ge() {
        return $ge(null, ValueMatch.acceptAll);
    }

    /**
     * Creates a {@code ge} matcher accepting the given attribute name and any value.
     *
     * @param name attribute name
     * @return {@code ge} matcher
     */
    public static ItemMatch $ge(String name) {
        return $ge(name, ValueMatch.acceptAll);
    }

    /**
     * Creates a {@code ge} matcher accepting the given attribute name and value.
     *
     * @param name attribute name
     * @param value value predicate
     * @return {@code ge} matcher
     */
    public static ItemMatch $ge(String name, Predicate<IValue> value) {
        return new ItemMatch("ge", name, value);
    }

    /**
     * Creates an {@code in} matcher accepting any attribute name and value.
     *
     * @return {@code in} matcher
     */
    public static ItemMatch $in() {
        return $in(null, ValueMatch.acceptAll);
    }

    /**
     * Creates an {@code in} matcher accepting the given attribute name and any value.
     *
     * @param name attribute name
     * @return {@code in} matcher
     */
    public static ItemMatch $in(String name) {
        return $in(name, ValueMatch.acceptAll);
    }

    /**
     * Creates an {@code in} matcher accepting the given attribute name and value.
     *
     * @param name attribute name
     * @param value value predicate
     * @return {@code in} matcher
     */
    public static ItemMatch $in(String name, Predicate<IValue> value) {
        return new ItemMatch("in", name, value);
    }

    /**
     * Creates a {@code nin} matcher accepting any attribute name and value.
     *
     * @return {@code nin} matcher
     */
    public static ItemMatch $nin() {
        return $nin(null, ValueMatch.acceptAll);
    }

    /**
     * Creates a {@code nin} matcher accepting the given attribute name and any value.
     *
     * @param name attribute name
     * @return {@code nin} matcher
     */
    public static ItemMatch $nin(String name) {
        return $nin(name, ValueMatch.acceptAll);
    }

    /**
     * Creates a {@code nin} matcher accepting the given attribute name and value.
     *
     * @param name attribute name
     * @param value value predicate
     * @return {@code nin} matcher
     */
    public static ItemMatch $nin(String name, Predicate<IValue> value) {
        return new ItemMatch("nin", name, value);
    }

    /**
     * Creates a {@code like} matcher accepting any attribute name and value.
     *
     * @return {@code like} matcher
     */
    public static ItemMatch $like() {
        return $like(null, ValueMatch.acceptAll);
    }

    /**
     * Creates a {@code like} matcher accepting the given attribute name and any value.
     *
     * @param name attribute name
     * @return {@code like} matcher
     */
    public static ItemMatch $like(String name) {
        return $like(name, ValueMatch.acceptAll);
    }

    /**
     * Creates a {@code like} matcher accepting the given attribute name and value.
     *
     * @param name attribute name
     * @param value value predicate
     * @return {@code like} matcher
     */
    public static ItemMatch $like(String name, Predicate<IValue> value) {
        return new ItemMatch("like", name, value);
    }

    /**
     * Creates a {@code contains} matcher accepting any attribute name and value.
     *
     * @return {@code contains} matcher
     */
    public static ItemMatch contains() {
        return contains(null, ValueMatch.acceptAll);
    }

    /**
     * Creates a {@code contains} matcher accepting the given attribute name and any value.
     *
     * @param name attribute name
     * @return {@code contains} matcher
     */
    public static ItemMatch contains(String name) {
        return contains(name, ValueMatch.acceptAll);
    }

    /**
     * Creates a {@code contains} matcher accepting the given attribute name and value.
     *
     * @param name attribute name
     * @param value value predicate
     * @return {@code contains} matcher
     */
    public static ItemMatch contains(String name, Predicate<IValue> value) {
        return new ItemMatch("contains", name, value);
    }

    /**
     * Creates a {@code startsWith} matcher accepting any attribute name and value.
     *
     * @return {@code startsWith} matcher
     */
    public static ItemMatch startsWith() {
        return startsWith(null, ValueMatch.acceptAll);
    }

    /**
     * Creates a {@code startsWith} matcher accepting the given attribute name and any value.
     *
     * @param name attribute name
     * @return {@code startsWith} matcher
     */
    public static ItemMatch startsWith(String name) {
        return startsWith(name, ValueMatch.acceptAll);
    }

    /**
     * Creates a {@code startsWith} matcher accepting the given attribute name and value.
     *
     * @param name attribute name
     * @param value value predicate
     * @return {@code startsWith} matcher
     */
    public static ItemMatch startsWith(String name, Predicate<IValue> value) {
        return new ItemMatch("startsWith", name, value);
    }

    /**
     * Creates a value predicate requiring a minimum text length.
     *
     * @param len minimum accepted length
     * @return value predicate
     */
    public static ValueMatch minLength(int len) {
        return new ValueMatch() {
            /**
             * Accepts text of at least the configured length.
             *
             * @param s textual value
             * @return {@code true} when the length is sufficient
             */
            @Override
            public boolean test(String s) {
                return s.length() >= len;
            }
        };
    }

    /**
     * Creates an any-mode predicate over an {@code and} tree: it is satisfied when at least one
     * supplied condition matches some leaf of the tree.
     *
     * @param items conditions
     * @return tree predicate
     */
    @SafeVarargs
    public static Predicate<ITraverse> anyAnd(Predicate<ITraverse>... items) {
        return anyAnd(Arrays.asList(items));
    }

    /**
     * Creates an any-mode predicate over an {@code and} tree: it is satisfied when at least one
     * supplied condition matches some leaf of the tree.
     *
     * @param l conditions
     * @return tree predicate
     */
    public static Predicate<ITraverse> anyAnd(List<Predicate<ITraverse>> l) {
        return new TreeMatch("and", l, true);
    }

    /**
     * Creates an any-mode predicate over an {@code or} tree: it is satisfied when at least one
     * supplied condition matches some leaf of the tree.
     *
     * @param items conditions
     * @return tree predicate
     */
    @SafeVarargs
    public static Predicate<ITraverse> anyOr(Predicate<ITraverse>... items) {
        return anyOr(Arrays.asList(items));
    }

    /**
     * Creates an any-mode predicate over an {@code or} tree: it is satisfied when at least one
     * supplied condition matches some leaf of the tree.
     *
     * @param l conditions
     * @return tree predicate
     */
    public static Predicate<ITraverse> anyOr(List<Predicate<ITraverse>> l) {
        return new TreeMatch("or", l, true);
    }

    /**
     * Creates a matcher for the presence of an {@code and} operator.
     *
     * @return tree operator matcher
     */
    public static TreeOpMatch andTree() {
        return new TreeOpMatch("and");
    }

    /**
     * Creates a matcher for the presence of an {@code or} operator.
     *
     * @return tree operator matcher
     */
    public static TreeOpMatch orTree() {
        return new TreeOpMatch("or");
    }

    /**
     * Tells whether an element is an {@code and} tree containing all supplied items.
     *
     * @param items conditions
     * @return tree predicate
     */
    @SafeVarargs
    public static TreeMatch $and(Predicate<ITraverse>... items) {
        return $and(Arrays.asList(items));
    }

    /**
     * Tells whether an element is an {@code and} tree containing all supplied items.
     *
     * @param items conditions
     * @return tree predicate
     */
    public static TreeMatch $and(List<? extends Predicate<ITraverse>> items) {
        return new TreeMatch("and", new ArrayList<>(items), false);
    }

    /**
     * Tells whether an element is an {@code or} tree containing all supplied items.
     *
     * @param items conditions
     * @return tree predicate
     */
    @SafeVarargs
    public static TreeMatch $or(Predicate<ITraverse>... items) {
        return $or(Arrays.asList(items));
    }

    /**
     * Tells whether an element is an {@code or} tree containing all supplied items.
     *
     * @param items conditions
     * @return tree predicate
     */
    public static TreeMatch $or(List<? extends Predicate<ITraverse>> items) {
        return new TreeMatch("or", new ArrayList<>(items), false);
    }

    /**
     * Creates a predicate requiring that every flattened traverse node matches at least one of the
     * supplied conditions.
     *
     * @param tests conditions
     * @return traverse predicate
     */
    @SafeVarargs
    public static Predicate<ITraverse> anyOf(Predicate<ITraverse>... tests) {
        return anyOf(Arrays.asList(tests));
    }

    /**
     * Creates a predicate requiring that every flattened traverse node matches at least one of the
     * supplied conditions.
     *
     * @param tests conditions
     * @return traverse predicate
     */
    public static Predicate<ITraverse> anyOf(List<? extends Predicate<ITraverse>> tests) {
        return new Predicate<>() {
            /**
             * Requires every flattened node to match at least one condition.
             *
             * @param iTraverse traverse to test
             * @return {@code true} when the rule holds for every node
             */
            @Override
            public boolean test(ITraverse iTraverse) {
                return Flatten.flatten(iTraverse).stream()
                        .allMatch(tr ->
                                tests.stream().anyMatch(p -> p.test(tr)));
            }

            /**
             * Returns a debug representation of the conditions.
             *
             * @return debug text
             */
            @Override
            public String toString() {
                return "allOf(" + join(tests) + ")";
            }
        };
    }

    /**
     * Creates a predicate requiring every supplied condition to match somewhere in the flattened
     * traverse.
     *
     * @param tests conditions
     * @return traverse predicate
     */
    @SafeVarargs
    public static Predicate<ITraverse> allOf(Predicate<ITraverse>... tests) {
        return allOf(Arrays.asList(tests));
    }

    /**
     * Creates a predicate requiring every supplied condition to match somewhere in the flattened
     * traverse.
     *
     * @param tests conditions
     * @return traverse predicate
     */
    public static Predicate<ITraverse> allOf(List<? extends Predicate<ITraverse>> tests) {
        return new Predicate<>() {
            /**
             * Requires every condition to match somewhere in the flattened traverse.
             *
             * @param iTraverse traverse to test
             * @return {@code true} when all conditions match
             */
            @Override
            public boolean test(ITraverse iTraverse) {
                List<ITraverse> l = Flatten.flatten(iTraverse);
                return tests.stream()
                        .allMatch((Predicate<ITraverse> p) -> l.stream().anyMatch(t -> p.test(t)));
            }

            /**
             * Returns a debug representation of the conditions.
             *
             * @return debug text
             */
            @Override
            public String toString() {
                return "allOf(" + join(tests) + ")";
            }
        };
    }

    /**
     * Combines {@link #allOf(List)} over {@code all} with {@link #anyOf(List)} over {@code all} plus
     * {@code any}.
     *
     * @param all conditions that must all match
     * @param any additional conditions of which at least one must match
     * @return combined traverse predicate
     */
    public static Predicate<ITraverse> allAnyOf(List<? extends Predicate<ITraverse>> all,
                                                List<? extends Predicate<ITraverse>> any) {
        List<Predicate<ITraverse>> l = new ArrayList<>(all.size() + any.size());
        l.addAll(all);
        l.addAll(any);
        return allOf(all).and(anyOf(l));
    }

    /**
     * Requires {@code allOf(l)} and {@code anyOf(l)} over the same condition list.
     *
     * @param l conditions
     * @return combined traverse predicate
     */
    public static Predicate<ITraverse> exact(List<? extends Predicate<ITraverse>> l) {
        return allOf(l).and(anyOf(l));
    }

    /**
     * Removes {@code sort} and {@code select} operators from a traverse, leaving the query part.
     *
     * @param t traverse to filter
     * @return filtered traverse
     */
    public static ITraverse query(ITraverse t) {
        return new Perdicate() {
            /**
             * Accepts {@code sort} and {@code select} operators.
             *
             * @return {@code true} for query-clause operators
             */
            @Override
            protected boolean doAccept() {
                return forType("sort") || forType("select");
            }
        }.filter(t);
    }

    /**
     * Joins the string forms of conditions with commas.
     *
     * @param tests conditions to join
     * @return comma-separated string representation
     */
    private static String join(List<? extends Predicate<ITraverse>> tests) {
        return tests.stream()
                .map(String::valueOf)
                .collect(joining(","));
    }
}
