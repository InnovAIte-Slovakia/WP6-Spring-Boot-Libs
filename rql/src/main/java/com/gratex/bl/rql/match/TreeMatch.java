// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.rql.match;

import com.gratex.rqlAntlr.model.IArgument;
import com.gratex.rqlAntlr.model.ICallOperator;
import com.gratex.rqlAntlr.model.INodeTree;
import com.gratex.rqlAntlr.model.ITraverse;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

import static java.util.stream.Collectors.joining;

/**
 * Predicate that evaluates a logical tree against a list of leaf conditions.
 *
 * <p>The tree is flattened into {@link TestNode} structures. Depending on {@code any}, either every
 * condition has to match somewhere in the tree ({@code any == false}) or at least one condition has
 * to match ({@code any == true}). The {@code op} field selects the logical operator whose items are
 * considered when the root carries a different logical operator.</p>
 */
@Getter
@RequiredArgsConstructor
public class TreeMatch implements Predicate<ITraverse> {

    /** Logical operator name ({@code and}/{@code or}) used when building the test tree. */
    private final String op;

    /** Leaf conditions to evaluate. */
    private final List<Predicate<ITraverse>> conds;

    /** Whether a single matching condition is sufficient. */
    private final boolean any;

    /**
     * A node of the flattened test tree that can be evaluated against a condition predicate.
     */
    public interface TestNode {

        /**
         * Evaluates this node against a condition predicate.
         *
         * @param t condition predicate
         * @return {@code true} when this node satisfies the condition
         */
        boolean test(Predicate<ITraverse> t);
    }

    /**
     * Leaf test node that evaluates a single traverse item against the condition predicate.
     */
    @RequiredArgsConstructor
    public static class TestTraverseNode implements TestNode {

        /** Traverse item to test. */
        private final ITraverse item;

        /**
         * {@inheritDoc}
         *
         * @param t condition predicate
         * @return the predicate result for the wrapped item
         */
        @Override
        public boolean test(Predicate<ITraverse> t) {
            return t.test(item);
        }
    }

    /**
     * Composite test node that requires every child to match the condition.
     */
    public static class TestAllNode implements TestNode {

        /** Child nodes. */
        private final List<TestNode> nodes = new ArrayList<>();

        /**
         * {@inheritDoc}
         *
         * @param t condition predicate
         * @return {@code true} when all children match
         */
        @Override
        public boolean test(Predicate<ITraverse> t) {
            return nodes.stream()
                    .allMatch(it -> it.test(t));
        }
    }

    /**
     * Composite test node that requires at least one child to match the condition.
     */
    public static class TestAnyNode implements TestNode {

        /** Child nodes. */
        private final List<TestNode> nodes = new ArrayList<>();

        /**
         * {@inheritDoc}
         *
         * @param t condition predicate
         * @return {@code true} when any child matches
         */
        @Override
        public boolean test(Predicate<ITraverse> t) {
            return nodes.stream()
                    .anyMatch(it -> it.test(t));
        }
    }

    /**
     * Tells whether every item of a node tree carries {@code op} (or no operator at all).
     *
     * @param tn node tree to inspect
     * @return {@code true} when all items match or have no operator
     */
    private boolean everyItemMatchesOp(INodeTree tn) {
        return tn.getItems().stream()
                .allMatch(it -> it.getOp() == null || Objects.equals(it.getOp().getName(), op));
    }

    /**
     * Collects test nodes from a node tree.
     *
     * @param items target list receiving collected test nodes
     * @param tn node tree to flatten
     */
    private void collect(List<TestNode> items, INodeTree tn) {
        if (everyItemMatchesOp(tn)) {
            for (INodeTree.Item i : tn.getItems()) {
                collectItem(items, i.getNode());
            }
            return;
        }
        // ak je to opacny kazda vetva musi obsahovat predikat
        TestAllNode tst = new TestAllNode();
        items.add(tst);
        for (INodeTree.Item i : tn.getItems()) {
            TestAnyNode n = new TestAnyNode();
            tst.nodes.add(n);
            collectItem(n.nodes, i.getNode());
        }
    }

    /**
     * Collects a single traverse item, recursing into node trees and logical call operators.
     *
     * @param items target list receiving collected test nodes
     * @param node traverse item to collect
     */
    private void collectItem(List<TestNode> items, ITraverse node) {
        if (node instanceof INodeTree tree) {
            collect(items, tree);
        } else if (node instanceof ICallOperator ca && isLogical(ca)) {
            collect(items, ca);
        } else {
            items.add(new TestTraverseNode(node));
        }
    }

    /**
     * Collects test nodes from a call operator.
     *
     * @param items target list receiving collected test nodes
     * @param ca call operator to flatten
     */
    private void collect(List<TestNode> items, ICallOperator ca) {
        if (Objects.equals(ca.getType().getName(), op)) {
            for (IArgument i : ca.getArguments()) {
                collectArgument(items, (ICallOperator) i);
            }
            return;
        }
        // ak je to opacny kazda vetva musi obsahovat predikat
        TestAllNode tst = new TestAllNode();
        items.add(tst);
        for (IArgument i : ca.getArguments()) {
            TestAnyNode n = new TestAnyNode();
            tst.nodes.add(n);
            collectArgument(n.nodes, (ICallOperator) i);
        }
    }

    /**
     * Collects a single call-operator argument, recursing when it is itself logical.
     *
     * @param items target list receiving collected test nodes
     * @param c call operator to collect
     */
    private void collectArgument(List<TestNode> items, ICallOperator c) {
        if (isLogical(c)) {
            collect(items, c);
        } else {
            items.add(new TestTraverseNode(c));
        }
    }

    /**
     * Tells whether a call operator is a logical {@code and}/{@code or}.
     *
     * @param ca call operator to inspect
     * @return {@code true} for logical operators
     */
    private static boolean isLogical(ICallOperator ca) {
        String name = ca.getType().getName();
        return "and".equals(name) || "or".equals(name);
    }

    /**
     * Flattens the traverse and evaluates the configured conditions against it.
     *
     * @param t traverse to test
     * @return {@code true} when the conditions are satisfied according to {@link #isAny()}
     */
    @Override
    public boolean test(ITraverse t) {
        List<TestNode> items = new ArrayList<>();

        if (t instanceof INodeTree tn) {
            collect(items, tn);
        } else if (t instanceof ICallOperator ca) {
            String name = ca.getType().getName();
            if ("and".equals(name) || "or".equals(name)) {
                collect(items, ca);
            } else {
                items.add(new TestTraverseNode(ca));
            }
        } else {
            items.add(new TestTraverseNode(t));
        }

        if (any) {
            return conds.stream()
                    .anyMatch(p -> items.stream().anyMatch(i -> i.test(p)));
        } else {
            return conds.stream()
                    .allMatch(p -> items.stream().anyMatch(i -> i.test(p)));
        }
    }

    /**
     * Returns a debug representation in the form {@code op(condition1,condition2,...)}.
     *
     * @return textual representation of this matcher
     */
    @Override
    public String toString() {
        String join = conds.stream()
                .map(String::valueOf)
                .collect(joining(","));

        return op + "(" + join + ")";
    }
}
