// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.meta;

import com.gratex.bl.dsl.DslObject;
import com.gratex.bl.meta.compiler.MetaPrecompile;
import groovy.lang.MetaClass;

import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * Fixtures for the {@link MetaCompiler} behaviour tests.
 *
 * <p>Entity classes are nested in this public container so that the generated implementation,
 * which is emitted into the {@code com.gratex.bl.meta.impl} package, can reference them. The
 * tests never instantiate the entities; the constructors exist because {@link MapObject} has no
 * default constructor.</p>
 */
public final class MetaCompilerFixtures {

    private MetaCompilerFixtures() {
    }

    /**
     * No-op {@link IMeta} so that precompiled {@code _meta} companions can be instantiated by the
     * compiler without pulling in a real implementation.
     */
    public abstract static class NoopMeta implements IMeta<Object> {

        @Override public String[] properties(Object t) {
            return new String[0];
        }

        @Override public Object getValue(Object t, String property) {
            return null;
        }

        @Override public void setValue(Object t, String property, Object value) {}

        @Override public Object replace(Object t, String property, Object value) {
            return null;
        }

        @Override public boolean replace(Object t, String property, Object oldValue, Object newValue) {
            return false;
        }

        @Override public Object putIfAbsent(Object t, String key, Object value) {
            return null;
        }

        @Override public Object computeIfAbsent(Object t, String key, Function<? super String, ?> mappingFunction) {
            return null;
        }

        @Override public Object computeIfPresent(Object t, String key, BiFunction<? super String, ? super Object, ?> f) {
            return null;
        }

        @Override public Object compute(Object t, String key, BiFunction<? super String, ? super Object, ?> f) {
            return null;
        }

        @Override public Object merge(Object t, String key, Object value, BiFunction<? super Object, ? super Object, ?> f) {
            return null;
        }

        @Override public boolean containsValue(Object t, Object value) {
            return false;
        }

        @Override public boolean remove(Object t, Object value) {
            return false;
        }

        @Override public int size(Object t) {
            return 0;
        }

        @Override public boolean isEmpty(Object t) {
            return true;
        }

        @Override public void forEach(Object t, BiConsumer<? super String, ? super Object> action) {}

        @Override public void replaceAll(Object t, BiFunction<? super String, ? super Object, ?> function) {}

        @Override public void clear(Object t) {}
    }

    /**
     * Mixed accessors: complete pairs ({@code both} and {@code uRL}) plus every shape
     * {@code define} must drop - getter only, setter only, static, wrong arity, a method name
     * shorter than four characters, a non-{@code get} boolean accessor, and the Groovy meta
     * class pair.
     */
    public static class MixedAccessors extends MapObject {

        private String both;
        private String url;
        private static String staticThing;

        public MixedAccessors() {
            super((DslObject) null);
        }

        public String getBoth() {
            return both;
        }

        public void setBoth(String value) {
            both = value;
        }

        public String getGetterOnly() {
            return "getter";
        }

        public void setSetterOnly(String value) {
        }

        public static String getStaticThing() {
            return staticThing;
        }

        public static void setStaticThing(String value) {
            staticThing = value;
        }

        public String getURL() {
            return url;
        }

        public void setURL(String value) {
            url = value;
        }

        public String getWrongArity(int value) {
            return "wrong";
        }

        public void setWrongArity() {
        }

        public String get() {
            return "short";
        }

        public boolean isActive() {
            return true;
        }

        public MetaClass getMetaClass() {
            return null;
        }

        public void setMetaClass(MetaClass metaClass) {
        }
    }

    /** Declares an accessor pair that a subclass inherits. */
    public static class BaseEntity extends MapObject {

        private String inherited;

        public BaseEntity() {
            super((DslObject) null);
        }

        public String getInherited() {
            return inherited;
        }

        public void setInherited(String value) {
            inherited = value;
        }
    }

    /** Inherits the {@code inherited} pair from {@link BaseEntity}. */
    public static class InheritingEntity extends BaseEntity {
    }

    /** Annotated nested class used to pin the {@code '$'} to {@code '_'} companion-name rule. */
    @MetaPrecompile
    public static class AnnotatedNested extends MapObject {

        public AnnotatedNested() {
            super((DslObject) null);
        }
    }

    /** Annotated entity with a real {@code _meta} companion. */
    @MetaPrecompile
    public static class PrecompiledEntity extends MapObject {

        public PrecompiledEntity() {
            super((DslObject) null);
        }
    }

    /** Annotated entity whose companion constructor fails, to pin {@code meta}'s error wrapping. */
    @MetaPrecompile
    public static class ExplodingPrecompiled extends MapObject {

        public ExplodingPrecompiled() {
            super((DslObject) null);
        }
    }

    /** Annotated entity whose {@code _meta} companion does not exist. */
    @MetaPrecompile
    public static class MissingPrecompiled extends MapObject {

        public MissingPrecompiled() {
            super((DslObject) null);
        }
    }

    /** Plain entity compiled on demand by {@code load}. */
    public static class LoadedEntity extends MapObject {

        public LoadedEntity() {
            super((DslObject) null);
        }
    }

    /** Entity used to pin the {@code meta} cache. */
    public static class CachedEntity extends MapObject {

        public CachedEntity() {
            super((DslObject) null);
        }
    }

    /** Entity used to pin concurrent {@code meta} access. */
    public static class ConcurrentEntity extends MapObject {

        public ConcurrentEntity() {
            super((DslObject) null);
        }
    }

    /** Unannotated preload fixture. */
    public static class PreloadUnannotatedA extends MapObject {

        public PreloadUnannotatedA() {
            super((DslObject) null);
        }
    }

    /** Unannotated preload fixture. */
    public static class PreloadUnannotatedB extends MapObject {

        public PreloadUnannotatedB() {
            super((DslObject) null);
        }
    }

    /** Cached before a {@code preload} call to pin the skip-already-cached branch. */
    public static class PreloadAlreadyCached extends MapObject {

        public PreloadAlreadyCached() {
            super((DslObject) null);
        }
    }

    /** Preloaded alongside {@link PreloadAlreadyCached}. */
    public static class PreloadNew extends MapObject {

        public PreloadNew() {
            super((DslObject) null);
        }
    }

    /** Preload fixture for the Groovy backend branch. */
    public static class PreloadGroovyOnly extends MapObject {

        public PreloadGroovyOnly() {
            super((DslObject) null);
        }
    }

    /** Annotated entity with a real {@code _meta} companion, preloaded through {@code preload}. */
    @MetaPrecompile
    public static class PreloadPrecompiled extends MapObject {

        public PreloadPrecompiled() {
            super((DslObject) null);
        }
    }

    /** Annotated entity whose companion is missing, preloaded through {@code preload}. */
    @MetaPrecompile
    public static class PreloadMissingCompanion extends MapObject {

        public PreloadMissingCompanion() {
            super((DslObject) null);
        }
    }
}
