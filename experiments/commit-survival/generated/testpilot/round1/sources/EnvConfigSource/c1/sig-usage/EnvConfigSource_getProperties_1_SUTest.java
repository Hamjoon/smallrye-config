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
public class EnvConfigSource_getProperties_1_SUTest {

    @Test
    public void testGetProperties() {
        // Arrange: create the source under test
        EnvConfigSource source = new EnvConfigSource();

        // Act: obtain the properties map
        Map<String, String> properties = source.getProperties();

        // Assert: the map is not null
        assertNotNull("Properties map must not be null", properties);

        // Assert: the map contains at least one entry (environment is never empty)
        assertThat("Properties map should contain at least one entry", properties.entrySet(),
                Matchers.hasSize(Matchers.greaterThan(0)));

        // Assert: a well‑known environment variable is present (PATH is ubiquitous on most OSes)
        // If PATH is not present we fall back to checking any key exists.
        if (!properties.containsKey("PATH")) {
            // pick the first key, just to guarantee the map is populated
            String anyKey = properties.keySet().iterator().next();
            assertNotNull("First environment key should have a non‑null value", properties.get(anyKey));
        } else {
            assertNotNull("PATH variable should have a non‑null value", properties.get("PATH"));
        }

        // Assert: the returned map is immutable – attempts to modify it must throw
        try {
            properties.put("TEST_KEY", "TEST_VALUE");
            fail("Modifying the properties map should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // Also verify that the source's internal view is not affected by external attempts
        // (i.e., the map is a defensive copy or unmodifiable view)
        Map<String, String> secondRead = source.getProperties();
        assertSame("Subsequent calls should return the same immutable map instance", properties, secondRead);
    }
}
