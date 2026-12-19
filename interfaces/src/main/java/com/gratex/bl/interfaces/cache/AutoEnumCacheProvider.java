// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.cache;

/**
 * Marker interface for enum-cache providers that are automatically registered with the
 * {@link EnumCacheService} at startup.
 *
 * <p>Implementations are discovered via Spring's {@code @Autowired(required = false) List}
 * injection rather than being registered manually.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 *
 * @param <T> entity type
 */
public interface AutoEnumCacheProvider<T> extends EnumCacheProvider<T> {
}
