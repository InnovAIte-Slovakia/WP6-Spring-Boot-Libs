// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.util;

import java.util.Map;

/**
 * Generates UML diagrams (PlantUML source) for model definitions.
 */
public interface UmlGenerator {

    /**
     * Generates UML for a single model.
     *
     * @param name  base name used for the generated diagram/entity
     * @param model model to render, typically a {@code DslObject}
     * @return map of diagram names to their PlantUML source text
     */
    Map generateModel(String name, Object model);

    /**
     * Generates UML for a collection of models.
     *
     * @param models models to render, typically a {@code List} of {@code DslObject}
     * @return map of diagram names to their PlantUML source text, or {@code null} when unsupported
     */
    Map generateModels(Object models);
}
