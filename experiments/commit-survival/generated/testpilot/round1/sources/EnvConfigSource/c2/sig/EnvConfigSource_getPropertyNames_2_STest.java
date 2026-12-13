package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link EnvConfigSource#getPropertyNames()}.
 */
public class EnvConfigSource_getPropertyNames_2_STest {

    @Test
    public void testGetPropertyNames() {
        // Prepare a deterministic environment map
        Map<String, String> fakeEnv = new HashMap<>();
        fakeEnv.put("FOO", "bar");
        fakeEnv.put("BAZ_QUX", "quux");

        // Create the source with the fake environment (the constructor used for testing)
        EnvConfigSource source = new EnvConfigSource(fakeEnv);

        // Invoke the method under test
        Set<String> propertyNames = source.getPropertyNames();

        // Basic sanity checks
        assertNotNull("The returned set must not be null", propertyNames);
        assertEquals("The set size must match the number of entries in the fake environment",
                fakeEnv.size(), propertyNames.size());
        assertTrue("All keys from the fake environment must be present",
                propertyNames.containsAll(fakeEnv.keySet()));

        // The returned set must be immutable – attempts to modify it should fail
        try {
            propertyNames.add("NEW_KEY");
            fail("The set of property names should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
