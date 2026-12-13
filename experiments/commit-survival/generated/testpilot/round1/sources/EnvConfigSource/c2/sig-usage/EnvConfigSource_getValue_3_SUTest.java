package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@link EnvConfigSource#getValue(String)} method.
 *
 * The {@code EnvConfigSource} maps a configuration property name to an environment variable name by
 * converting the name to upper‑case and replacing {@code '.'} and {@code '-'} with {@code '_'}. This
 * test verifies that the mapping works as expected and that {@code null} is returned for unknown
 * properties.
 */
public class EnvConfigSource_getValue_3_SUTest {

    @Test
    public void testGetValue() {
        // Prepare a fake environment map
        Map<String, String> fakeEnv = new HashMap<>();
        fakeEnv.put("TEST_FOO_BAR", "bazValue");
        fakeEnv.put("ANOTHER_PROP", "anotherValue");

        // Create the EnvConfigSource using the fake environment
        EnvConfigSource envSource = new EnvConfigSource(fakeEnv);

        // Property names are converted to upper‑case and '.' / '-' become '_' .
        assertEquals("bazValue", envSource.getValue("test.foo.bar"));
        assertEquals("anotherValue", envSource.getValue("another-prop"));

        // Unknown property should yield null
        assertNull(envSource.getValue("non.existent"));
    }
}
