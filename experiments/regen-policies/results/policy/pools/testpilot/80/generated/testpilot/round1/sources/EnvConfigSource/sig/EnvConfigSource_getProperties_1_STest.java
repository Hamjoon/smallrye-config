package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link EnvConfigSource#getProperties()}.
 */
public class EnvConfigSource_getProperties_1_STest {

    @Test
    public void testGetProperties() {
        // Create the config source that reads from the real environment
        EnvConfigSource source = new EnvConfigSource();

        // Retrieve the properties map
        Map<String, String> props = source.getProperties();

        // The map must never be {@code null}
        assertNotNull("The properties map must not be null", props);

        // The map must contain at least one entry (the environment is never empty)
        assertFalse("The properties map must not be empty", props.isEmpty());

        // The map returned by EnvConfigSource is expected to be immutable.
        // Attempting to modify it should throw an UnsupportedOperationException.
        try {
            props.put("TEST_KEY", "value");
            fail("The properties map should be immutable and reject put operations");
        } catch (UnsupportedOperationException expected) {
            // expected – the map is immutable
        }

        // Verify that a well‑known environment variable (if present) is correctly exposed.
        String path = System.getenv("PATH");
        if (path != null) {
            assertEquals("The value of PATH should match the system environment", path, props.get("PATH"));
        }
    }
}
