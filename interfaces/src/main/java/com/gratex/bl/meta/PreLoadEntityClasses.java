// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.meta;

import com.gratex.bl.model.EntityModel;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Spring component that precompiles the {@link IMeta} implementations of all entity classes at
 * startup.
 *
 * <p>It first selects the compiler (Groovy or Java) and then, unless Groovy is enabled, collects
 * the model classes and preloads them through {@link MetaCompiler#preload(List)}. Preloading moves
 * the expensive compilation out of the first request path.
 */
@Slf4j
@Component
public class PreLoadEntityClasses {

    /** Entity model beans whose root and nested classes are preloaded. */
    private final List<EntityModel> entityModels;
    /** Whether generated implementations are compiled with Groovy. */
    private final boolean useGroovy;

    /**
     * Creates the preloader.
     *
     * @param entityModels entity model beans available in the context
     * @param useGroovy    whether Groovy compilation is enabled
     *                     ({@code application.meta.compiler.groovy}, default {@code false})
     */
    public PreLoadEntityClasses(List<EntityModel> entityModels,
                                @Value("${application.meta.compiler.groovy:false}") boolean useGroovy) {
        this.entityModels = entityModels;
        this.useGroovy = useGroovy;
    }

    /**
     * Configures the compiler and preloads the entity meta implementations.
     *
     * <p>When Groovy is enabled the preload is skipped, because Groovy compilation is handled
     * lazily. Otherwise, the distinct entity classes are compiled in one batch and the elapsed time
     * is logged.
     */
    @PostConstruct
    public void init() {
        MetaCompiler.setUseGroovy(useGroovy);
        if (useGroovy) {
            log.info("Groovy meta compiler enabled; skipping class preload");
            return;
        }

        long start = System.nanoTime();
        Set<Class<? extends MapObject>> classes = collectEntityClasses(entityModels);
        if (!classes.isEmpty()) {
            MetaCompiler.preload(List.copyOf(classes));
        }
        log.info("Preloaded {} entity meta classes in {} ms", classes.size(), Duration.ofNanos(System.nanoTime() - start).toMillis());
    }

    /**
     * Collects the distinct entity classes of the given models: each model's root class and its
     * non-enum declared nested classes. Models without a root class are ignored.
     *
     * @param models entity models to inspect
     * @return the collected classes in insertion order
     */
    static Set<Class<? extends MapObject>> collectEntityClasses(List<EntityModel> models) {
        Set<Class<? extends MapObject>> result = new LinkedHashSet<>();
        for (EntityModel model : models) {
            Class<? extends MapObject> root = model.getModel().getJavaRootClass();
            if (root == null) {
                continue;
            }
            result.add(root);
            for (Class nested : root.getDeclaredClasses()) {
                if (!nested.isEnum()) {
                    result.add(nested);
                }
            }
        }
        return result;
    }
}
