package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests the {@link EnvConfigSource#getValue(String)} method.
 *
 * <p>
 * The {@code EnvConfigSource} reads values from {@code System.getenv()}.  To make the test
 * deterministic we create an instance using the public constructor and then replace the
 * internal {@code env} map (which holds the environment variables) via reflection with a
 * synthetic map that we control.
 * </p>
 */
public class EnvConfigSource_getValue_3_SBUTest {

    @Test
    public void testGetValue() throws Exception {
        // Prepare a synthetic environment map
        Map<String, String> env = new HashMap<>();
        env.put("TEST_KEY", "testValue");
        env.put("EMPTY_KEY", ""); // a key with an empty string value

        // Create the EnvConfigSource using the public constructor (ordinal is the only argument)
        EnvConfigSource source = new EnvConfigSource();

        // Replace the internal environment map with our synthetic one
        Field envField = EnvConfigSource.class.getDeclaredField("env");
        envField.setAccessible(true);
        envField.set(source, env);

        // Existing key should return its associated value
        assertEquals("testValue", source.getValue("TEST_KEY"));

        // A key that maps to an empty string should return the empty string (not null)
        assertEquals("", source.getValue("EMPTY_KEY"));

        // A key that is not present should return null
        assertNull(source.getValue("MISSING_KEY"));
    }
}
