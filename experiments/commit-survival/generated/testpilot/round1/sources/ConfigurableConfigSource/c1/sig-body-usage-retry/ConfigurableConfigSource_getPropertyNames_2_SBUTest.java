package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import io.smallrye.config.ConfigSourceFactory;
import io.smallrye.config.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import java.util.List;
import java.util.Collections;

/**
 * Tests the {@link ConfigurableConfigSource#getPropertyNames()} method.
 */
public class ConfigurableConfigSource_getPropertyNames_2_SBUTest {

    @Test
    public void testGetPropertyNames() {
        // Prepare a map that will be returned by the ConfigurableConfigSource implementation
        Map<String, String> properties = new HashMap<>();
        properties.put("alpha", "1");
        properties.put("beta", "2");
        properties.put("gamma", "3");

        // Minimal ConfigSourceFactory implementation required by ConfigurableConfigSource's constructor
        ConfigSourceFactory dummyFactory = new ConfigSourceFactory() {
            @Override
            public List<ConfigSource> getConfigSources(ClassLoader classLoader, Map<String, String> props) {
                // No additional config sources are needed for this test
                return Collections.emptyList();
            }
        };

        // Minimal ConfigurableConfigSource implementation that delegates to the map above
        ConfigurableConfigSource source = new ConfigurableConfigSource(dummyFactory) {
            @Override
            public String getName() {
                return "testSource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Map<String, String> getProperties() {
                return properties;
            }

            @Override
            public String getValue(String propertyName) {
                return properties.get(propertyName);
            }
        };

        // Invoke the method under test
        Set<String> propertyNames = source.getPropertyNames();

        // Verify that the returned set matches the keys of the underlying map
        assertEquals("The property name set should equal the map's key set", properties.keySet(), propertyNames);
        // Additional Hamcrest check for clearer failure messages
        assertThat("Property names should contain all expected keys", propertyNames,
                Matchers.containsInAnyOrder("alpha", "beta", "gamma"));
    }
}
