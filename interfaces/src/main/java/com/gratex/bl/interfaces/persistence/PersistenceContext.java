// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.persistence;

import com.gratex.bl.object.MapExt;
import lombok.Getter;
import lombok.Setter;

/**
 * Tracks the persistence state of a single entity within a batch or event operation.
 *
 * <p>Carries the entity, its database diff, delete flag and whether it has been cloned,
 * used by {@link EntityRepositoryExtension} to apply changes.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash</p>
 */
@Getter
@Setter
public class PersistenceContext {

    /** whether the entity was deep-cloned to allow safe diffing */
    private boolean cloned; // used to optimize deep clones

    /** current entity value */
    private MapExt entity;

    /** fields changed by the business logic since the last database write */
    private MapExt dbDiff;

    /** whether the entity is marked for deletion */
    private boolean delete;
}
