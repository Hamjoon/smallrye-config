package io.smallrye.config;

import io.smallrye.config.ConfigValueMapStringView;
import io.smallrye.config.ConfigValue;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ConfigValueMapStringView_get_5_SUTest {

    @Test
    public void testGet() {
        // Arrange – create a backing map with two distinct raw String values
        Map<String, String> backing = new HashMap<>();
        backing.put("foo", "valueFoo");
        backing.put("bar", "valueBar");

        // The class under test – the constructor expects the backing map,
        // a prefix (empty for this test) and a source ordinal (0 for simplicity)
        ConfigValueMapStringView view = new ConfigValueMapStringView(backing, "", 0);

        // Act & Assert – existing keys return a ConfigValue whose value matches the raw string
        ConfigValue fooConfig = view.get("foo");
        assertNotNull("Expected a ConfigValue for key \"foo\"", fooConfig);
        assertEquals("valueFoo", fooConfig.getValue());

        ConfigValue barConfig = view.get("bar");
        assertNotNull("Expected a ConfigValue for key \"bar\"", barConfig);
        assertEquals("valueBar", barConfig.getValue());

        // Act & Assert – unknown String key returns null
        assertNull("Unknown key should return null", view.get("baz"));

        // Act & Assert – non‑String key should also return null (per Map contract)
        assertNull("Non‑String key should return null", view.get(123));
    }
}
