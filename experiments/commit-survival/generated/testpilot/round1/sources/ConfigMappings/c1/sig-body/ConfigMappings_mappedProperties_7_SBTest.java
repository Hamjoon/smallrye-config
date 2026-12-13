package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class ConfigMappings_mappedProperties_7_SBTest {

    @ConfigMapping(prefix = "my")
    interface MyConfig {
        String foo();

        String bar();
    }

    @Test
    public void testMappedProperties() {
        // Build the ConfigClassWithPrefix for the test interface
        ConfigMappings.ConfigClassWithPrefix configClass = new ConfigMappings.ConfigClassWithPrefix(MyConfig.class, "my");

        // Input set containing a mix of matching and non‑matching property names
        Set<String> input = new HashSet<>();
        input.add("my.foo");      // should match
        input.add("my.bar");      // should match
        input.add("my.baz");      // does not exist in the mapping
        input.add("other.prop");  // completely unrelated

        // Invoke the method under test
        Set<String> result = ConfigMappings.mappedProperties(configClass, input);

        // Verify that only the properties defined in the mapping are returned
        assertEquals(2, result.size());
        assertTrue(result.contains("my.foo"));
        assertTrue(result.contains("my.bar"));
        assertFalse(result.contains("my.baz"));
        assertFalse(result.contains("other.prop"));
    }
}
