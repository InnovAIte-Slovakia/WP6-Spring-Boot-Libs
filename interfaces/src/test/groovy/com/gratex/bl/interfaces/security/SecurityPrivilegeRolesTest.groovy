// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.security

import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import java.util.ArrayList
import java.util.HashSet
import java.util.List

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertNull
import static org.junit.jupiter.api.Assertions.assertThrows
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Behavior-pinning tests for {@link SecurityPrivilegeRoles}, in source member order.
 *
 * The class is a {@link java.util.function.Predicate} over requested roles; these tests pin the
 * match loop, case sensitivity, token storage and the defensive copy in the constructor.
 */
@CompileStatic
class SecurityPrivilegeRolesTest {

    // =====================================================================
    // constructor
    // =====================================================================

    @Test
    void constructorStoresTheToken() {
        SecurityPrivilegeRoles privilege = new SecurityPrivilegeRoles('quote#read', ['admin'])

        assertEquals('quote#read', privilege.getToken())
    }

    @Test
    void constructorCopiesTheGrantedRoles() {
        List<String> source = new ArrayList<>()
        source.add('admin')

        SecurityPrivilegeRoles privilege = new SecurityPrivilegeRoles('quote#read', source)
        source.add('user')

        assertEquals(new HashSet<String>(['admin']), privilege.getRoles())
    }

    @Test
    void defaultConstructorLeavesRolesUnset() {
        assertNull(new SecurityPrivilegeRoles().getRoles())
    }

    // =====================================================================
    // test(List<String>)
    // =====================================================================

    @Test
    void testReturnsTrueWhenAnyRequestedRoleIsGranted() {
        SecurityPrivilegeRoles privilege = new SecurityPrivilegeRoles('quote#read', ['admin', 'user'])

        assertTrue(privilege.test(['guest', 'user']))
    }

    @Test
    void testReturnsFalseWhenNoRequestedRoleIsGranted() {
        SecurityPrivilegeRoles privilege = new SecurityPrivilegeRoles('quote#read', ['admin', 'user'])

        assertFalse(privilege.test(['guest']))
    }

    @Test
    void testReturnsFalseForAnEmptyRequest() {
        SecurityPrivilegeRoles privilege = new SecurityPrivilegeRoles('quote#read', ['admin'])

        assertFalse(privilege.test([]))
    }

    @Test
    void testIsCaseSensitive() {
        SecurityPrivilegeRoles privilege = new SecurityPrivilegeRoles('quote#read', ['admin'])

        assertFalse(privilege.test(['ADMIN']))
    }

    @Test
    void testWithMissingRolesThrowsNullPointerException() {
        assertThrows(NullPointerException) {
            new SecurityPrivilegeRoles().test(['admin'])
        }
    }

    /**
     * QUIRK: Groovy {@code for-in} over {@code null} iterates zero times, so a null request is
     * treated as "no requested roles" and yields false instead of throwing; verified at runtime.
     */
    @Test
    void testWithNullRequestReturnsFalse() {
        SecurityPrivilegeRoles privilege = new SecurityPrivilegeRoles('quote#read', ['admin'])

        assertFalse(privilege.test(null))
    }
}
