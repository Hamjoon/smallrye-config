package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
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
public class ConfigurableConfigSource_getPropertyNames_2_SUTest {

    /**
     * Simple in‑memory implementation of {@link ConfigurableConfigSource}
     * that stores properties in a {@link HashMap}.
     */
    static class TestConfigSource implements ConfigurableConfigSource {
        private final Map<String, String> configuration = new HashMap<>();

        void put(String key, String value) {
            configuration.put(key, value);
        }

        @Override
        public Set<String> getPropertyNames() {
            return configuration.keySet();
        }

        @Override
        public String getValue(String propertyName) {
            return configuration.get(propertyName);
        }

        @Override
        public String getName() {
            return "test-config-source";
        }

        @Override
        public int getOrdinal() {
            return 100;
        }
    }

    @Test
    public void testGetPropertyNames() {
        // Arrange – create a source and populate it with known keys
        TestConfigSource source = new TestConfigSource();
        source.put("my.prop.one", "value1");
        source.put("my.prop.two", "value2");
        source.put("my.prop.three", "value3");

        // Act – retrieve the property names
        Set<String> propertyNames = source.getPropertyNames();

        // Assert – the set contains exactly the keys we added
        assertNotNull("Property names set must not be null", propertyNames);
        assertEquals("Unexpected number of property names", 3, propertyNames.size());
        assertThat("Property names differ from expected",
                propertyNames, Matchers.containsInAnyOrder(
                        "my.prop.one", "my.prop.two", "my.prop.three"));
    }
}
