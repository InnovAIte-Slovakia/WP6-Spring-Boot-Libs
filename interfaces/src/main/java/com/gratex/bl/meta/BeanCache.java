// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.meta;

import com.gratex.bl.application.ApplicationEnvironment;
import com.gratex.bl.model.EntityModel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.UtilityClass;
import org.springframework.context.ApplicationContext;

import java.util.concurrent.ConcurrentHashMap;

/**
 * JVM-wide cache pairing an entity's Spring {@link EntityModel} bean with the {@link IMeta}
 * accessor generated for its concrete {@link MapObject} class.
 *
 * <p>{@link MapObject} instances are created with {@code new} (by generated entity constructors and
 * deserializers), so they cannot receive the model bean through normal dependency injection. This
 * cache is the bridge: on the first request for an entity class it resolves the {@link EntityModel}
 * from the current {@link ApplicationContext} and obtains the generated accessor from
 * {@link MetaCompiler}, then keeps the pair for the rest of the JVM's lifetime.
 *
 * <p>The cache is keyed by the concrete entity class. It is populated lazily and never evicted, so
 * a repeated lookup only performs a {@link ConcurrentHashMap} read.
 *
 * <p>Thread safety: reads are lock-free; first-time population is guarded by {@link #LOCK}.
 */
@UtilityClass
public class BeanCache {

    /** Cached (model bean, accessor) pairs, keyed by the concrete entity class. */
    private static final ConcurrentHashMap<Class<? extends MapObject>, IMetaEntityModel> METAS = new ConcurrentHashMap<>();

    /** Guards first-time population of {@link #METAS}. */
    private static final Object LOCK = new Object();

    /**
     * Immutable pair of the entity's model bean and the accessor generated for its Java class.
     */
    @RequiredArgsConstructor
    public static final class IMetaEntityModel {

        /** Spring bean describing the entity model (properties, paths, identifiers). */
        final EntityModel entityModel;

        /** Accessor implementation generated for the concrete entity class. */
        final IMeta<?> iMeta;
    }

    /**
     * Returns the cached (model, accessor) pair for the given entity class, resolving it on first
     * use.
     *
     * <p>The result is cached under {@code self}: the first model class used for a given entity
     * class wins, and later calls only read {@link #METAS}.
     *
     * @param self concrete {@link MapObject} class whose accessors are needed
     * @param tc   {@link EntityModel} bean class to resolve from the current application context
     * @return the cached or newly resolved pair
     * @throws IllegalStateException when no application context is available, or when the model
     *                               bean or accessor cannot be resolved
     */
    public static IMetaEntityModel meta(Class<? extends MapObject> self,
                                        Class<? extends EntityModel> tc) {
        IMetaEntityModel m = METAS.get(self);
        if (m == null) {
            synchronized (LOCK) {
                m = METAS.get(self);
                if (m == null) {
                    m = resolve(self, tc);
                    METAS.put(self, m);
                }
            }
        }
        return m;
    }

    /**
     * Resolves the model bean and the generated accessor for an entity class.
     *
     * <p>This performs the expensive work (Spring bean lookup and, possibly, meta generation and
     * compilation) and is called while holding {@link #LOCK}, so it runs exactly once per class.
     *
     * @param self concrete entity class
     * @param tc   entity model bean class
     * @return a new, not-yet-cached pair
     * @throws IllegalStateException when the application context is unavailable, or when the model
     *                               bean or accessor cannot be resolved
     */
    private static IMetaEntityModel resolve(Class<? extends MapObject> self,
                                            Class<? extends EntityModel> tc) {
        ApplicationContext context = ApplicationEnvironment.getApplicationContext();
        if (context == null) {
            throw new IllegalStateException("ApplicationContext is not available while resolving " + self.getName());
        }
        try {
            EntityModel em = context.getBean(tc);
            IMeta im = MetaCompiler.meta(self);
            return new IMetaEntityModel(em, im);
        } catch (Exception ex) {
            throw new IllegalStateException("cannot resolve model " + tc.getName() + " for " + self.getName(), ex);
        }
    }
}
