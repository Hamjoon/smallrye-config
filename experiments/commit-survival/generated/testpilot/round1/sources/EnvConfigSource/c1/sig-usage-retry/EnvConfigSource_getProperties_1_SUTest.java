package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.HashMap;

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

        // Keep a snapshot of the original content for later comparison
        Map<String, String> originalSnapshot = new HashMap<>(properties);

        // Modify the returned map – this should be allowed (the map may be mutable)
        // but such a modification must NOT affect the source's internal view.
        properties.put("TEST_KEY", "TEST_VALUE");

        // Retrieve a fresh view from the source
        Map<String, String> secondRead = source.getProperties();

        // The source must not contain the test entry we added to the previous map
        assertFalse("Source's properties must not contain the externally added key",
                secondRead.containsKey("TEST_KEY"));

        // The fresh view must be equal to the original snapshot (i.e., unchanged)
        assertEquals("Source's properties must match the original snapshot",
                originalSnapshot, secondRead);

        // The source should return a new map instance (defensive copy) or the same immutable view.
        // In either case, the instance must not be the mutable map we altered.
        assertNotSame("Subsequent call should not return the same mutable map instance we modified",
                properties, secondRead);
    }
}
