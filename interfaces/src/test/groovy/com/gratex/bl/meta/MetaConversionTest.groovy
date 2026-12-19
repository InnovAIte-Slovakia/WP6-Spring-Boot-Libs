// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.meta

import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertNull
import static org.junit.jupiter.api.Assertions.assertSame
import static org.junit.jupiter.api.Assertions.assertThrows
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Behaviour tests for {@link MetaConversion}, the runtime value-coercion layer used by the
 * generated {@link IMeta} implementations.
 */
@CompileStatic
class MetaConversionTest {

    @Test
    void toStringConvertsStringsAndNumbers() {
        assertNull(MetaConversion.toString(null))
        assertEquals('x', MetaConversion.toString('x'))
        assertEquals('abc', MetaConversion.toString(new StringBuilder('abc')))
        assertEquals('42', MetaConversion.toString(42))
        assertThrows(IllegalArgumentException) { MetaConversion.toString(new Object()) }
    }

    @Test
    void toBigDecimalConvertsNumbers() {
        BigDecimal decimal = new BigDecimal('1.50')
        assertSame(decimal, MetaConversion.toBigDecimal(decimal))
        assertNull(MetaConversion.toBigDecimal(null))
        assertEquals(new BigDecimal('42'), MetaConversion.toBigDecimal(42))
        assertEquals(new BigDecimal('42'), MetaConversion.toBigDecimal(42L))
        assertEquals(new BigDecimal('42'), MetaConversion.toBigDecimal(new BigInteger('42')))
        assertEquals(new BigDecimal('1.5'), MetaConversion.toBigDecimal(1.5d))
        assertThrows(IllegalArgumentException) { MetaConversion.toBigDecimal(new Object()) }
    }

    @Test
    void toBigIntegerIsExact() {
        BigInteger integer = new BigInteger('42')
        assertSame(integer, MetaConversion.toBigInteger(integer))
        assertNull(MetaConversion.toBigInteger(null))
        assertEquals(new BigInteger('12'), MetaConversion.toBigInteger(new BigDecimal('12.0')))
        assertEquals(new BigInteger('42'), MetaConversion.toBigInteger(42L))
        assertThrows(ArithmeticException) { MetaConversion.toBigInteger(new BigDecimal('12.5')) }
        assertThrows(IllegalArgumentException) { MetaConversion.toBigInteger(new Object()) }
    }

    @Test
    void boxedNumbersConvertAcrossTypes() {
        assertNull(MetaConversion.toLong(null))
        assertEquals(Long.valueOf(42L), MetaConversion.toLong(42))
        assertEquals(Integer.valueOf(42), MetaConversion.toInteger(42L))
        assertEquals(Short.valueOf((short) 42), MetaConversion.toShort(42))
        assertEquals(Byte.valueOf((byte) 42), MetaConversion.toByte(42))
        assertEquals(Float.valueOf(1.0f), MetaConversion.toFloat(1))
        assertEquals(Double.valueOf(2.0d), MetaConversion.toDouble(2L))
        assertEquals(Long.valueOf(42L), MetaConversion.toLong(new BigDecimal('42.9')))
    }

    @Test
    void unsupportedValuesAreRejectedWithTheTargetType() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException) {
            MetaConversion.toLong(new Object())
        }

        assertTrue(ex.message.contains('to Long'))
    }
}
