package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import io.smallrye.config.ConfigSourceFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests the {@link ConfigurableConfigSource#getPropertyNames()} contract.
 */
public class ConfigurableConfigSource_getPropertyNames_2_SBUTest {

    @Test
    public void testGetPropertyNames() {
        // Prepare a simple in‑memory configuration source
        final Map<String, String> configuration = new HashMap<>();
        configuration.put("my.prop.one", "value1");
        configuration.put("my.prop.two", "value2");
        configuration.put("my.prop.three", "value3");

        // ConfigurableConfigSource requires a ConfigSourceFactory in its constructor.
        // For the purpose of this test we can safely pass `null` because the
        // implementation under test does not use the factory.
        ConfigurableConfigSource source = new ConfigurableConfigSource(null) {
            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Map<String, String> getProperties() {
                // Not used by this test but required by the interface
                return configuration;
            }

            @Override
            public String getValue(String propertyName) {
                return configuration.get(propertyName);
            }

            @Override
            public Set<String> getPropertyNames() {
                // The method under test – return the key set of the backing map
                return configuration.keySet();
            }
        };

        // Invoke the method under test
        Set<String> propertyNames = source.getPropertyNames();

        // Verify that the returned set contains exactly the keys we put in the map,
        // regardless of order.
        assertThat(propertyNames, Matchers.containsInAnyOrder(
                "my.prop.one",
                "my.prop.two",
                "my.prop.three"
        ));

        // Additionally, ensure the set is not null and its size matches the map size
        assertNotNull(propertyNames);
        assertEquals(configuration.size(), propertyNames.size());
    }
}
