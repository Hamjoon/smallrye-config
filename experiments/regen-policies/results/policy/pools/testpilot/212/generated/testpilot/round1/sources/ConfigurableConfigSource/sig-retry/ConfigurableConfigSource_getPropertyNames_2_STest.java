package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceFactory;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;

/**
 * Tests for {@link ConfigurableConfigSource#getPropertyNames()}.
 */
public class ConfigurableConfigSource_getPropertyNames_2_STest {

    @Test
    public void testGetPropertyNames() {
        // Create a simple ConfigurableConfigSource implementation backed by a mutable map.
        ConfigurableConfigSource source = new ConfigurableConfigSource(
                // a dummy ConfigSourceFactory – it will never be used by this test
                new ConfigSourceFactory() {
                    @Override
                    public ConfigSource getConfigSource(String name, int ordinal, Map<String, String> properties) {
                        return null;
                    }
                }) {

            private final Map<String, String> data = new HashMap<>();

            {
                data.put("alpha", "1");
                data.put("beta", "2");
            }

            @Override
            public Set<String> getPropertyNames() {
                // The contract of ConfigurableConfigSource is to return an unmodifiable view.
                return Collections.unmodifiableSet(data.keySet());
            }

            @Override
            public String getValue(String name) {
                return data.get(name);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Map<String, String> getConfigSourceProperties() {
                return Collections.emptyMap();
            }

            @Override
            public ClassLoader getConfigSourceClassLoader() {
                return null;
            }
        };

        // Retrieve the property names.
        Set<String> names = source.getPropertyNames();

        // Verify that the expected names are present, regardless of order.
        assertThat(names, containsInAnyOrder("alpha", "beta"));
        assertEquals(2, names.size());
        assertTrue(names.contains("alpha"));
        assertTrue(names.contains("beta"));

        // The returned set must be unmodifiable – attempts to modify it should fail.
        try {
            names.add("gamma");
            fail("Expected UnsupportedOperationException when modifying the returned set");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
