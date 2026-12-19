// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.util;

import lombok.experimental.UtilityClass;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.nodes.Tag;
import org.yaml.snakeyaml.representer.Represent;
import org.yaml.snakeyaml.representer.Representer;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Utility class for serializing and deserializing YAML using SnakeYAML.
 *
 * <p>SnakeYAML is available as a transitive dependency of {@code spring-boot-starter}
 * and requires no additional dependency declaration.
 *
 * <p>{@code java.time} types ({@link LocalDateTime}, {@link LocalDate}, {@link LocalTime},
 * {@link OffsetDateTime}, {@link ZonedDateTime}) are serialized as ISO-8601 strings
 * via a custom {@link Representer}, since SnakeYAML has no built-in support for them.
 *
 * <p>Usage:
 * <pre>
 *   Map&lt;String, Object&gt; data = new LinkedHashMap&lt;&gt;();
 *   data.put("policyNumber", "3110022449");
 *   data.put("received", LocalDateTime.now());
 *
 *   String yaml = YamlUtils.toYaml(data);
 *   Map&lt;String, Object&gt; map = YamlUtils.fromYaml(yaml);
 * </pre>
 */
@UtilityClass
public class YamlUtils {

    /**
     * Custom SnakeYAML {@link Representer} that converts {@code java.time} types
     * to plain ISO-8601 strings so they are emitted as readable scalar values
     * rather than tagged Java-object representations.
     */
    private static class JavaTimeRepresenter extends Representer {

        /**
         * Creates a representer that emits {@code java.time} values as ISO-8601 strings.
         *
         * @param options dumper options shared with the owning {@link Yaml} instance
         */
        JavaTimeRepresenter(DumperOptions options) {
            super(options);
            Represent asString = data -> representScalar(Tag.STR, data.toString());
            representers.put(LocalDateTime.class, asString);
            representers.put(LocalDate.class, asString);
            representers.put(LocalTime.class, asString);
            representers.put(OffsetDateTime.class, asString);
            representers.put(ZonedDateTime.class, asString);
        }
    }

    /**
     * Serializes a {@link Map} to a YAML string.
     *
     * <p>The output uses block style (one key per line) and omits the leading
     * {@code ---} document-start marker for readability.
     * {@code java.time} values are rendered as ISO-8601 strings.
     *
     * @param data the map to serialize; {@code null} returns an empty string
     * @return YAML representation of the map
     */
    public static String toYaml(Map<String, Object> data) {
        if (data == null) {
            return "";
        }

        DumperOptions options = new DumperOptions();
        options.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
        options.setPrettyFlow(true);
        options.setExplicitStart(false);

        Yaml yaml = new Yaml(new JavaTimeRepresenter(options), options);
        return yaml.dump(data);
    }

    /**
     * Deserializes a YAML string into a {@link Map}.
     *
     * @param yamlText the YAML string to parse; {@code null} or blank returns an empty map
     * @return parsed map, or an empty map when the input is blank or does not contain a mapping
     */
    @SuppressWarnings("unchecked")
    public static Map<String, Object> fromYaml(String yamlText) {
        if (yamlText == null || yamlText.trim().isEmpty()) {
            return new LinkedHashMap<>();
        }

        Yaml yaml = new Yaml();
        Object parsed = yaml.load(yamlText);
        if (parsed instanceof Map) {
            return (Map<String, Object>) parsed;
        }
        return new LinkedHashMap<>();
    }
}
