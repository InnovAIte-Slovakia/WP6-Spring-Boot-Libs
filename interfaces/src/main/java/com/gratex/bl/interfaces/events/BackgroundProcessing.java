// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.events;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Flag controlling whether background (event/batch) processing is enabled.
 *
 * <p>Batch code calls {@link #process()} to decide whether to proceed; when disabled the call
 * returns {@code false} and processing is skipped (e.g. in a debug environment). The single
 * instance is registered in {@link #register()} during startup.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
@Component
public class BackgroundProcessing {

    /** the singleton set during {@link #register()}; may be {@code null} before startup */
    private static volatile BackgroundProcessing instance = null;

    /** whether background processing is disabled */
    private final boolean disabled;

    /**
     * @param disabled whether background processing is disabled
     */
    public BackgroundProcessing(@Value("${application.debug.batch.disable:false}") boolean disabled) {
        this.disabled = disabled;
    }

    /**
     * Stores this instance as the singleton for static access.
     */
    @PostConstruct
    public void register() {
        instance = this;
    }

    /**
     * @return {@code true} when background processing is allowed
     */
    public static boolean process() {
        BackgroundProcessing current = instance;
        if (current == null) {
            return true;
        }
        return !current.disabled;
    }

    /**
     * @return {@code true} when background processing is disabled
     */
    public boolean disabled() {
        return disabled;
    }

    /**
     * Lifecycle hook for subclasses or framework extension; currently a no-op.
     */
    public void init() {
    }
}
