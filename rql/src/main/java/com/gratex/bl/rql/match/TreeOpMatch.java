// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.rql.match;

import com.gratex.rqlAntlr.model.IArgument;
import com.gratex.rqlAntlr.model.ICallOperator;
import com.gratex.rqlAntlr.model.INodeTree;
import com.gratex.rqlAntlr.model.ITraverse;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Objects;
import java.util.function.Predicate;

/**
 * Predicate telling whether a traverse tree contains a logical operator ({@code and}/{@code or})
 * matching a fixed name.
 */
@Getter
@RequiredArgsConstructor
public class TreeOpMatch implements Predicate<ITraverse> {

    /** Logical operator name to look for. */
    private final String op;

    /**
     * Tests a node tree by scanning its items recursively.
     *
     * @param tn node tree to test
     * @return {@code true} when the tree carries the operator or a child contains it
     */
    public boolean test(INodeTree tn) {
        if (tn.getItems().size() > 1 && Objects.equals(tn.getItems().get(1).getOp().getName(), op)) {
            return true;
        }
        for (INodeTree.Item i : tn.getItems()) {
            if (test(i.getNode())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Tests a call operator by comparing its type and scanning its arguments recursively.
     *
     * @param ca call operator to test
     * @return {@code true} when the operator matches or an argument contains it
     */
    public boolean test(ICallOperator ca) {
        if (Objects.equals(ca.getType().getName(), op)) {
            return true;
        }
        for (IArgument i : ca.getArguments()) {
            if (i instanceof ITraverse && test((ITraverse) i)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Tests an arbitrary traverse node, dispatching on its concrete kind.
     *
     * @param t node to test
     * @return {@code true} when the node tree or call operator contains the operator
     */
    @Override
    public boolean test(ITraverse t) {
        if (t instanceof INodeTree tn) {
            return test(tn);
        } else if (t instanceof ICallOperator ca) {
            return test(ca);
        }
        return false;
    }
}
