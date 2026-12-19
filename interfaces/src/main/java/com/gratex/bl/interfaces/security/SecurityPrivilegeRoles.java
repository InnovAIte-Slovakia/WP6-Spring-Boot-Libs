// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.security;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Security privilege that grants access to a fixed set of application groups (roles).
 *
 * <p>During privilege evaluation, {@link #test(List)} returns {@code true} when any of the
 * roles supplied by the caller is contained in this privilege's role set.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
@Getter
@Setter
@NoArgsConstructor // for serialization purposes
public class SecurityPrivilegeRoles extends SecurityPrivilege<List<String>> {

    /** Set of application groups that have rights to the privilege token. */
    private Set<String> roles;

    /**
     * @param token privilege token (e.g. {@code quote#create})
     * @param roles application groups granted this privilege
     */
    public SecurityPrivilegeRoles(String token, Collection<String> roles) {
        super(token);
        this.roles = new HashSet<>(roles);
    }

    /**
     * @param roles caller-supplied roles to test
     * @return {@code true} when any caller role is contained in this privilege's role set
     */
    @Override
    public boolean test(List<String> roles) {
        if (roles == null) {
            return false;
        }

        for (String role : roles) {
            if (this.roles.contains(role)) {
                return true;
            }
        }

        return false;
    }
}
