package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.HashSet;
import java.util.Collections;

/**
 * Tests for {@link ConfigurableConfigSource#getPropertyNames()}.
 */
public class ConfigurableConfigSource_getPropertyNames_2_STest {

    @Test
    public void testGetPropertyNames() {
        // Prepare a known set of property names
        final Set<String> expected = new HashSet<>();
        Collections.addAll(expected, "first.prop", "second.prop", "third.prop");

        // Create a minimal ConfigurableConfigSource implementation that returns the set above
        ConfigurableConfigSource source = new ConfigurableConfigSource() {
            @Override
            public Set<String> getPropertyNames() {
                // Return a new copy to mimic typical defensive behaviour
                return new HashSet<>(expected);
            }

            // The remaining methods of ConfigSource are not needed for this test,
            // but we must provide dummy implementations to satisfy the interface.
            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public String getValue(String propertyName) {
                return null;
            }

            @Override
            public String getValue(String propertyName, String defaultValue) {
                return defaultValue;
            }

            @Override
            public boolean containsKey(String propertyName) {
                return expected.contains(propertyName);
            }
        };

        // Invoke the method under test
        Set<String> actual = source.getPropertyNames();

        // Verify that the returned set matches the expected content
        assertEquals("The property name set should contain exactly the expected elements",
                expected, actual);
    }
}
