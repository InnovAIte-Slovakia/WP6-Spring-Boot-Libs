// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.mongo.mapper;

import com.gratex.bl.application.ApplicationEnvironment;
import com.gratex.bl.dsl.DslArray;
import com.gratex.bl.dsl.DslModelItem;
import com.gratex.bl.dsl.DslObject;
import com.gratex.bl.dsl.DslProperty;
import com.gratex.bl.dsl.DslType;
import com.gratex.bl.repository.type.LocalizedString;
import com.gratex.bl.util.MapTraverse;
import com.gratex.bl.util.StringUtils;
import org.bson.types.Binary;
import org.bson.types.ObjectId;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Base64;
import java.util.Collection;
import java.util.Map;

/**
 * Mongo specific {@link MapTraverse} that converts stored values to the types declared by the
 * entity model while materializing an entity map.
 *
 * <p>Besides the scalar conversions, the traversal enforces the {@code maxItems} limit of objects
 * and arrays.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public class DbGenericReadMapper extends MapTraverse {

    /**
     * Creates the mapper and installs the traversal closure that applies the conversions.
     */
    public DbGenericReadMapper() {
        closure(ctx -> {
            Object value = ctx.getValue();
            DslModelItem meta = ctx.getMeta();
            if (meta instanceof DslProperty) {
                DslProperty prop = meta.asProperty();
                DslType propType = prop.getType();

                Object retVal = convertToInternal(propType, value, prop.isLocalized());
                if (retVal != null) {
                    return retVal;
                }
            } else if (value instanceof Map) {
                if (meta instanceof DslObject) {
                    assertMapLimit((DslObject) meta, (Map<?, ?>) value);
                }
            } else if (value instanceof Collection && meta instanceof DslArray) {
                assertListLimit((DslArray) meta, (Collection<?>) value);
            }
            // return null if value was not modified
            return null;
        });
    }

    /**
     * Returns the effective item limit: a non-zero configured limit is kept and {@code 0} falls
     * back to the application default.
     *
     * @param maxItems configured limit; {@code 0} means "use the application default"
     * @return effective limit
     */
    public static Integer getMaxItemsLimit(int maxItems) {
        return maxItems != 0 ? maxItems : ApplicationEnvironment.getLimitMaxItems();
    }

    /**
     * Converts a value to {@link BigDecimal}.
     *
     * @param value raw value, may be {@code null}
     * @return converted value
     */
    public static BigDecimal toDecimal(Object value) {
        return (BigDecimal) convertTo(DslType.Decimal, value);
    }

    /**
     * Converts a value to {@link Double}.
     *
     * @param value raw value, may be {@code null}
     * @return converted value
     */
    public static Double toDouble(Object value) {
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        return (Double) convertTo(DslType.Double, value);
    }

    /**
     * Converts a value to {@link Long}.
     *
     * @param value raw value, may be {@code null}
     * @return converted value
     */
    public static Long toLong(Object value) {
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        return (Long) convertTo(DslType.Long, value);
    }

    /**
     * Converts a value to {@link Integer}, truncating fractions towards zero.
     *
     * @param value raw value, may be {@code null}
     * @return converted value
     */
    public static Integer toInteger(Object value) {
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return (Integer) convertTo(DslType.Int, value);
    }

    /**
     * Converts a value to {@link Boolean}; numeric values follow the usual
     * {@code 0 == false} convention.
     *
     * @param value raw value, may be {@code null}
     * @return converted value
     */
    public static Boolean toBoolean(Object value) {
        if (value instanceof Number) {
            return ((Number) value).doubleValue() != 0;
        }
        return (Boolean) convertTo(DslType.Boolean, value);
    }

    /**
     * Converts a value to {@link LocalDate}.
     *
     * @param value raw value, may be {@code null}
     * @return converted value
     */
    public static LocalDate toDate(Object value) {
        return (LocalDate) convertTo(DslType.Date, value);
    }

    /**
     * Converts a value to {@link LocalDateTime}.
     *
     * @param value raw value, may be {@code null}
     * @return converted value
     */
    public static LocalDateTime toDateTime(Object value) {
        return (LocalDateTime) convertTo(DslType.Datetime, value);
    }

    /**
     * Converts a value to {@link ZonedDateTime}.
     *
     * @param value raw value, may be {@code null}
     * @return converted value
     */
    public static ZonedDateTime toDateTimeOffset(Object value) {
        return (ZonedDateTime) convertTo(DslType.DatetimeOffset, value);
    }

    /**
     * Converts a value to {@link LocalTime}.
     *
     * @param value raw value, may be {@code null}
     * @return converted value
     */
    public static LocalTime toTime(Object value) {
        return (LocalTime) convertTo(DslType.Time, value);
    }

    /**
     * Converts a value to {@link Duration}.
     *
     * @param value raw value, may be {@code null}
     * @return converted value
     */
    public static Duration toDuration(Object value) {
        return (Duration) convertTo(DslType.Duration, value);
    }

    /**
     * Converts a value to {@link ObjectId}.
     *
     * @param value raw value, may be {@code null}
     * @return converted value
     */
    public static ObjectId toObjectId(Object value) {
        return (ObjectId) convertTo(DslType.ObjectId, value);
    }

    /**
     * Converts a value and falls back to the original value when no conversion applies.
     *
     * @param propType declared property type
     * @param value    raw value
     * @return converted value, the original value when unhandled, or {@code null} for a
     * {@code null} input
     */
    protected static Object convertTo(DslType propType, Object value) {
        if (value == null) {
            return null;
        }

        Object retVal = convertToInternal(propType, value, false);
        if (retVal == null) {
            return value;
        }
        return retVal;
    }

    /**
     * Converts a stored value to the declared property type.
     *
     * @param propType  declared property type
     * @param value     raw value
     * @param localized whether a string value belongs to a localized property
     * @return converted value, or {@code null} when the value shape is not handled
     */
    protected static Object convertToInternal(DslType propType, Object value, boolean localized) {
        if (propType == null) {
            return null;
        }
        if (value instanceof String) {
            // case for plain json storage ( other drivers than mongo )
            return convertString(propType, (String) value, localized);
        }
        if (value instanceof LocalDateTime) {
            return convertLocalDateTime(propType, (LocalDateTime) value);
        }
        if (value instanceof Long || value instanceof Integer) {
            return convertIntegral(propType, (Number) value);
        }
        if (value instanceof Float || value instanceof Double) {
            return convertFloating(propType, (Number) value);
        }
        if (value instanceof Map) {
            return convertMap(propType, (Map<?, ?>) value, localized);
        }
        return null;
    }

    /**
     * Converts a map value of a localized string property.
     *
     * <p>Only a {@link Map} whose declared type is {@link DslType#String} and whose property is
     * localized is handled, producing a {@link LocalizedString} keyed by language code. Every other
     * map value is left untouched.</p>
     *
     * @param propType  declared property type
     * @param value     map value, typically a language code to text mapping
     * @param localized whether the property is localized
     * @return a {@link LocalizedString} for a localized string property, otherwise {@code null}
     */
    private static Object convertMap(DslType propType, Map<?, ?> value, boolean localized) {
        if (DslType.String == propType && localized) {
            return new LocalizedString(null, (Map<String, String>) value);
        }
        return null;
    }

    /**
     * Converts a string value of a plain JSON storage (other drivers than mongo) to the declared
     * type.
     *
     * <p>Scalar numeric, boolean and decimal types are parsed directly. Binary, object id and
     * temporal types are delegated to {@link #convertStringOther(DslType, String)}. Plain strings
     * are right-trimmed (for CHAR columns in relational DB) unless the property is localized, in
     * which case a {@link LocalizedString} is created.</p>
     *
     * @param propType  declared property type
     * @param text      stored string value
     * @param localized whether a string value belongs to a localized property
     * @return converted value, or {@code null} when the type is not handled
     * @throws NumberFormatException if {@code text} cannot be parsed as the requested numeric type
     */
    private static Object convertString(DslType propType, String text, boolean localized) {
        if (propType == DslType.String) {
            return localized ? new LocalizedString(text) : StringUtils.rightTrim(text); // for CHAR columns in relational DB
        }
        return switch (propType) {
            case Int -> Integer.parseInt(text);
            case Long -> Long.parseLong(text);
            case Double -> Double.parseDouble(text);
            case Decimal, Currency -> new BigDecimal(text);
            case Boolean -> Boolean.parseBoolean(text);
            default -> convertStringOther(propType, text);
        };
    }

    /**
     * Converts a string value to a binary, object id or temporal type.
     *
     * <p>Binary values are decoded from Base64 and object ids are parsed from their hexadecimal
     * form. Temporal types are delegated to {@link #convertStringTemporal(DslType, String)}.</p>
     *
     * @param propType declared property type
     * @param text     stored string value
     * @return converted value, or {@code null} when the type is not handled here
     * @throws IllegalArgumentException if {@code text} is not a valid Base64 payload or object id
     */
    private static Object convertStringOther(DslType propType, String text) {
        return switch (propType) {
            case Binary -> new Binary(Base64.getDecoder().decode(text));
            case ObjectId -> new ObjectId(text);
            default -> convertStringTemporal(propType, text);
        };
    }

    /**
     * Converts a string value to a temporal type.
     *
     * <p>Durations are parsed as a millisecond count. A trailing {@code Z} is stripped from
     * datetime values as a workaround for datetimes not in ISO format.</p>
     *
     * @param propType declared property type
     * @param text     stored string value
     * @return converted temporal value, or {@code null} when the type is not temporal
     * @throws NumberFormatException                   if a duration is not a valid millisecond count
     * @throws java.time.format.DateTimeParseException if the text is not a valid date or time
     */
    private static Object convertStringTemporal(DslType propType, String text) {
        return switch (propType) {
            case Duration -> Duration.ofMillis(Long.parseLong(text));
            case Date -> LocalDate.parse(text);
            case Time -> LocalTime.parse(text);
            case DatetimeOffset -> ZonedDateTime.parse(text);
            case Datetime ->
                    LocalDateTime.parse(text.endsWith("Z") ? text.substring(0, text.length() - 1) : text); // workaround for datetime values not in ISO format with ending Z
            default -> null;
        };
    }

    /**
     * Converts a {@link LocalDateTime} value to a date or zoned time type.
     *
     * <p>Dates are reduced to their {@link LocalDate}; times are interpreted in the system default
     * zone.</p>
     *
     * @param propType declared property type
     * @param dt       stored datetime value
     * @return converted value, or {@code null} when the declared type is not date or time
     */
    private static Object convertLocalDateTime(DslType propType, LocalDateTime dt) {
        return switch (propType) {
            case Date -> dt.toLocalDate();
            case Time -> dt.atZone(ZoneId.systemDefault());
            default -> null;
        };
    }

    /**
     * Converts an integral value to the declared numeric type.
     *
     * <p>Integral values keep their precision for {@code Long}, {@code Int} and {@code Decimal} or
     * {@code Currency}; {@code Double} widens to a floating point value and {@code Duration} is
     * interpreted as milliseconds.</p>
     *
     * @param propType declared property type
     * @param number   integral value
     * @return converted value, or {@code null} when the declared type is not handled
     */
    private static Object convertIntegral(DslType propType, Number number) {
        return switch (propType) {
            case Duration -> Duration.ofMillis(number.longValue());
            case Long -> number.longValue();
            case Int -> number.intValue();
            case Double -> number.doubleValue();
            case Decimal, Currency -> new BigDecimal(number.longValue());
            default -> null;
        };
    }

    /**
     * Converts a floating point value to the declared numeric type.
     *
     * <p>Fractional parts are truncated for {@code Long}, {@code Int} and {@code Duration}
     * (milliseconds). {@code Decimal} and {@code Currency} keep the fractional value through
     * {@link BigDecimal#BigDecimal(double)}. A declared {@code Double} type is intentionally not
     * handled here, so {@link #convertTo(DslType, Object)} keeps the original value.</p>
     *
     * @param propType declared property type
     * @param number   floating point value
     * @return converted value, or {@code null} when the declared type is not handled
     */
    private static Object convertFloating(DslType propType, Number number) {
        return switch (propType) {
            case Duration -> Duration.ofMillis(number.longValue());
            case Long -> number.longValue();
            case Int -> number.intValue();
            case Decimal, Currency -> new BigDecimal(number.doubleValue());
            default -> null;
        };
    }

    /**
     * Enforces the object {@code maxItems} limit, failing with the original message text.
     *
     * <p>The effective limit is resolved by {@link #getMaxItemsLimit(int)}, so a configured
     * {@code 0} falls back to the application default.</p>
     *
     * @param meta  object metadata
     * @param value map being traversed
     * @throws IllegalArgumentException if the map has more entries than the effective limit
     */
    private static void assertMapLimit(DslObject meta, Map<?, ?> value) {
        Integer limit = getMaxItemsLimit(meta.getMaxItems());
        if (limit < value.size()) {
            throw new IllegalArgumentException(String.format(
                    "Max limit of items in map exceeded. limit: %d , actual size: %d , property: %s",
                    limit, value.size(), meta.getPropertyId()
            ));
        }
    }

    /**
     * Enforces the array {@code maxItems} limit, failing with the original message text.
     *
     * <p>The effective limit is resolved by {@link #getMaxItemsLimit(int)}, so a configured
     * {@code 0} falls back to the application default.</p>
     *
     * @param meta  array metadata
     * @param value collection being traversed
     * @throws IllegalArgumentException if the collection has more items than the effective limit
     */
    private static void assertListLimit(DslArray meta, Collection<?> value) {
        Integer limit = getMaxItemsLimit(meta.getMaxItems());
        if (limit < value.size()) {
            throw new IllegalArgumentException(String.format(
                    "Max limit of items in list exceeded. limit: %d , actual size: %d , property: %s",
                    limit, value.size(), meta.getPropertyId()
            ));
        }
    }
}
