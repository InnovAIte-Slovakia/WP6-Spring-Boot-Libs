// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.ranges;

import java.io.Serial;

/**
 * A {@link Range} with an associated weight, used for prioritized or weighted interval processing.
 *
 * <p>The weight determines the relative priority of processing this range compared to others.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public class WeightRange<T> extends Range<T> {

    @Serial private static final long serialVersionUID = 1L;

    private final int weight;

    /**
     * @param from   lower bound of the range
     * @param to     upper bound of the range
     * @param weight weight associated with this range
     */
    public WeightRange(T from, T to, int weight) {
        super(from, to);
        this.weight = weight;
    }

    /**
     * @return the weight of this range
     */
    public int weight() {
        return weight;
    }

    /**
     * @return textual representation in the form {@code Range(<from, to>/weight)}
     */
    @Override
    public String toString() {
        return "Range(<" + from + ", " + to + ">/" + weight + ")";
    }
}
