package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class EnvConfigSource_getValue_3_SBUTest {

    @Test
    public void testGetValue() throws Exception {
        // Prepare a controllable environment map
        Map<String, String> env = new HashMap<>();
        env.put("TEST_KEY", "value1");
        env.put("ANOTHER_KEY", "value2");

        // Create the EnvConfigSource using the default constructor
        EnvConfigSource source = new EnvConfigSource();

        // Inject our test map into the private 'env' field via reflection
        Field envField = EnvConfigSource.class.getDeclaredField("env");
        envField.setAccessible(true);
        envField.set(source, env);

        // Existing key – should return the associated value
        assertEquals("value1", source.getValue("TEST_KEY"));

        // Non‑existent key – should return null
        assertNull(source.getValue("MISSING_KEY"));

        // Verify that the lookup is case‑sensitive (environment variables are case‑sensitive on most platforms)
        assertNull(source.getValue("test_key"));
    }
}
