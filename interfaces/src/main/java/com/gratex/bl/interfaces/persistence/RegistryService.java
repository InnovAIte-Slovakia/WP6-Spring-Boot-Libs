// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.persistence;

import org.bson.Document;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Typed key-value registry for application settings persisted in the database.
 *
 * <p>Supports string, long, integer, boolean, decimal, date and date-time values
 * with typed getters and setters.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash</p>
 */
public interface RegistryService {

    /**
     * @param name registry key
     * @return string value, or {@code null} when not set
     */
    String getString(String name);

    /**
     * @param name registry key
     * @return long value, or {@code null} when not set
     */
    Long getLong(String name);

    /**
     * @param name registry key
     * @return integer value, or {@code null} when not set
     */
    Integer getInt(String name);

    /**
     * @param name registry key
     * @return boolean value, or {@code null} when not set
     */
    Boolean getBoolean(String name);

    /**
     * @param name registry key
     * @return decimal value, or {@code null} when not set
     */
    BigDecimal getDecimal(String name);

    /**
     * Stores a string value.
     *
     * @param name  registry key
     * @param value value to store
     */
    void putString(String name, String value);

    /**
     * Stores a long value.
     *
     * @param name  registry key
     * @param value value to store
     */
    void putLong(String name, Long value);

    /**
     * Stores an integer value.
     *
     * @param name  registry key
     * @param value value to store
     */
    void putInt(String name, Integer value);

    /**
     * Stores a boolean value.
     *
     * @param name  registry key
     * @param value value to store
     */
    void putBoolean(String name, Boolean value);

    /**
     * Stores a decimal value.
     *
     * @param name  registry key
     * @param value value to store
     */
    void putDecimal(String name, BigDecimal value);

    /**
     * @param name registry key
     * @return date-time value, or {@code null} when not set
     */
    LocalDateTime getDateTime(String name);

    /**
     * @param name registry key
     * @return date value, or {@code null} when not set
     */
    LocalDate getDate(String name);

    /**
     * Stores a date-time value.
     *
     * @param name  registry key
     * @param value value to store
     */
    void putDateTime(String name, LocalDateTime value);

    /**
     * Stores a date value.
     *
     * @param name  registry key
     * @param value value to store
     */
    void putDate(String name, LocalDate value);

    /**
     * Returns the stored date-time value, or a default minimum timestamp when not set.
     *
     * <p>The default is useful for CDC scenarios that need a sensible starting point.</p>
     *
     * @param name registry key
     * @return date-time value, or default when not set
     */
    LocalDateTime getTimeStamp(String name);

    /**
     * Stores a timestamp, typically the time of the last successfully processed data.
     *
     * @param name  registry key
     * @param value timestamp to store
     */
    void putTimeStamp(String name, LocalDateTime value);

    /**
     * Returns the stored boolean and optionally updates it.
     *
     * @param name registry key
     * @param val  new value to set when the key exists
     * @return current boolean value
     */
    Boolean getWithUpdate(String name, Boolean val);

    /**
     * @return all registry entries as raw documents
     */
    List<Document> getAll();

    /**
     * Removes a key from the registry.
     *
     * @param name registry key to delete
     */
    void delete(String name);
}
