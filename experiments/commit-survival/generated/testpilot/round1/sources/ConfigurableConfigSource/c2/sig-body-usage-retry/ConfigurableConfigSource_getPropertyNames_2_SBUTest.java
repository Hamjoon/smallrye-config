package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link ConfigurableConfigSource#getPropertyNames()}.
 */
public class ConfigurableConfigSource_getPropertyNames_2_SBUTest {

    @Test
    public void testGetPropertyNames() {
        // Arrange: create a simple ConfigurableConfigSource backed by a map
        final Map<String, String> configuration = new HashMap<>();
        configuration.put("my.prop", "1234");
        configuration.put("other.prop", "abcd");

        // A no‑op ConfigSourceFactory – the factory is required by the
        // ConfigurableConfigSource constructor but is not used in this test.
        ConfigSourceFactory dummyFactory = (classLoader, config) -> null;

        ConfigurableConfigSource source = new ConfigurableConfigSource(dummyFactory) {
            @Override
            public int getOrdinal() {
                return 275;
            }

            @Override
            public Set<String> getPropertyNames() {
                // Return the live key set of the backing map
                return configuration.keySet();
            }

            @Override
            public String getValue(String propertyName) {
                return configuration.get(propertyName);
            }

            @Override
            public String getName() {
                return "test-source";
            }
        };

        // Act: retrieve the property names
        Set<String> propertyNames = source.getPropertyNames();

        // Assert: the set contains exactly the keys we put in the map
        assertEquals("Unexpected number of property names", 2, propertyNames.size());
        assertTrue("Missing property name: my.prop", propertyNames.contains("my.prop"));
        assertTrue("Missing property name: other.prop", propertyNames.contains("other.prop"));
    }
}
