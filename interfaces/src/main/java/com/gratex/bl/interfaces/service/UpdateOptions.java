// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.service;

import com.gratex.bl.interfaces.EntityContext;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.conversions.Bson;

import java.util.function.Consumer;

/**
 * Options for entity update operations.
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
@Getter
@Setter
@NoArgsConstructor
public class UpdateOptions extends CoreEntityOptions {

    /** Custom initialization closure called after the entity is loaded. */
    private Consumer<EntityContext> initialize;

    /** Custom failure closure to implement cleanup, called only on the primary entity when an exception occurs during processing. */
    private Consumer<EntityContext> failure;

    /** Custom merge transformation closure; when not provided, the default merge transformation is applied automatically. */
    private Consumer<EntityContext> merge;

    /** Projection applied when reading only the updated content, useful for large structured entities. */
    private Bson projection;

    /** Schema name overriding the default schema of the entity. */
    private String schemaName;

    /**
     * Login (user entity id) set on the transaction context for batch execution.
     * The user must exist in the user info repository but need not exist in LDAP.
     */
    private String runAs;

    /** Entity id saved to retrieve the proper original entity during inner updates. */
    private String subEntityId;

    /** When {@code false}, the security filter is skipped when the entity is loaded into memory. */
    private boolean securityFilter = true;

    public UpdateOptions(String applyAction) {
        this.set("applyAction", applyAction);
    }

    @Override
    public boolean isProjection() {
        return projection != null;
    }

    public UpdateOptions initialize(Consumer<EntityContext> closure) {
        this.initialize = closure;
        return this;
    }
}
