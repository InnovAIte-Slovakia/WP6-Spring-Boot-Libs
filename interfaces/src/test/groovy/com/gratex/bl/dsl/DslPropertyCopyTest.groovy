// Generated/modified by AI Kilo Code, used model google/claude-sonnet-5-5
package com.gratex.bl.dsl

import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import static com.gratex.bl.dsl.DslFactory.*
import static org.junit.jupiter.api.Assertions.*

/** DslProperty.copy() must preserve every attribute that saveModel() serializes. */
@CompileStatic
class DslPropertyCopyTest {

    @Test
    void copyPreservesSerializedModel() {
        DslProperty src = string().required().maxLength(20).regexp('a.*').itemId().json(false)
                .name('N').description('D')
        src.propertyId = 'code'
        src.inputRule('r1') { }

        DslProperty copy = (DslProperty) src.copy()

        assertNotSame(src, copy)
        assertEquals(src.saveModel().keySet(), copy.saveModel().keySet())
        assertEquals(src.type, copy.type)
        assertTrue(copy.required)
        assertTrue(copy.itemId)
        assertEquals(20, copy.maxLength)
        assertEquals('a.*', copy.regexp)
        assertEquals(false, copy.jsonStorage)
        assertEquals(src.inputRules.keySet(), copy.inputRules.keySet())
    }

    @Test
    void copyOfPropertyWithoutOptionalAttributes() {
        DslProperty copy = (DslProperty) string().copy()
        assertEquals(DslType.String, copy.type)
        assertNull(copy.jsonStorage)
    }
}
