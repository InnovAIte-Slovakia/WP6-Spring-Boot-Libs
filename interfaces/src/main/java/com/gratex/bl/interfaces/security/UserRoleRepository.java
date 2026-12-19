// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.security;

import com.gratex.bl.interfaces.persistence.EnumFullCacheRepository;
import com.gratex.bl.object.MapExt;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Repository for user-role entities, backed by an enum full cache.
 *
 * <p>Provides convenience methods for resolving the set of activities associated with a
 * collection of user-role ids by chaining through the role cache.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface UserRoleRepository extends EnumFullCacheRepository {

    /**
     * Extracts the {@code activities} list from a role entity.
     *
     * @param map role entity
     * @return activities list, or {@code null} when {@code map} is {@code null}
     */
    @SuppressWarnings("unchecked")
    default List<String> activities(MapExt map) {
        return map == null ? null : (List<String>) map.get("activities");
    }

    /**
     * Resolves the union of activities for the given role ids.
     *
     * @param userRoles collection of role entity ids
     * @return set of activities, empty when {@code userRoles} is {@code null} or empty
     */
    default Set<String> activities(Collection<String> userRoles) {
        if (userRoles == null) {
            return Collections.emptySet();
        }

        Set<String> result = new HashSet<>();
        for (String roleId : userRoles) {
            MapExt role = getByEntityId(roleId);
            List<String> list = activities(role);
            if (list != null) {
                result.addAll(list);
            }
        }
        return result;
    }
}
