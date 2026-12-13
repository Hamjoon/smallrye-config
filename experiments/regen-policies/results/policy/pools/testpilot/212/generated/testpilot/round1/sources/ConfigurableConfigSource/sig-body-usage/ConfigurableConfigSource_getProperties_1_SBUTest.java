package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Test for {@link ConfigurableConfigSource#getProperties()}.
 */
public class ConfigurableConfigSource_getProperties_1_SBUTest {

    /**
     * Simple {@link ConfigurableConfigSource} implementation used for testing.
     */
    private static class TestConfigSource implements ConfigurableConfigSource {
        private final Map<String, String> data = new HashMap<>();

        TestConfigSource(Map<String, String> initial) {
            if (initial != null) {
                data.putAll(initial);
            }
        }

        @Override
        public Map<String, String> getProperties() {
            // Return the live map so callers can modify the source directly.
            return data;
        }

        @Override
        public String getValue(String propertyName) {
            return data.get(propertyName);
        }

        @Override
        public String getName() {
            return "test-config-source";
        }

        @Override
        public int getOrdinal() {
            return 0;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.unmodifiableSet(data.keySet());
        }
    }

    @Test
    public void testGetProperties() {
        // Arrange: create a source with two entries
        Map<String, String> initial = new HashMap<>();
        initial.put("key1", "value1");
        initial.put("key2", "value2");
        ConfigurableConfigSource source = new TestConfigSource(initial);

        // Act: obtain the properties map
        Map<String, String> props = source.getProperties();

        // Assert: the map contains the initial entries
        assertThat(props.keySet(), containsInAnyOrder("key1", "key2"));
        assertThat(props.get("key1"), is("value1"));
        assertThat(props.get("key2"), is("value2"));

        // Act: modify the map by removing a key and adding a new one
        props.remove("key1");
        props.put("key3", "value3");

        // Assert: the source reflects these changes
        Map<String, String> after = source.getProperties();
        assertThat(after.keySet(), containsInAnyOrder("key2", "key3"));
        assertNull(after.get("key1"));
        assertThat(after.get("key2"), is("value2"));
        assertThat(after.get("key3"), is("value3"));
    }
}
