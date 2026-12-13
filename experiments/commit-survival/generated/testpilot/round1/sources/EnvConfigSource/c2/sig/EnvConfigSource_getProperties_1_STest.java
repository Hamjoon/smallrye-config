package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;

/**
 * Tests for {@link EnvConfigSource#getProperties()}.
 */
public class EnvConfigSource_getProperties_1_STest {

    @Test
    public void testGetProperties() {
        // Arrange: create the source (it reads the current process environment)
        EnvConfigSource source = new EnvConfigSource();

        // Act: obtain the properties map
        Map<String, String> properties = source.getProperties();

        // Assert: the map must be non‑null and contain the same entries as System.getenv()
        assertNotNull("The properties map must not be null", properties);
        Map<String, String> env = System.getenv();
        assertEquals("The properties map should contain exactly the same entries as System.getenv()", env, properties);

        // Additionally, verify that a well‑known environment variable (if present) is correctly exposed
        if (env.containsKey("PATH")) {
            assertThat("The PATH variable should be present with the correct value",
                    properties, Matchers.hasEntry("PATH", env.get("PATH")));
        }
    }
}
