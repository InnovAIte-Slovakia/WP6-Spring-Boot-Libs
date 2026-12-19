// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.ranges;

import com.gratex.bl.utils.Pair;

import java.util.Map;

/**
 * A {@link Pair} of two values that also supports pausing batch execution.
 *
 * <p>Extends {@link Pair} with a {@link Pause} delegate so batch steps can pause processing.
 * The pause behavior is injected via the constructor.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public class BatchCoordinator<L, R> extends Pair<L, R> implements Pause {

    private final Pause pause;

    /**
     * @param left  left component of the pair
     * @param right right component of the pair
     * @param pause delegate to notify on pause
     */
    public BatchCoordinator(L left, R right, Pause pause) {
        super(left, right);
        this.pause = pause;
    }

    /**
     * @param e     map entry whose key and value become the pair components
     * @param pause delegate to notify on pause
     */
    public BatchCoordinator(Map.Entry<L, R> e, Pause pause) {
        super(e);
        this.pause = pause;
    }

    /**
     * Delegates to the injected {@link Pause} to pause batch processing.
     */
    @Override
    public void pause() {
        pause.pause();
    }

}
