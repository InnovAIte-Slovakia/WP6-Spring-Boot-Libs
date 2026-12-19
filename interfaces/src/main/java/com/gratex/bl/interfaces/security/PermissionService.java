// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.security;

import com.gratex.bl.interfaces.ExecutionContext;

/**
 * Service for authorization checks: tenant validation, role checks and privilege evaluation.
 *
 * <p>In a system without users (e.g. batch processing), tenant-less and user-less checks
 * may pass by default; see {@code CorePermissionService} for the standard implementation.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface PermissionService {

    /**
     * Fails when the current call has no tenant set.
     */
    void assertTenant();

    /**
     * @param roles role names to test
     * @return {@code true} if the current user has at least one of the given roles
     */
    boolean hasRole(String... roles);

    /**
     * Fails when the current user has none of the given roles.
     *
     * @param roles role names to require
     */
    void assertRole(String... roles);

    /**
     * @param tokens privilege tokens to test
     * @return {@code true} if user has at least one of given tokens
     */
    boolean hasPrivilege(String... tokens);

    /**
     * Throws unauthorized exception if current user has no tokens from given list.
     *
     * @param tokens list of tokens
     */
    void assertPrivilege(String... tokens);

    /**
     * @param tokens list of tokens
     * @return true if user has at least one of given tokens
     */
    boolean hasPrivilege(Iterable<String> tokens);

    /**
     * Throws unauthorized exception if current user has no tokens from given list.
     *
     * @param tokens list of tokens
     */
    void assertPrivilege(Iterable<String> tokens);

    /**
     * @param tokens list of tokens
     * @param ctx    execution context carrying the transaction context
     * @return true if the user identified by the context has at least one of given tokens
     */
    boolean hasPrivilege(ExecutionContext ctx, Iterable<String> tokens);
}
