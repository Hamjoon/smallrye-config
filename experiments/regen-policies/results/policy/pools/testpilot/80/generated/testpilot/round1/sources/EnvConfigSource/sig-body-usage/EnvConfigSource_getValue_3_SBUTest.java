package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

public class EnvConfigSource_getValue_3_SBUTest {

    @Test
    public void testGetValue() {
        // Prepare a controllable environment map
        Map<String, String> env = new HashMap<>();
        env.put("TEST_KEY", "value1");
        env.put("ANOTHER_KEY", "value2");

        // Create the EnvConfigSource with the test map
        EnvConfigSource source = new EnvConfigSource(env);

        // Existing key – should return the associated value
        assertEquals("value1", source.getValue("TEST_KEY"));

        // Non‑existent key – should return null
        assertNull(source.getValue("MISSING_KEY"));

        // Verify that the lookup is case‑sensitive (environment variables are case‑sensitive on most platforms)
        assertNull(source.getValue("test_key"));
    }
}
