// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.service;

import lombok.Getter;
import lombok.Setter;

/**
 * Options for entity delete and purge operations.
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
@Getter
@Setter
public class DeleteOptions extends CoreEntityOptions {

    /**
     * Login (user entity id) set on the transaction context for batch execution.
     * The user must exist in the user info repository but need not exist in LDAP.
     */
    private String runAs;

    /** When {@code false}, the security filter is skipped when the entity is loaded into memory. */
    private boolean securityFilter = true;
}
