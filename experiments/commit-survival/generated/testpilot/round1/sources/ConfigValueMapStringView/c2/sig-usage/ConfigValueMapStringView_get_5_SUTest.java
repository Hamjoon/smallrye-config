package io.smallrye.config;

import io.smallrye.config.ConfigValueMapStringView;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ConfigValueMapStringView_get_5_SUTest {

    @Test
    public void testGet() {
        // Arrange – create a backing map with two distinct ConfigValue instances
        ConfigValue valueFoo = Mockito.mock(ConfigValue.class);
        ConfigValue valueBar = Mockito.mock(ConfigValue.class);

        Map<String, ConfigValue> backing = new HashMap<>();
        backing.put("foo", valueFoo);
        backing.put("bar", valueBar);

        // The class under test
        ConfigValueMapStringView view = new ConfigValueMapStringView(backing);

        // Act & Assert – existing keys return the exact ConfigValue instance
        assertSame("Expected the same ConfigValue for key \"foo\"", valueFoo, view.get("foo"));
        assertSame("Expected the same ConfigValue for key \"bar\"", valueBar, view.get("bar"));

        // Act & Assert – unknown String key returns null
        assertNull("Unknown key should return null", view.get("baz"));

        // Act & Assert – non‑String key should also return null (per Map contract)
        assertNull("Non‑String key should return null", view.get(123));
    }
}
