// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.security

import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.http.HttpContext
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import static org.junit.jupiter.api.Assertions.assertTrue
import static org.mockito.Mockito.mock
import static org.mockito.Mockito.when

/**
 * Behavior-pinning tests for {@link CorePermissionService}.
 *
 * Organized in member order; fixtures stay local because the suite is one-off.
 */
@CompileStatic
class CorePermissionServiceTest {

    // =====================================================================
    // hasPrivilege
    // =====================================================================

    @Test
    void hasPrivilegeAllowsNoUserModeWithoutACurrentUser() {
        TransactionContext tctx = mock(TransactionContext)
        when(tctx.getCurrentUser()).thenReturn(null)
        when(tctx.isNoUserMode()).thenReturn(true)
        when(tctx.getHttpContext()).thenReturn(mock(HttpContext))
        CorePermissionService service = new CorePermissionService()

        assertTrue(service.hasPrivilege(tctx, ['some.token'] as Iterable<String>))
    }
}
