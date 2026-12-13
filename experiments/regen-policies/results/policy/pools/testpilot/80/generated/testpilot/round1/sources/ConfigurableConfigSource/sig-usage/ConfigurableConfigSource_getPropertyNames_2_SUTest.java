package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.Set;
import java.util.LinkedHashMap;

/**
 * Tests for {@link ConfigurableConfigSource#getPropertyNames()}.
 */
public class ConfigurableConfigSource_getPropertyNames_2_SUTest {

    /**
     * Simple {@link ConfigurableConfigSource} implementation that delegates to a supplied map.
     */
    private static class TestConfigSource implements ConfigurableConfigSource {
        private final Map<String, String> configuration;

        TestConfigSource(Map<String, String> configuration) {
            this.configuration = configuration;
        }

        @Override
        public String getName() {
            return "test-config-source";
        }

        @Override
        public int getOrdinal() {
            return 100;
        }

        @Override
        public String getValue(String propertyName) {
            return configuration.get(propertyName);
        }

        @Override
        public Set<String> getPropertyNames() {
            return configuration.keySet();
        }
    }

    @Test
    public void testGetPropertyNames() {
        // Arrange: create a map with a known set of properties
        Map<String, String> config = new LinkedHashMap<>();
        config.put("my.prop.one", "123");
        config.put("my.prop.two", "456");
        config.put("my.prop.three", "789");

        ConfigurableConfigSource source = new TestConfigSource(config);

        // Act: retrieve the property names from the source
        Set<String> propertyNames = source.getPropertyNames();

        // Assert: the returned set matches the keys of the underlying map
        assertEquals("The property names should match the keys of the configuration map",
                     config.keySet(), propertyNames);
    }
}
