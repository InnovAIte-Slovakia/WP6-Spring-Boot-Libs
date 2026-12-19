// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.service

import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertNotNull
import static org.junit.jupiter.api.Assertions.assertNull
import static org.junit.jupiter.api.Assertions.assertSame
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Behavior-pinning tests for {@link CoreDynamicContext}, one group per declared method:
 * {@code extensions()}, {@code setExtensions()} (including the null guard), {@code set()},
 * {@code get()}, and both {@code propertyMissing()} overloads.
 *
 * Organized in member order.
 */
@CompileStatic
class CoreDynamicContextTest {

    // =====================================================================
    // extensions()
    // =====================================================================

    @Test
    void extensionsStartsAsALiveEmptyMap() {
        CoreDynamicContext ctx = new CoreDynamicContext()

        Map<String, Object> extensions = ctx.extensions()

        assertNotNull(extensions)
        assertTrue(extensions.isEmpty())
        assertSame(extensions, ctx.extensions())
    }

    // =====================================================================
    // setExtensions()
    // =====================================================================

    @Test
    void setExtensionsReplacesTheMapReferenceAndKeepsItLive() {
        CoreDynamicContext ctx = new CoreDynamicContext()
        Map<String, Object> replacement = [:]

        ctx.setExtensions(replacement)

        assertSame(replacement, ctx.extensions())
        ctx.set('a', 1)
        assertEquals(1, replacement.get('a'))
    }

    @Test
    void setExtensionsKeepsAnEmptyMapReference() {
        CoreDynamicContext ctx = new CoreDynamicContext()
        Map<String, Object> empty = [:]

        ctx.setExtensions(empty)

        assertSame(empty, ctx.extensions())
    }

    @Test
    void setExtensionsWithNullRestoresAnEmptyUsableMap() {
        CoreDynamicContext ctx = new CoreDynamicContext()
        ctx.set('a', 1)

        ctx.setExtensions(null)

        Map<String, Object> extensions = ctx.extensions()
        assertNotNull(extensions)
        assertTrue(extensions.isEmpty())
        assertNull(ctx.get('a'))
        ctx.set('b', 2)
        assertEquals(2, ctx.get('b'))
    }

    // =====================================================================
    // set(String, Object)
    // =====================================================================

    @Test
    void setStoresTheValueAndReturnsTheSameContext() {
        CoreDynamicContext ctx = new CoreDynamicContext()

        CoreDynamicContext returned = ctx.set('a', 1).set('b', 'two')

        assertSame(ctx, returned)
        assertEquals(1, ctx.get('a'))
        assertEquals('two', ctx.get('b'))
    }

    @Test
    void setOverwritesAnExistingValue() {
        CoreDynamicContext ctx = new CoreDynamicContext()
        ctx.set('a', 1)

        ctx.set('a', 2)

        assertEquals(2, ctx.get('a'))
    }

    @Test
    void setWithNullRemovesTheValue() {
        CoreDynamicContext ctx = new CoreDynamicContext()
        ctx.set('a', 1)

        ctx.set('a', null)

        assertNull(ctx.get('a'))
        assertFalse(ctx.extensions().containsKey('a'))
    }

    @Test
    void setWithNullForAnAbsentNameDoesNothing() {
        CoreDynamicContext ctx = new CoreDynamicContext()

        ctx.set('missing', null)

        assertTrue(ctx.extensions().isEmpty())
    }

    // =====================================================================
    // get(String)
    // =====================================================================

    @Test
    void getReturnsTheStoredValue() {
        CoreDynamicContext ctx = new CoreDynamicContext()
        ctx.set('a', 'value')

        assertEquals('value', ctx.get('a'))
    }

    @Test
    void getReturnsNullForAnAbsentName() {
        assertNull(new CoreDynamicContext().get('missing'))
    }

    // =====================================================================
    // propertyMissing(String, Object)
    // =====================================================================

    @Test
    void propertyMissingStoresTheValue() {
        CoreDynamicContext ctx = new CoreDynamicContext()

        ctx.propertyMissing('flag', 'on')

        assertEquals('on', ctx.get('flag'))
    }

    // =====================================================================
    // propertyMissing(String)
    // =====================================================================

    @Test
    void propertyMissingReturnsTheStoredValue() {
        CoreDynamicContext ctx = new CoreDynamicContext()
        ctx.set('flag', 'on')

        assertEquals('on', ctx.propertyMissing('flag'))
    }

    @Test
    void propertyMissingReturnsNullForAnAbsentName() {
        assertNull(new CoreDynamicContext().propertyMissing('missing'))
    }
}
