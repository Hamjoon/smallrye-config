package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link ConfigurableConfigSource#getPropertyNames()}.
 */
public class ConfigurableConfigSource_getPropertyNames_2_SUTest {

    @Test
    public void testGetPropertyNames() {
        // Prepare a simple in‑memory configuration
        final Map<String, String> configuration = new HashMap<>();
        configuration.put("my.prop", "1234");
        configuration.put("another.prop", "5678");

        // Minimal ConfigurableConfigSource implementation backed by the map above.
        // ConfigurableConfigSource requires a ConfigSourceFactory, so we provide a tiny
        // anonymous implementation that delegates to the map.
        ConfigurableConfigSource source = new ConfigurableConfigSource(
                new ConfigSourceFactory() {
                    @Override
                    public String getName() {
                        return "test-source";
                    }

                    @Override
                    public int getOrdinal() {
                        return 275;
                    }

                    @Override
                    public Set<String> getPropertyNames() {
                        return configuration.keySet();
                    }

                    @Override
                    public String getValue(String propertyName) {
                        return configuration.get(propertyName);
                    }
                }) {
            // No additional behaviour required – the abstract class already delegates
            // to the supplied factory.
        };

        // Exercise the method under test
        Set<String> propertyNames = source.getPropertyNames();

        // Verify that the returned set contains exactly the keys we put in the map
        assertThat(propertyNames, Matchers.containsInAnyOrder("my.prop", "another.prop"));
        assertEquals("Unexpected number of property names", 2, propertyNames.size());
    }
}
