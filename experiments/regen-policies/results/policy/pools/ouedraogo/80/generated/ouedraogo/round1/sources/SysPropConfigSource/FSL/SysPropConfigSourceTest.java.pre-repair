package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link SysPropConfigSource}.
 * <p>
 * The tests manipulate real JVM system properties (via {@link System#setProperty}
 * and {@link System#clearProperty}) because the implementation under test reads
 * directly from {@code System.getProperties()}.  All modifications are wrapped
 * in {@code try/finally} blocks so that the original state is restored after each
 * test, avoiding side‑effects for other tests.
 */
public class SysPropConfigSourceTest {

    /**
     * Verify that the default name and ordinal are set correctly when no
     * {@code config_ordinal} system property is present.
     */
    @Test
    public void defaultNameAndOrdinal() {
        // Ensure the ordinal property is not set
        String originalOrdinal = System.getProperty("config_ordinal");
        if (originalOrdinal != null) {
            System.clearProperty("config_ordinal");
        }

        try {
            SysPropConfigSource source = new SysPropConfigSource();
            assertEquals("SysPropConfigSource", source.getName());
            // The default ordinal is defined as 400 in the class
            assertEquals(400, source.getOrdinal());
        } finally {
            // Restore original ordinal property if it existed
            if (originalOrdinal != null) {
                System.setProperty("config_ordinal", originalOrdinal);
            }
        }
    }

    /**
     * Verify that a numeric {@code config_ordinal} system property overrides the default.
     */
    @Test
    public void ordinalFromSystemProperty() {
        String original = System.getProperty("config_ordinal");
        System.setProperty("config_ordinal", "1234");
        try {
            SysPropConfigSource source = new SysPropConfigSource();
            assertEquals(1234, source.getOrdinal());
        } finally {
            // Cleanup
            if (original != null) {
                System.setProperty("config_ordinal", original);
            } else {
                System.clearProperty("config_ordinal");
            }
        }
    }

    /**
     * Verify that {@link SysPropConfigSource#getValue(String)} returns the
     * current system property value, or {@code null} if the property is not set.
     */
    @Test
    public void getValueReflectsSystemProperties() {
        String key = "sysprop.test.key";
        String original = System.getProperty(key);
        System.clearProperty(key); // ensure not set

        try {
            SysPropConfigSource source = new SysPropConfigSource();

            // Property not present → null
            assertNull(source.getValue(key));

            // Set a value and verify it is returned
            System.setProperty(key, "value1");
            assertEquals("value1", source.getValue(key));

            // Change the value and verify the new value is returned
            System.setProperty(key, "value2");
            assertEquals("value2", source.getValue(key));

            // Empty string is a legitimate value
            System.setProperty(key, "");
            assertEquals("", source.getValue(key));
        } finally {
            // Restore original state
            if (original != null) {
                System.setProperty(key, original);
            } else {
                System.clearProperty(key);
            }
        }
    }

    /**
     * Verify that {@link SysPropConfigSource#getProperties()} returns an
     * unmodifiable map that reflects the current system properties.
     */
    @Test
    public void propertiesMapIsCurrentAndUnmodifiable() {
        String key = "sysprop.map.test";
        String original = System.getProperty(key);
        System.clearProperty(key);

        try {
            SysPropConfigSource source = new SysPropConfigSource();

            // Initially the key should not be present
            Map<String, String> props1 = source.getProperties();
            assertFalse(props1.containsKey(key));

            // Add a property and verify that a fresh call sees it
            System.setProperty(key, "present");
            Map<String, String> props2 = source.getProperties();
            assertTrue(props2.containsKey(key));
            assertEquals("present", props2.get(key));

            // Verify the map is unmodifiable
            try {
                props2.put("another", "value");
                fail("Expected UnsupportedOperationException when modifying the properties map");
            } catch (UnsupportedOperationException expected) {
                // expected
            }
        } finally {
            // Restore original state
            if (original != null) {
                System.setProperty(key, original);
            } else {
                System.clearProperty(key);
            }
        }
    }

    /**
     * Verify that {@link SysPropConfigSource#getPropertyNames()} returns the same
     * set as the key set of {@link #getProperties()}.
     */
    @Test
    public void propertyNamesMatchKeySet() {
        String key1 = "sysprop.name.test1";
        String key2 = "sysprop.name.test2";

        String original1 = System.getProperty(key1);
        String original2 = System.getProperty(key2);

        System.clearProperty(key1);
        System.clearProperty(key2);

        try {
            System.setProperty(key1, "v1");
            System.setProperty(key2, "v2");

            SysPropConfigSource source = new SysPropConfigSource();

            Set<String> names = source.getPropertyNames();
            Map<String, String> props = source.getProperties();

            assertEquals(props.keySet(), names);
            assertTrue(names.contains(key1));
            assertTrue(names.contains(key2));
        } finally {
            // Restore original values
            if (original1 != null) {
                System.setProperty(key1, original1);
            } else {
                System.clearProperty(key1);
            }
            if (original2 != null) {
                System.setProperty(key2, original2);
            } else {
                System.clearProperty(key2);
            }
        }
    }
}
