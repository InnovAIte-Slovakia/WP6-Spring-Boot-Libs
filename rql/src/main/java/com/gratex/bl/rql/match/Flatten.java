// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.rql.match;

import com.gratex.rqlAntlr.model.IArgument;
import com.gratex.rqlAntlr.model.ICallOperator;
import com.gratex.rqlAntlr.model.INodeTree;
import com.gratex.rqlAntlr.model.ITraverse;
import lombok.experimental.UtilityClass;

import java.util.ArrayList;
import java.util.List;

/**
 * Flattens a traverse tree into a list of leaf nodes.
 *
 * <p>Node trees and logical {@code and}/{@code or} call operators are traversed recursively; every
 * other node is collected as a leaf.</p>
 */
@UtilityClass
public class Flatten {

    /**
     * Recursively appends the leaves of a traverse node to a target list.
     *
     * @param t node to flatten
     * @param l target list receiving leaf nodes
     */
    private static void doFlatten(ITraverse t, List<ITraverse> l) {
        if (t instanceof INodeTree tn) {
            for (INodeTree.Item n : tn.getItems()) {
                doFlatten(n.getNode(), l);
            }
        } else if (t instanceof ICallOperator ca) {
            String name = ca.getType().getName();
            if ("and".equals(name) || "or".equals(name)) {
                for (IArgument a : ca.getArguments()) {
                    doFlatten((ICallOperator) a, l);
                }
            } else {
                l.add(t);
            }
        } else {
            l.add(t);
        }
    }

    /**
     * Flattens a traverse node into a new list of leaf nodes.
     *
     * @param t node to flatten
     * @return leaf nodes in traversal order
     */
    public static List<ITraverse> flatten(ITraverse t) {
        List<ITraverse> l = new ArrayList<>();
        doFlatten(t, l);
        return l;
    }
}
