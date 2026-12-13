package io.smallrye.config;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests the {@link EnvConfigSource#getProperties()} method.
 *
 * The test verifies that:
 * <ul>
 *   <li>The returned map contains exactly the entries that were supplied to the source.</li>
 *   <li>The map is unmodifiable – attempts to change it result in {@link UnsupportedOperationException}.</li>
 *   <li>Subsequent changes to the original map used to construct the source do not affect the source’s view.</li>
 * </ul>
 */
public class EnvConfigSource_getProperties_1_SUTest {

    @Test
    public void testGetProperties() throws Exception {
        // --- arrange ---------------------------------------------------------
        // Create a mutable map that mimics environment variables.
        Map<String, String> originalEnv = new HashMap<>();
        originalEnv.put("TEST_KEY", "value1");
        originalEnv.put("ANOTHER_KEY", "value2");

        // EnvConfigSource does not expose a constructor that accepts a map.
        // It only has a constructor that takes an ordinal (int).  We therefore
        // instantiate it with a dummy ordinal and inject our map via reflection.
        EnvConfigSource configSource = new EnvConfigSource(0);

        // Inject the map into the private 'env' field.
        Field envField = EnvConfigSource.class.getDeclaredField("env");
        envField.setAccessible(true);
        // Use an unmodifiable copy to mimic the real implementation's behaviour.
        envField.set(configSource, Collections.unmodifiableMap(new HashMap<>(originalEnv)));

        // --- act -------------------------------------------------------------
        Map<String, String> properties = configSource.getProperties();

        // --- assert ----------------------------------------------------------
        // 1. The returned map must contain exactly the same entries.
        assertEquals("The properties map should match the supplied environment map",
                originalEnv, properties);

        // 2. The map must be unmodifiable.
        try {
            properties.put("NEW_KEY", "newValue");
            fail("Expected UnsupportedOperationException when modifying the properties map");
        } catch (UnsupportedOperationException expected) {
            // expected – the map is immutable
        }

        // 3. Changes to the original map after construction must not be reflected.
        originalEnv.put("ADDED_LATER", "laterValue");
        assertFalse("The config source should not see changes made to the original map after construction",
                configSource.getProperties().containsKey("ADDED_LATER"));
    }
}
