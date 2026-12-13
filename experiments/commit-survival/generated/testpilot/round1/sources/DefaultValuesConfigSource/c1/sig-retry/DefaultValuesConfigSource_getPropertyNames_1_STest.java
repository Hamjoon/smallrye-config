package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link DefaultValuesConfigSource#getPropertyNames()}.
 *
 * The {@code DefaultValuesConfigSource} class does not expose a public no‑arg constructor,
 * but it does provide a constructor that accepts a {@code Map<String,String>} of default
 * values.  This test uses that constructor directly, avoiding reflection, and verifies that
 * {@code getPropertyNames()} returns exactly the keys of the supplied map.
 */
public class DefaultValuesConfigSource_getPropertyNames_1_STest {

    @Test
    public void testGetPropertyNames() {
        // Prepare a map with a few distinct entries.
        Map<String, String> defaults = new HashMap<>();
        defaults.put("app.name", "demo");
        defaults.put("app.version", "1.0.0");
        defaults.put("feature.enabled", "true");

        // Create an instance using the constructor that accepts the defaults map.
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(defaults);

        // Invoke the method under test.
        Set<String> propertyNames = source.getPropertyNames();

        // Verify that the returned set contains exactly the keys we supplied.
        assertNotNull("The returned set must not be null", propertyNames);
        assertEquals("The size of the returned set must match the number of injected keys",
                defaults.size(), propertyNames.size());
        assertTrue("All injected keys must be present in the returned set",
                propertyNames.containsAll(defaults.keySet()));
    }
}
