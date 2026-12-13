package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_getRootValueOrDefault_8_STest {

    @Test
    public void testGetRootValueOrDefault() {
        // Create an empty KeyMap
        KeyMap<String> map = new KeyMap<>();

        // 1. When no root entry is present the supplied default should be returned
        assertEquals("default-value", map.getRootValueOrDefault("default-value"));
        assertNull(map.getRootValueOrDefault(null));

        // 2. Add a root entry (empty string key) and verify it is returned instead of the default
        // The API stores the root value via setRootValue, not via put("", …)
        map.setRootValue("root-value");
        assertEquals("root-value", map.getRootValueOrDefault("default-value"));
        assertEquals("root-value", map.getRootValueOrDefault(null));

        // 3. Adding non‑root entries must not affect the root lookup
        // Non‑root values are stored as child KeyMap instances whose root value holds the leaf value
        KeyMap<String> child1 = new KeyMap<>();
        child1.setRootValue("some-value");
        map.put("some.key", child1);

        KeyMap<String> child2 = new KeyMap<>();
        child2.setRootValue("another-value");
        map.put("another.key", child2);

        // The root value should still be returned
        assertEquals("root-value", map.getRootValueOrDefault("default-value"));
    }
}
