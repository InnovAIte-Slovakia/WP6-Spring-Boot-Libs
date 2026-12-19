// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.security;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Maps a user login name to its entity code.
 *
 * <p>Used as a lightweight cache entry so that login-to-entityId resolution does not require
 * querying the full user info on every call.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginCode {

    /** User login name (lower-cased by the cache provider). */
    private String login;

    /** Entity id (code) of the user identified by {@link #login}. */
    private String code;
}
