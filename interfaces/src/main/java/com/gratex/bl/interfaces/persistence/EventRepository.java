// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.persistence;

import com.gratex.bl.interfaces.persistence.event.EntityEvent;

/**
 * Repository for entities that carry their own event queue.
 *
 * <p>Extends {@link EntityRepository} with methods to manage {@link EntityEvent} instances
 * stored on the entity itself.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash</p>
 */
public interface EventRepository extends EntityRepository {

    /**
     * Adds an event to the entity's event queue.
     *
     * @param event event to add
     * @return the added event
     */
    EntityEvent addEvent(EntityEvent event);

    /**
     * Removes an event from the entity's event queue.
     *
     * @param eventId id of the event to remove
     */
    void removeEvent(String eventId);
}
