// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.meta;

import lombok.experimental.UtilityClass;

import java.util.Map;
import java.util.function.Function;

import static java.util.stream.Collectors.joining;

/**
 * Generates the Java source of the {@link IMeta} implementations used by the metadata layer.
 *
 * <p>The generated text is compiled at runtime - by javac or, when Groovy compilation is enabled,
 * by a {@link groovy.lang.GroovyClassLoader} - so its content (every literal, cast and
 * {@link #typeName(String) type-name} conversion) is the contract; whitespace is not part of it.
 */
@UtilityClass
public class MetaTemplate {

    /**
     * Maps a supported binary type name to its {@code MetaConversion} method.
     *
     * <p>Keys are matched against the raw binary name ({@code Class#getTypeName()}), not the
     * normalized {@link #typeName(String)} form, so nested classes never match and fall through
     * to the cast branch.
     *
     * <p>{@code Map.of} accepts at most 10 pairs; switch to {@code Map.ofEntries} when this map
     * grows beyond that.
     */
    private static final Map<String, String> CONVERTERS = Map.of(
            "java.math.BigDecimal", "toBigDecimal",
            "java.math.BigInteger", "toBigInteger",
            "java.lang.Long",       "toLong",
            "java.lang.Integer",    "toInteger",
            "java.lang.Short",      "toShort",
            "java.lang.Byte",       "toByte",
            "java.lang.Float",      "toFloat",
            "java.lang.Double",     "toDouble",
            "java.lang.String",     "toString"
    );

    /**
     * Converts a binary (nested-class) type name to its source form.
     *
     * @param t binary type name
     * @return the type name with every {@code '$'} replaced by {@code '.'}
     * @throws NullPointerException when {@code t} is {@code null}
     */
    public static String typeName(String t) {
        return t.replace('$', '.');
    }

    /**
     * Renders a value so that it can be assigned to a property of the given type.
     *
     * <p>Known boxed and {@link java.math} types, plus {@link String}, go through the matching
     * {@code MetaConversion} helper; every other type gets an explicit cast. The converter is
     * looked up by the raw binary name, while the cast uses the normalized type name.
     *
     * @param t     binary type name of the target property
     * @param value source expression of the value
     * @return the source expression of the converted value
     * @throws NullPointerException when {@code t} is {@code null}
     */
    public static String typeName(String t, String value) {
        String tpe = typeName(t);
        String converter = CONVERTERS.get(t); // raw binary name, not the normalized tpe
        return converter == null
                ? "(" + tpe + ") " + value
                : "com.gratex.bl.meta.MetaConversion." + converter + "(" + value + ")";
    }

    /**
     * Generates the Java source of an {@link IMeta} implementation for the given entity class.
     *
     * @param classNm simple name of the generated class, emitted in package
     *                {@code com.gratex.bl.meta.impl}
     * @param tpe     entity class the generated implementation is bound to
     * @param props   property name to accessor pair
     * @return the generated Java source
     */
    public static String template(String classNm, Class<?> tpe, Map<String, MetaCompiler.GetSet> props) {
        String t = typeName(tpe.getName());
        return String.join(
                "",
                header(classNm, t),
                propertiesMethod(t, props),
                getValueMethod(t, props),
                setValueMethod(t, props),
                replaceMethod(t, props),
                replaceIfMethod(t, props),
                putIfAbsentMethod(t, props),
                computeIfAbsentMethod(t, props),
                computeIfPresentMethod(t, props),
                computeMethod(t, props),
                mergeMethod(t, props),
                sizeMethod(t, props),
                isEmptyMethod(t, props),
                clearMethod(t, props),
                containsValueMethod(t, props),
                removeMethod(t, props),
                forEachMethod(t, props),
                replaceAllMethod(t, props),
                "}\n"
        );
    }

    /**
     * Emits the package declaration, the {@link IMeta} import and the class header.
     *
     * @param classNm simple name of the generated class
     * @param t       source form of the entity type
     * @return the class header source
     */
    private static String header(String classNm, String t) {
        return """
                package com.gratex.bl.meta.impl;
                
                import com.gratex.bl.meta.IMeta;
                
                public class %s implements IMeta<%s> {
                """.formatted(classNm, t);
    }

    /**
     * Emits the {@code properties} method, which returns the modelled keys followed by the non-null
     * additional keys.
     *
     * @param t     source form of the entity type
     * @param props property to accessor pairs
     * @return the method source
     */
    private static String propertiesMethod(String t, Map<String, MetaCompiler.GetSet> props) {
        return """
                    @Override
                    public String[] properties(%1$s t) {
                        String[] p = new String[]{
                            %2$s
                        };
                        java.util.LinkedHashMap<String, Object> m = t.getAdditionalProperties();
                        if (m == null || m.isEmpty()) return p;
                
                        java.util.ArrayList<String> l = new java.util.ArrayList<String>(m.size());
                        for (java.util.Map.Entry<String, Object> e : m.entrySet()) {
                            if (e.getValue() != null) l.add(e.getKey());
                        }
                        String[] w = l.toArray(new String[0]);
                
                        String[] result = java.util.Arrays.copyOf(p, p.length + w.length);
                        System.arraycopy(w, 0, result, p.length, w.length);
                        return result;
                    }
                """.formatted(t, keys(props));
    }

    /**
     * Emits the {@code getValue} method, which returns the modelled getter value or falls back to
     * the additional-property map.
     *
     * @param t     source form of the entity type
     * @param props property to accessor pairs
     * @return the method source
     */
    private static String getValueMethod(String t, Map<String, MetaCompiler.GetSet> props) {
        return """
                    @Override
                    public Object getValue(%1$s t, String property) {
                        Object ret = null;
                        switch (property) {
                            %2$s
                        }
                
                        if (ret != null) return ret;
                
                        java.util.LinkedHashMap<String, Object> m = t.getAdditionalProperties();
                        if (m == null) return null;
                
                        return m.get(property);
                    }
                """.formatted(t, cases(props, e -> """
                case "%s": {
                    ret = t.%s();
                    break;
                }""".formatted(e.getKey(), getter(e.getValue()))));
    }

    /**
     * Emits the {@code setValue} method, which converts the value and passes it to the modelled
     * setter, or stores it as an additional property.
     *
     * @param t     source form of the entity type
     * @param props property to accessor pairs
     * @return the method source
     */
    private static String setValueMethod(String t, Map<String, MetaCompiler.GetSet> props) {
        return """
                    @Override
                    public void setValue(%1$s t, String property, Object value) {
                        switch (property) {
                            %2$s
                        }
                        t.setAdditionalProperty(property, value);
                    }
                """.formatted(t, cases(props, e -> {
            String pt = setterType(e.getValue());
            return """
                    case "%s": {
                        t.%s(%s);
                        return;
                    }""".formatted(e.getKey(), setter(e.getValue()), typeName(pt, "value"));
        }));
    }

    /**
     * Emits the {@code replace(t, property, value)} method, which returns the previous value and
     * stores the new one.
     *
     * @param t     source form of the entity type
     * @param props property to accessor pairs
     * @return the method source
     */
    private static String replaceMethod(String t, Map<String, MetaCompiler.GetSet> props) {
        return """
                    @Override
                    public Object replace(%1$s t, String property, Object value) {
                        switch (property) {
                            %2$s
                        }
                        return t.setAdditionalProperty(property, value);
                    }
                """.formatted(t, cases(props, e -> {
            String pt = setterType(e.getValue());
            return """
                    case "%s": {
                        %s a = t.%s();
                        t.%s(%s);
                        return a;
                    }""".formatted(e.getKey(), typeName(pt), getter(e.getValue()), setter(e.getValue()), typeName(pt, "value"));
        }));
    }

    /**
     * Emits the boolean {@code replace(t, property, oldValue, newValue)} method, which stores the
     * new value only when the current value equals {@code oldValue}.
     *
     * @param t     source form of the entity type
     * @param props property to accessor pairs
     * @return the method source
     */
    private static String replaceIfMethod(String t, Map<String, MetaCompiler.GetSet> props) {
        return """
                    @Override
                    public boolean replace(%1$s t, String property, Object oldValue, Object newValue) {
                        switch (property) {
                            %2$s
                        }
                
                        java.util.LinkedHashMap<String, Object> m = t.getAdditionalProperties();
                        if (m == null) return false;
                
                        Object a = m.get(property);
                        if (java.util.Objects.equals(oldValue, a)) {
                            m.put(property, newValue);
                            return true;
                        }
                        return false;
                    }
                """.formatted(t, cases(props, e -> {
            String pt = setterType(e.getValue());
            return """
                    case "%s": {
                        %s a = t.%s();
                        if (java.util.Objects.equals(oldValue, a)) {
                            t.%s(%s);
                            return true;
                        }
                        return false;
                    }""".formatted(e.getKey(), typeName(pt), getter(e.getValue()), setter(e.getValue()), typeName(pt, "newValue"));
        }));
    }

    /**
     * Emits the {@code putIfAbsent} method, which stores the value only when the property is
     * absent and returns the current value.
     *
     * @param t     source form of the entity type
     * @param props property to accessor pairs
     * @return the method source
     */
    private static String putIfAbsentMethod(String t, Map<String, MetaCompiler.GetSet> props) {
        return """
                    @Override
                    public Object putIfAbsent(%1$s t, String property, Object value) {
                        switch (property) {
                            %2$s
                        }
                
                        java.util.LinkedHashMap<String, Object> m = t.getAdditionalProperties();
                        if (m == null) {
                            t.setAdditionalProperty(property, value);
                            return null;
                        }
                
                        Object a = m.get(property);
                        if (a == null) {
                            m.put(property, value);
                        }
                        return a;
                    }
                """.formatted(t, cases(props, e -> {
            String pt = setterType(e.getValue());
            return """
                    case "%s": {
                        %s a = t.%s();
                        if (a == null) {
                            t.%s(%s);
                            return null;
                        }
                        return a;
                    }""".formatted(e.getKey(), typeName(pt), getter(e.getValue()), setter(e.getValue()), typeName(pt, "value"));
        }));
    }

    /**
     * Emits the {@code computeIfAbsent} method, which computes and stores a value when the property
     * is absent.
     *
     * @param t     source form of the entity type
     * @param props property to accessor pairs
     * @return the method source
     */
    private static String computeIfAbsentMethod(String t, Map<String, MetaCompiler.GetSet> props) {
        return """
                    @Override
                    public Object computeIfAbsent(%1$s t, String property, java.util.function.Function<? super String, ?> mappingFunction) {
                        switch (property) {
                            %2$s
                        }
                
                        java.util.LinkedHashMap<String, Object> m = t.getAdditionalProperties();
                        if (m == null) {
                            Object a = mappingFunction.apply(property);
                            t.setAdditionalProperty(property, a);
                            return a;
                        }
                
                        Object a = m.get(property);
                        if (a == null) {
                            a = mappingFunction.apply(property);
                            m.put(property, a);
                        }
                        return a;
                    }
                """.formatted(t, cases(props, e -> {
            String pt = setterType(e.getValue());
            return """
                    case "%s": {
                        %s a = t.%s();
                        if (a == null) {
                            a = (%s);
                            t.%s(a);
                        }
                        return a;
                    }""".formatted(e.getKey(), typeName(pt), getter(e.getValue()), typeName(pt, "mappingFunction.apply(property)"), setter(e.getValue()));
        }));
    }

    /**
     * Emits the {@code computeIfPresent} method, which recomputes and stores the value when the
     * property is present.
     *
     * @param t     source form of the entity type
     * @param props property to accessor pairs
     * @return the method source
     */
    private static String computeIfPresentMethod(String t, Map<String, MetaCompiler.GetSet> props) {
        return """
                    @Override
                    public Object computeIfPresent(%1$s t, String property, java.util.function.BiFunction<? super String, ? super Object, ?> f) {
                        switch (property) {
                            %2$s
                        }
                
                        java.util.LinkedHashMap<String, Object> m = t.getAdditionalProperties();
                        if (m == null) return null;
                
                        Object a = m.get(property);
                        if (a != null) {
                            a = f.apply(property, a);
                            m.put(property, a);
                        }
                        return a;
                    }
                """.formatted(t, cases(props, e -> {
            String pt = setterType(e.getValue());
            return """
                    case "%s": {
                        %s a = t.%s();
                        if (a != null) {
                            a = %s;
                            t.%s(a);
                        }
                        return a;
                    }""".formatted(e.getKey(), typeName(pt), getter(e.getValue()), typeName(pt, "f.apply(property, a)"), setter(e.getValue()));
        }));
    }

    /**
     * Emits the {@code compute} method, which recomputes and stores the value regardless of
     * presence.
     *
     * @param t     source form of the entity type
     * @param props property to accessor pairs
     * @return the method source
     */
    private static String computeMethod(String t, Map<String, MetaCompiler.GetSet> props) {
        return """
                    @Override
                    public Object compute(%1$s t, String property, java.util.function.BiFunction<? super String, ? super Object, ?> f) {
                        switch (property) {
                            %2$s
                        }
                
                        Object a = null;
                        java.util.LinkedHashMap<String, Object> m = t.getAdditionalProperties();
                        if (m != null) {
                            a = m.get(property);
                        }
                
                        a = f.apply(property, a);
                        t.setAdditionalProperty(property, a);
                        return a;
                    }
                """.formatted(t, cases(props, e -> {
            String pt = setterType(e.getValue());
            return """
                    case "%s": {
                        %s a = t.%s();
                        a = %s;
                        t.%s(a);
                        return a;
                    }""".formatted(e.getKey(), typeName(pt), getter(e.getValue()), typeName(pt, "f.apply(property, a)"), setter(e.getValue()));
        }));
    }

    /**
     * Emits the {@code merge} method, which stores {@code value} when the property is absent and
     * otherwise stores the merge function result.
     *
     * @param t     source form of the entity type
     * @param props property to accessor pairs
     * @return the method source
     */
    private static String mergeMethod(String t, Map<String, MetaCompiler.GetSet> props) {
        return """
                    @Override
                    public Object merge(%1$s t, String property, Object value, java.util.function.BiFunction<? super Object, ? super Object, ?> f) {
                        switch (property) {
                            %2$s
                        }
                
                        Object a = null;
                        java.util.LinkedHashMap<String, Object> m = t.getAdditionalProperties();
                        if (m != null) {
                            a = m.get(property);
                        }
                
                        if (a == null) {
                            a = value;
                        } else {
                            a = f.apply(a, value);
                        }
                
                        t.setAdditionalProperty(property, a);
                        return a;
                    }
                """.formatted(t, cases(props, e -> {
            String pt = setterType(e.getValue());
            return """
                    case "%s": {
                        %s a = t.%s();
                        if (a == null) {
                            a = %s;
                        } else {
                            a = %s;
                        }
                        t.%s(a);
                        return a;
                    }""".formatted(e.getKey(), typeName(pt), getter(e.getValue()), typeName(pt, "value"), typeName(pt, "f.apply(a, value)"), setter(e.getValue()));
        }));
    }

    /**
     * Emits the {@code size} method, which counts modelled and additional properties with a
     * non-{@code null} value.
     *
     * @param t     source form of the entity type
     * @param props property to accessor pairs
     * @return the method source
     */
    private static String sizeMethod(String t, Map<String, MetaCompiler.GetSet> props) {
        return """
                    @Override
                    public int size(%1$s t) {
                        int c = 0;
                        %2$s
                
                        java.util.LinkedHashMap<String, Object> m = t.getAdditionalProperties();
                        if (m != null) {
                            for (java.util.Map.Entry<String, Object> e : m.entrySet()) {
                                if (e.getValue() != null) c++;
                            }
                        }
                        return c;
                    }
                """.formatted(t, cases(props, e ->
                "if (t." + getter(e.getValue()) + "() != null) c++;"));
    }

    /**
     * Emits the {@code isEmpty} method, which reports whether any modelled or additional property
     * has a non-{@code null} value.
     *
     * @param t     source form of the entity type
     * @param props property to accessor pairs
     * @return the method source
     */
    private static String isEmptyMethod(String t, Map<String, MetaCompiler.GetSet> props) {
        return """
                    @Override
                    public boolean isEmpty(%1$s t) {
                        %2$s
                
                        java.util.LinkedHashMap<String, Object> m = t.getAdditionalProperties();
                        if (m != null) {
                            for (java.util.Map.Entry<String, Object> e : m.entrySet()) {
                                if (e.getValue() != null) return false;
                            }
                        }
                        return true;
                    }
                """.formatted(t, cases(props, e ->
                "if (t." + getter(e.getValue()) + "() != null) return false;"));
    }

    /**
     * Emits the {@code clear} method, which nulls every modelled property and clears the
     * additional-property map.
     *
     * @param t     source form of the entity type
     * @param props property to accessor pairs
     * @return the method source
     */
    private static String clearMethod(String t, Map<String, MetaCompiler.GetSet> props) {
        return """
                    @Override
                    public void clear(%1$s t) {
                        %2$s
                
                        java.util.LinkedHashMap<String, Object> m = t.getAdditionalProperties();
                        if (m != null) {
                            m.clear();
                        }
                    }
                """.formatted(t, cases(props, e -> "t." + setter(e.getValue()) + "(null);"));
    }

    /**
     * Emits the {@code containsValue} method, which compares the argument with the modelled getters
     * and the additional values.
     *
     * @param t     source form of the entity type
     * @param props property to accessor pairs
     * @return the method source
     */
    private static String containsValueMethod(String t, Map<String, MetaCompiler.GetSet> props) {
        return """
                    @Override
                    public boolean containsValue(%1$s t, Object val) {
                        %2$s
                
                        java.util.LinkedHashMap<String, Object> m = t.getAdditionalProperties();
                        if (m != null) {
                            return m.containsValue(val);
                        }
                        return false;
                    }
                """.formatted(t, cases(props, e ->
                "if (java.util.Objects.equals(val, t." + getter(e.getValue()) + "())) return true;"));
    }

    /**
     * Emits the {@code remove(t, value)} method, which clears one property whose value equals the
     * argument.
     *
     * @param t     source form of the entity type
     * @param props property to accessor pairs
     * @return the method source
     */
    private static String removeMethod(String t, Map<String, MetaCompiler.GetSet> props) {
        return """
                    @Override
                    public boolean remove(%1$s t, Object val) {
                        %2$s
                
                        java.util.LinkedHashMap<String, Object> m = t.getAdditionalProperties();
                        if (m != null) {
                            String key = null;
                            for (java.util.Map.Entry<String, Object> e : m.entrySet()) {
                                if (java.util.Objects.equals(val, e.getValue())) {
                                    key = e.getKey();
                                }
                            }
                            if (key == null) {
                                return false;
                            }
                            m.remove(key);
                            return true;
                        }
                        return false;
                    }
                """.formatted(t, cases(props, e -> """
                if (java.util.Objects.equals(val, t.%s())) {
                    t.%s(null);
                    return true;
                }""".formatted(getter(e.getValue()), setter(e.getValue()))));
    }

    /**
     * Emits the {@code forEach} method, which invokes the action for each non-{@code null} modelled
     * property and for each additional-property entry.
     *
     * @param t     source form of the entity type
     * @param props property to accessor pairs
     * @return the method source
     */
    private static String forEachMethod(String t, Map<String, MetaCompiler.GetSet> props) {
        return """
                    @Override
                    public void forEach(%1$s t, java.util.function.BiConsumer<? super String, ? super Object> action) {
                        %2$s
                
                        java.util.LinkedHashMap<String, Object> m = t.getAdditionalProperties();
                        if (m != null) {
                            m.forEach(action);
                        }
                    }
                """.formatted(t, cases(props, e -> """
                {
                    Object tmp = t.%s();
                    if (tmp != null) {
                        action.accept("%s", tmp);
                    }
                }""".formatted(getter(e.getValue()), e.getKey())));
    }

    /**
     * Emits the {@code replaceAll} method, which applies the function to the non-{@code null}
     * modelled properties and to the additional-property map.
     *
     * @param t     source form of the entity type
     * @param props property to accessor pairs
     * @return the method source
     */
    private static String replaceAllMethod(String t, Map<String, MetaCompiler.GetSet> props) {
        return """
                    @Override
                    public void replaceAll(%1$s t, java.util.function.BiFunction<? super String, ? super Object, ?> function) {
                        %2$s
                
                        java.util.LinkedHashMap<String, Object> m = t.getAdditionalProperties();
                        if (m != null) {
                            m.replaceAll(function);
                        }
                    }
                """.formatted(t, cases(props, e -> {
            String pt = setterType(e.getValue());
            return """
                    {
                        Object tmp = t.%s();
                        if (tmp != null) {
                            tmp = function.apply("%s", tmp);
                            t.%s((%s) tmp);
                        }
                    }""".formatted(getter(e.getValue()), e.getKey(), setter(e.getValue()), typeName(pt));
        }));
    }

    /**
     * Renders the switch cases for all properties, joining the rendered fragments with newlines.
     *
     * @param props    property to accessor pairs
     * @param renderer function rendering one property and its accessor pair
     * @return the joined case fragments
     */
    private static String cases(Map<String, MetaCompiler.GetSet> props,
                                Function<Map.Entry<String, MetaCompiler.GetSet>, String> renderer) {
        return props.entrySet().stream()
                .map(renderer)
                .collect(joining("\n"));
    }

    /**
     * Renders the modelled property names as a quoted, comma-separated list for an array
     * initializer.
     *
     * @param props property to accessor pairs
     * @return the quoted, comma-separated names
     */
    private static String keys(Map<String, MetaCompiler.GetSet> props) {
        return props.keySet().stream()
                .map(k -> "\"" + k + "\"")
                .collect(joining(", "));
    }

    /**
     * Returns the getter method name of the given accessor pair.
     *
     * @param gs accessor pair
     * @return the getter method name
     */
    private static String getter(MetaCompiler.GetSet gs) {
        return gs.get.getName();
    }

    /**
     * Returns the setter method name of the given accessor pair.
     *
     * @param gs accessor pair
     * @return the setter method name
     */
    private static String setter(MetaCompiler.GetSet gs) {
        return gs.set.getName();
    }

    /**
     * Returns the binary type name of the setter's single parameter.
     *
     * @param gs accessor pair
     * @return the parameter type name
     */
    private static String setterType(MetaCompiler.GetSet gs) {
        return gs.set.getParameterTypes()[0].getTypeName();
    }
}
