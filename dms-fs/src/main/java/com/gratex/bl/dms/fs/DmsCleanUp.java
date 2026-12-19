// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.dms.fs;

/**
 * Marker interface for the document store clean-up job.
 *
 * <p>It exists only as a bean type for the {@code @ConditionalOnMissingBean} wiring in
 * {@link DmsConfig}; the actual scheduling and purge logic lives in {@link FsDmsCleanUp}.</p>
 */
public interface DmsCleanUp {
}
