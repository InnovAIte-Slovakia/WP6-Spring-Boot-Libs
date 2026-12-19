// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.meta;

import lombok.experimental.UtilityClass;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.function.Function;

/**
 * Runtime conversions used by the generated {@link IMeta} implementations to coerce an incoming
 * value into the type of the target property.
 *
 * <p>Every method accepts {@code null} and returns {@code null}. Unsupported values raise
 * {@link IllegalArgumentException}; only {@link #toBigInteger(Object)} raises
 * {@link ArithmeticException}, and only when a {@link BigDecimal} has a non-zero fractional part.
 */
@UtilityClass
public class MetaConversion {

    /**
     * Converts a value to its string form.
     *
     * @param v value to convert; may be {@code null}
     * @return its {@link CharSequence} or {@link Number} text, or {@code null} for {@code null}
     * @throws IllegalArgumentException when the value is neither a {@code CharSequence} nor a {@code Number}
     */
    public static String toString(Object v) {
        if (v == null || v instanceof String) {
            return (String) v;
        }
        if (v instanceof CharSequence || v instanceof Number) {
            return v.toString();
        }
        throw cannotCast(v, "String");
    }

    /**
     * Converts a value to a {@link BigDecimal}.
     *
     * <p>A {@link BigDecimal} is returned unchanged; any other {@link Number} is parsed from its
     * string form.
     *
     * @param v value to convert; may be {@code null}
     * @return the converted value, or {@code null} for {@code null}
     * @throws IllegalArgumentException when the value is not a {@link Number}, or its text is not a decimal
     */
    public static BigDecimal toBigDecimal(Object v) {
        if (v == null || v instanceof BigDecimal) {
            return (BigDecimal) v;
        }
        if (v instanceof Number n) {
            return new BigDecimal(n.toString());
        }
        throw cannotCast(v, "BigDecimal");
    }

    /**
     * Converts a value to a {@link BigInteger}.
     *
     * @param v value to convert; may be {@code null}
     * @return the converted value, or {@code null} for {@code null}
     * @throws ArithmeticException      when a {@link BigDecimal} has a non-zero fractional part
     * @throws IllegalArgumentException when the value is not a {@link Number}, or its text is not an integer
     */
    public static BigInteger toBigInteger(Object v) {
        if (v == null || v instanceof BigInteger) {
            return (BigInteger) v;
        }
        if (v instanceof BigDecimal bd) {
            return bd.toBigIntegerExact();
        }
        if (v instanceof Number n) {
            return new BigInteger(n.toString());
        }
        throw cannotCast(v, "BigInteger");
    }

    /**
     * Converts a value to a {@link Long}.
     *
     * @param v value to convert; may be {@code null}
     * @return the converted value, or {@code null} for {@code null}
     * @throws IllegalArgumentException when the value is not a {@link Number}
     */
    public static Long toLong(Object v) {
        return toBoxed(v, Long.class, Number::longValue);
    }

    /**
     * Converts a value to an {@link Integer}.
     *
     * @param v value to convert; may be {@code null}
     * @return the converted value, or {@code null} for {@code null}
     * @throws IllegalArgumentException when the value is not a {@link Number}
     */
    public static Integer toInteger(Object v) {
        return toBoxed(v, Integer.class, Number::intValue);
    }

    /**
     * Converts a value to a {@link Short}.
     *
     * @param v value to convert; may be {@code null}
     * @return the converted value, or {@code null} for {@code null}
     * @throws IllegalArgumentException when the value is not a {@link Number}
     */
    public static Short toShort(Object v) {
        return toBoxed(v, Short.class, Number::shortValue);
    }

    /**
     * Converts a value to a {@link Byte}.
     *
     * @param v value to convert; may be {@code null}
     * @return the converted value, or {@code null} for {@code null}
     * @throws IllegalArgumentException when the value is not a {@link Number}
     */
    public static Byte toByte(Object v) {
        return toBoxed(v, Byte.class, Number::byteValue);
    }

    /**
     * Converts a value to a {@link Float}.
     *
     * @param v value to convert; may be {@code null}
     * @return the converted value, or {@code null} for {@code null}
     * @throws IllegalArgumentException when the value is not a {@link Number}
     */
    public static Float toFloat(Object v) {
        return toBoxed(v, Float.class, Number::floatValue);
    }

    /**
     * Converts a value to a {@link Double}.
     *
     * @param v value to convert; may be {@code null}
     * @return the converted value, or {@code null} for {@code null}
     * @throws IllegalArgumentException when the value is not a {@link Number}
     */
    public static Double toDouble(Object v) {
        return toBoxed(v, Double.class, Number::doubleValue);
    }

    /**
     * Converts a value to a boxed type, returning an existing instance unchanged and converting any
     * other {@link Number} with {@code fromNumber}.
     *
     * @param v          value to convert; may be {@code null}
     * @param target     boxed target type
     * @param fromNumber converter from {@link Number} to the target type
     * @param <T>        target type
     * @return the converted value, or {@code null} for {@code null}
     * @throws IllegalArgumentException when the value is neither {@code null}, a target instance nor
     *                                  a {@link Number}
     */
    private static <T> T toBoxed(Object v, Class<T> target, Function<Number, T> fromNumber) {
        if (v == null || target.isInstance(v)) {
            return target.cast(v);
        }
        if (v instanceof Number n) {
            return fromNumber.apply(n);
        }
        throw cannotCast(v, target.getSimpleName());
    }

    /**
     * Builds the exception thrown when a value cannot be converted to the target type.
     *
     * @param v      offending value
     * @param target target type name
     * @return a new {@link IllegalArgumentException}
     */
    private static IllegalArgumentException cannotCast(Object v, String target) {
        return new IllegalArgumentException("cannot cast " + v + " to " + target);
    }
}
