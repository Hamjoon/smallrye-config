package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test for {@link ConfigurableConfigSource#getValue(String)}.
 */
public class ConfigurableConfigSource_getValue_3_STest {

    /**
     * Simple in‑memory implementation of {@link ConfigurableConfigSource}
     * that stores properties in the map provided by the base class.
     */
    private static class SimpleConfigSource extends ConfigurableConfigSource {
        SimpleConfigSource() {
            // name and ordinal are required by the {@link ConfigurableConfigSource} constructor
            super("simple-test-source", 100);
        }

        /** Adds or replaces a property in the source. */
        void set(String key, String value) {
            // {@link ConfigurableConfigSource} already provides a {@code setValue} method
            setValue(key, value);
        }
    }

    @Test
    public void testGetValue() {
        SimpleConfigSource source = new SimpleConfigSource();

        // Populate the source with a known property.
        source.set("app.timeout", "30s");
        source.set("app.enabled", "true");

        // Existing keys must return the correct values.
        assertEquals("30s", source.getValue("app.timeout"));
        assertEquals("true", source.getValue("app.enabled"));

        // A missing key must return {@code null}.
        assertNull(source.getValue("app.missing"));
    }
}
