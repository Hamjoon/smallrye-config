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
        // Arrange: create the config source that reads the current process environment
        EnvConfigSource source = new EnvConfigSource();

        // Act: obtain the properties map
        Map<String, String> properties = source.getProperties();

        // Assert: the map is not null
        assertNotNull("The properties map must not be null", properties);

        // Assert: the map contains exactly the same entries as System.getenv()
        Map<String, String> env = System.getenv();
        assertEquals("The properties map should contain the same entries as System.getenv()", env, properties);

        // Assert: the returned map is a copy (modifying it must not affect the original environment map)
        assertNotSame("The properties map should be a copy, not the same instance as System.getenv()", env, properties);

        // Try to modify the returned map – this should not affect the original environment map
        properties.put("TEST_KEY", "TEST_VALUE");
        assertFalse("Modifying the returned map must not affect System.getenv()", env.containsKey("TEST_KEY"));
        // Clean up the test entry to avoid side‑effects for other tests
        properties.remove("TEST_KEY");
    }
}
