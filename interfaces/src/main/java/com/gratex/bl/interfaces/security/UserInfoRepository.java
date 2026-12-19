// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.security;

import com.gratex.bl.interfaces.persistence.EnumCacheRepository;
import com.gratex.bl.object.MapExt;
import com.mongodb.client.model.Filters;

import java.util.List;
import java.util.Map;

/**
 * Repository for user-info entities, backed by an enum cache.
 *
 * <p>Provides default accessors for extracting standard user-info properties (roles, login,
 * external flag, email, preferred language, locale, timezone, tenant list) from the entity
 * map, and for resolving a user's entity id by login.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface UserInfoRepository extends EnumCacheRepository {

    /**
     * Extracts the {@code roles} list from a user-info entity.
     *
     * @param map user-info entity
     * @return roles list, or {@code null} when {@code map} is {@code null}
     */
    default List<String> roles(MapExt map) {
        //in case of user info implementation as map we return default property for roles
        // if other field is used than specific project must override this implementation
        if (map == null) {
            return null;
        }
        return (List<String>) map.get("roles");
    }

    /**
     * Extracts the {@code login} from a user-info entity.
     *
     * @param map user-info entity
     * @return login name, or {@code null} when {@code map} is {@code null}
     */
    default String login(MapExt map) {
        if (map == null) {
            return null;
        }
        return (String) map.get("login");
    }

    /**
     * @param map user-info entity
     * @return {@code true} if the user is an external (non-local) user
     */
    default boolean isExternal(MapExt map) {
        if (map == null) {
            return false;
        }
        return Boolean.TRUE.equals(map.get("external"));
    }

    /**
     * Extracts the {@code email} from a user-info entity.
     *
     * @param map user-info entity
     * @return email address, or {@code null} when {@code map} is {@code null}
     */
    default String email(MapExt map) {
        if (map == null) {
            return null;
        }
        return (String) map.get("email");
    }

    /**
     * Extracts the {@code newPassword} from a user-info entity.
     *
     * @param map user-info entity
     * @return pending new password, or {@code null} when {@code map} is {@code null}
     */
    default String newPassword(MapExt map) {
        if (map == null) {
            return null;
        }
        return (String) map.get("newPassword");
    }

    /**
     * Extracts the {@code language} from a user-info entity.
     *
     * @param map user-info entity
     * @return preferred language, or {@code null} when {@code map} is {@code null}
     */
    default String language(MapExt map) {
        if (map == null) {
            return null;
        }
        return (String) map.get("language");
    }

    /**
     * Extracts the {@code locale} from a user-info entity.
     *
     * @param map user-info entity
     * @return preferred locale, or {@code null} when {@code map} is {@code null}
     */
    default String locale(MapExt map) {
        if (map == null) {
            return null;
        }
        return (String) map.get("locale");
    }


    /**
     * Extracts the {@code timeZone} from a user-info entity.
     *
     * @param map user-info entity
     * @return preferred time-zone id, or {@code null} when {@code map} is {@code null}
     */
    default String timeZone(MapExt map) {
        if (map == null) {
            return null;
        }
        return (String) map.get("timeZone");
    }

    /**
     * Finds the entity id (code) of the user identified by the given login.
     *
     * @param login user login name
     * @return entity id of the user, or {@code null} if no active user exists for the login
     */
    default String getCodeByLogin(String login) {
        MapExt result = find(Filters.eq("login", login)).first();
        return result != null ? (String) entityId(result) : null;
    }


    /**
     * Extracts the {@code tenants} list from a user-info entity.
     *
     * @param map user-info entity
     * @return list of allowed tenant codes, or {@code null} when {@code map} is {@code null}
     */
    default List<String> tenants(MapExt map) {
        if (map == null) {
            return null;
        }
        return (List<String>) map.get("tenants");
    }

    /**
     * Hook for custom user authorization beyond the default (which always permits).
     *
     * @param userInfo user-info entity to validate
     * @return {@code true} if the user is authorized
     */
    default boolean authorizeUser(MapExt userInfo) {
        return true;
    }

    /**
     * @return map of service-user login to user-info entity, or {@code null} when not applicable
     */
    default Map<String, MapExt> getServiceUsers() {
        return null;
    }
}
