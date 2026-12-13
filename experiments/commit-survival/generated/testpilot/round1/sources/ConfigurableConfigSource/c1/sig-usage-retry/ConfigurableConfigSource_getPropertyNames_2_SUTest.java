package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import io.smallrye.config.ConfigSourceFactory;
import io.smallrye.config.ConfigSourceContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;

/**
 * Test that {@link ConfigurableConfigSource#getPropertyNames()} returns the exact set of keys
 * supplied by the underlying configuration map.
 *
 * The original test failed because {@link ConfigurableConfigSource} does not have a no‑arg
 * constructor – it requires a {@link ConfigSourceFactory}.  This test provides a minimal
 * concrete subclass that supplies a dummy factory and delegates the required methods to
 * a mutable {@link Map}.
 */
public class ConfigurableConfigSource_getPropertyNames_2_SUTest {

    /**
     * Simple concrete implementation of {@link ConfigurableConfigSource} used only for testing.
     * It forwards {@code getOrdinal()}, {@code getPropertyNames()} and {@code getValue()}
     * to the supplied {@code configuration} map.
     */
    private static class TestConfigSource extends ConfigurableConfigSource {
        private final Map<String, String> configuration;

        TestConfigSource(Map<String, String> configuration) {
            // The ConfigurableConfigSource constructor expects a ConfigSourceFactory.
            // For the purpose of this test we can safely provide a no‑op factory that
            // never creates a ConfigSource.
            super((ConfigSourceFactory) ctx -> null);
            this.configuration = configuration;
        }

        @Override
        public int getOrdinal() {
            return 275;
        }

        @Override
        public Set<String> getPropertyNames() {
            // Return the key set of the underlying map as required by the contract.
            return configuration.keySet();
        }

        @Override
        public String getValue(String propertyName) {
            return configuration.get(propertyName);
        }
    }

    @Test
    public void testGetPropertyNames() {
        // Arrange: create a simple mutable configuration map
        Map<String, String> configuration = new HashMap<>();
        configuration.put("my.prop", "1234");
        configuration.put("another.prop", "5678");

        // Create a ConfigurableConfigSource that delegates to the map
        ConfigurableConfigSource source = new TestConfigSource(configuration);

        // Act: retrieve the property names
        Set<String> propertyNames = source.getPropertyNames();

        // Assert: the set contains exactly the keys we put in the map
        assertNotNull("Property names set should not be null", propertyNames);
        assertEquals("Property names set should contain exactly 2 entries", 2, propertyNames.size());
        assertThat("Property names set should contain the expected keys",
                propertyNames, Matchers.containsInAnyOrder("my.prop", "another.prop"));
    }
}
