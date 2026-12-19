package com.gratex.bl.rql;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Behavior-pinning tests for {@link RequestConfig} static accessors.
 * <p>
 * The published instance lives in a private static field, so the reset helper uses reflection to
 * keep the suite order-independent. The tests drive {@link RequestConfig#init()} directly; the
 * Spring lifecycle that calls it is wiring, not unit behavior.
 */
public class RequestConfigTest {

    @BeforeEach
    public void resetConfig() {
        resetPublishedConfig();
    }

    @AfterEach
    public void clearConfig() {
        resetPublishedConfig();
    }

    @Test
    public void accessorsAreNullWhenNoConfigWasPublished() {
        assertNull(RequestConfig.ignore());
        assertNull(RequestConfig.queryIgnore());
    }

    @Test
    public void initPublishesTheConfiguredValues() {
        new RequestConfig("token", "continue").init();

        assertEquals("token", RequestConfig.ignore());
        assertEquals("continue", RequestConfig.queryIgnore());
    }

    @Test
    public void emptyIgnoreIsReportedAsNull() {
        new RequestConfig("", "continue").init();

        assertNull(RequestConfig.ignore());
        assertEquals("continue", RequestConfig.queryIgnore());
    }

    @Test
    public void nullIgnoreIsReportedAsNull() {
        new RequestConfig(null, "continue").init();

        assertNull(RequestConfig.ignore());
        assertEquals("continue", RequestConfig.queryIgnore());
    }

    @Test
    public void emptyQueryIgnoreIsReportedAsNull() {
        new RequestConfig("token", "").init();

        assertEquals("token", RequestConfig.ignore());
        assertNull(RequestConfig.queryIgnore());
    }

    @Test
    public void nullQueryIgnoreIsReportedAsNull() {
        new RequestConfig("token", null).init();

        assertEquals("token", RequestConfig.ignore());
        assertNull(RequestConfig.queryIgnore());
    }

    @Test
    public void laterInitReplacesThePublishedInstance() {
        new RequestConfig("first", "first").init();
        new RequestConfig("second", "second").init();

        assertEquals("second", RequestConfig.ignore());
        assertEquals("second", RequestConfig.queryIgnore());
    }

    // =====================================================================
    // local fixtures
    // =====================================================================

    private static void resetPublishedConfig() {
        try {
            Field field = RequestConfig.class.getDeclaredField("config");
            field.setAccessible(true);
            field.set(null, null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("cannot reset RequestConfig.config", e);
        }
    }
}
