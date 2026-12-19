// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.util;

import com.gratex.bl.utils.Pair;
import lombok.experimental.UtilityClass;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Small comparison and date-range helpers.
 *
 * <p>The methods intentionally keep their original evaluation order and {@code null} handling;
 * callers rely on the resulting short-circuit behavior.
 */
@UtilityClass
public class FastUtils {

    /**
     * Compares two values for equality.
     *
     * <p>Identical references and two {@code null}s are equal; two {@link BigDecimal} values are
     * compared with {@link BigDecimal#compareTo(BigDecimal)} (so values differing only in scale
     * are equal); all other values are compared with {@link Object#equals(Object)}.
     *
     * @param o1  first value, may be {@code null}
     * @param o2  second value, may be {@code null}
     * @param <T> type of the compared values
     * @return {@code true} when both values are equal
     */
    public static <T> boolean equal(T o1, T o2) {
        if (o1 == o2) {
            return true;
        }
        if (o1 == null || o2 == null) {
            return false;
        }

        if (o1 instanceof BigDecimal b1 && o2 instanceof BigDecimal b2 && b1.compareTo(b2) == 0) {
            return true;
        }

        return o1.equals(o2);
    }

    /**
     * Returns the shared portion of two inclusive date ranges.
     *
     * @param begin1 start of the first range
     * @param end1   end of the first range
     * @param begin2 start of the second range
     * @param end2   end of the second range
     * @return the intersection, or {@code null} when the ranges do not overlap
     */
    public static Pair<LocalDate, LocalDate> intersectDate(LocalDate begin1, LocalDate end1,
                                                           LocalDate begin2, LocalDate end2) {
        if (end1.isBefore(begin2) || begin1.isAfter(end2)) {
            return null;
        }

        return new Pair<>(
                begin1.isBefore(begin2) ? begin2 : begin1,
                end1.isAfter(end2) ? end2 : end1
        );
    }

    /**
     * Returns the merged span of two inclusive date ranges.
     *
     * <p>Ranges that overlap or are adjacent (one ends the day before the other begins) are
     * merged.
     *
     * @param begin1 start of the first range
     * @param end1   end of the first range
     * @param begin2 start of the second range
     * @param end2   end of the second range
     * @return the union, or {@code null} when the ranges are too far apart
     */
    public static Pair<LocalDate, LocalDate> unionDate(LocalDate begin1, LocalDate end1,
                                                       LocalDate begin2, LocalDate end2) {
        if (end1.isBefore(begin2.minusDays(1)) || begin1.isAfter(end2.plusDays(1))) {
            return null;
        }

        return new Pair<>(
                begin1.isBefore(begin2) ? begin1 : begin2,
                end1.isAfter(end2) ? end1 : end2
        );
    }
}
