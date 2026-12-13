package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@link EnvConfigSource#getValue(String)} method.
 */
public class EnvConfigSource_getValue_3_SBUTest {

    @Test
    public void testGetValue() {
        // Prepare a synthetic environment map
        Map<String, String> env = new HashMap<>();
        env.put("TEST_KEY", "testValue");
        env.put("EMPTY_KEY", ""); // a key with an empty string value

        // Create the EnvConfigSource using the test map
        EnvConfigSource source = new EnvConfigSource(env);

        // Existing key should return its associated value
        assertEquals("testValue", source.getValue("TEST_KEY"));

        // A key that maps to an empty string should return the empty string (not null)
        assertEquals("", source.getValue("EMPTY_KEY"));

        // A key that is not present should return null
        assertNull(source.getValue("MISSING_KEY"));
    }
}
