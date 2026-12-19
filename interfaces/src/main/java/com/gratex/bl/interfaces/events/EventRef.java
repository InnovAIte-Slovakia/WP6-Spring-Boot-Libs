// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.events;

import lombok.Getter;
import lombok.ToString;

import java.io.Serial;
import java.io.Serializable;
import java.util.Set;

/**
 * Immutable reference identifying the events to evaluate for a single handler bean.
 *
 * <p>The {@code beanName} selects the {@link RepositoryEventHandler} (and its event source
 * repository). In single mode each entity id is processed in its own scope; otherwise they are
 * processed in a single chunk. A non-empty {@code entityIds} set restricts evaluation to those
 * entities; an empty set targets none.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
@Getter
@ToString
public class EventRef implements Serializable {

    @Serial private static final long serialVersionUID = 1L;

    private final boolean singleMode;
    private final String beanName;
    private final Set<Object> entityIds;

    /**
     * Creates a reference for the given handler and entity ids.
     *
     * @param singleMode  whether each entity id is evaluated in its own scope
     * @param beanName    name of the handler bean to invoke
     * @param entityIds   entity ids whose events are referenced
     */
    public EventRef(boolean singleMode, String beanName, Set<Object> entityIds) {
        if (beanName == null || beanName.isEmpty()) {
            throw new IllegalArgumentException("beanName cannot be empty");
        }
        this.singleMode = singleMode;
        this.beanName = beanName;
        this.entityIds = entityIds;
    }
}
