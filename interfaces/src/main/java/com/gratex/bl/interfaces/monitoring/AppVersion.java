// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.monitoring;

/**
 * Provides the current application version string.
 *
 * <p>Implementations typically read the version from the build manifest or an environment
 * variable. The value is used by {@link VersionLookup} to detect whether a cluster rollout is
 * complete.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface AppVersion {

    /**
     * @return current application version string
     */
    String getVersion();
}
