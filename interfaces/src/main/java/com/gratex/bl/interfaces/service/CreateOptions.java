// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.service;

import com.gratex.bl.interfaces.EntityContext;
import lombok.Getter;
import lombok.Setter;

import java.util.function.Consumer;

/**
 * Options for entity create operations.
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
@Getter
@Setter
public class CreateOptions extends CoreEntityOptions {

    /** Schema name overriding the default schema of the entity. */
    private String schemaName;

    /** Custom initialization closure called after the entity is loaded. */
    private Consumer<EntityContext> initialize;

    /**
     * Login (user entity id) set on the transaction context for batch execution.
     * The user must exist in the user info repository but need not exist in LDAP.
     */
    private String runAs;

    /** When {@code false}, the security filter is skipped when the entity is loaded into memory. */
    private boolean securityFilter = true;

    public CreateOptions initialize(Consumer<EntityContext> closure) {
        this.initialize = closure;
        return this;
    }
}
