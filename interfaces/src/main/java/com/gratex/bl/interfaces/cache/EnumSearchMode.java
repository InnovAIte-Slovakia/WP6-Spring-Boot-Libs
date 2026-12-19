// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.cache;

/**
 * Search modes for selecting which version of a historical, time-versioned entity is visible.
 *
 * <p>The transaction time of the current call determines which versions are considered
 * current, past or future.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public enum EnumSearchMode {

    /**
     * Returns only the currently valid version of a historical record; past and future
     * versions are ignored. This is the default search mode.
     */
    Current,

    /**
     * Returns only the latest version valid in the past.
     */
    Past,

    /**
     * Returns only the first version valid in the future.
     */
    Future
}
