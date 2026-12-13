package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link ConfigurableConfigSource#getProperties()}.
 */
public class ConfigurableConfigSource_getProperties_1_SUTest {

    @Test
    public void testGetProperties() {
        // Prepare an initial set of properties
        Map<String, String> initial = new HashMap<>();
        initial.put("key1", "value1");
        initial.put("key2", "value2");

        // Create the ConfigurableConfigSource under test.
        // The concrete class in SmallRye provides a constructor
        // (String name, int ordinal, Map<String,String> properties).
        ConfigurableConfigSource source = new ConfigurableConfigSource("testSource", 100, new HashMap<>(initial));

        // Retrieve the properties map and verify its content
        Map<String, String> props = source.getProperties();
        assertEquals("The map should contain the two initial entries", 2, props.size());
        assertThat(props, Matchers.hasEntry("key1", "value1"));
        assertThat(props, Matchers.hasEntry("key2", "value2"));

        // The returned map must be mutable – remove an entry
        props.remove("key1");
        assertNull("Removed key should no longer be present", props.get("key1"));
        assertEquals("Map size should be reduced after removal", 1, props.size());

        // Subsequent calls to getProperties() must reflect the mutation
        Map<String, String> after = source.getProperties();
        assertFalse("The source should no longer contain the removed key", after.containsKey("key1"));
        assertEquals("The source map size should match the mutated size", 1, after.size());
        assertThat(after, Matchers.hasEntry("key2", "value2"));
    }
}
