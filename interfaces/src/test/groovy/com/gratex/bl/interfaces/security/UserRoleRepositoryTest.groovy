// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.security

import com.gratex.bl.dsl.DslObject
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import java.lang.reflect.InvocationHandler
import java.lang.reflect.Method
import java.lang.reflect.Proxy
import java.util.Collection
import java.util.HashSet
import java.util.LinkedHashMap
import java.util.List
import java.util.Map
import java.util.Set

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertNull
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Behavior-pinning tests for {@link UserRoleRepository}, in source member order.
 *
 * The repository is an interface with default methods over {@code EnumFullCacheRepository};
 * the tests provide a JDK proxy host that answers {@code getByEntityId} and executes the
 * interface default methods through {@link InvocationHandler#invokeDefault}.
 */
@CompileStatic
class UserRoleRepositoryTest {

    // =====================================================================
    // activities(MapExt)
    // =====================================================================

    @Test
    void activitiesFromAMapReturnsTheStoredList() {
        UserRoleRepository self = proxy(new LinkedHashMap<Object, MapExt>())

        List<String> activities = mapActivities(self, entityWithActivities(['read', 'write']))

        assertEquals(['read', 'write'], activities)
    }

    @Test
    void activitiesFromAMapWithoutTheKeyReturnsNull() {
        UserRoleRepository self = proxy(new LinkedHashMap<Object, MapExt>())

        List<String> activities = mapActivities(self, entityWithActivities(null))

        assertNull(activities)
    }

    @Test
    void activitiesFromAMissingEntityReturnsNull() {
        UserRoleRepository self = proxy(new LinkedHashMap<Object, MapExt>())

        List<String> activities = mapActivities(self, null)

        assertNull(activities)
    }

    // =====================================================================
    // activities(Collection<String>)
    // =====================================================================

    @Test
    void activitiesForRolesAggregatesEveryResolvedRole() {
        Map<Object, MapExt> byId = new LinkedHashMap<>()
        byId.put('r1', entityWithActivities(['read', 'write']))
        byId.put('r2', entityWithActivities(['approve']))
        UserRoleRepository self = proxy(byId)

        Set<String> activities = roleActivities(self, ['r1', 'r2'])

        assertEquals(new HashSet<String>(['read', 'write', 'approve']), activities)
    }

    @Test
    void activitiesForRolesSkipsUnknownRoles() {
        Map<Object, MapExt> byId = new LinkedHashMap<>()
        byId.put('r1', entityWithActivities(['read']))
        UserRoleRepository self = proxy(byId)

        Set<String> activities = roleActivities(self, ['r1', 'missing'])

        assertEquals(new HashSet<String>(['read']), activities)
    }

    @Test
    void activitiesForRolesSkipsEntitiesWithoutActivities() {
        Map<Object, MapExt> byId = new LinkedHashMap<>()
        byId.put('r1', entityWithActivities(null))
        UserRoleRepository self = proxy(byId)

        Set<String> activities = roleActivities(self, ['r1'])

        assertTrue(activities.isEmpty())
    }

    @Test
    void activitiesForAnEmptyRoleCollectionIsEmpty() {
        UserRoleRepository self = proxy(new LinkedHashMap<Object, MapExt>())

        Set<String> activities = roleActivities(self, [])

        assertTrue(activities.isEmpty())
    }

    // =====================================================================
    // local fixtures
    // =====================================================================

    private static MapExt entityWithActivities(List<String> activities) {
        MapExt entity = new MapExt((DslObject) null)
        if (activities != null) {
            entity.put('activities', activities)
        }
        entity
    }

    private static UserRoleRepository proxy(Map<Object, MapExt> byId) {
        InvocationHandler handler = { Object proxy, Method method, Object[] args ->
            String name = method.getName()
            if (name == 'getByEntityId') {
                return byId.get(args[0])
            }
            if (name == 'equals') {
                return proxy === args[0]
            }
            if (name == 'hashCode') {
                return System.identityHashCode(proxy)
            }
            if (name == 'toString') {
                return 'UserRoleRepositoryProbe'
            }
            if (method.isDefault()) {
                return InvocationHandler.invokeDefault(proxy, method, args)
            }
            throw new UnsupportedOperationException(name)
        } as InvocationHandler
        (UserRoleRepository) Proxy.newProxyInstance(
                UserRoleRepository.class.getClassLoader(),
                [UserRoleRepository] as Class[],
                handler)
    }

    private static List<String> mapActivities(UserRoleRepository self, MapExt entity) {
        (List<String>) self.activities(entity)
    }

    private static Set<String> roleActivities(UserRoleRepository self, Collection<String> roles) {
        (Set<String>) self.activities(roles)
    }
}
