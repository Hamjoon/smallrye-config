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
        assertEquals("default‑value", map.getRootValueOrDefault("default‑value"));
        assertNull(map.getRootValueOrDefault(null));

        // 2. Add a root entry (empty string key) and verify it is returned instead of the default
        map.put("", "root‑value");
        assertEquals("root‑value", map.getRootValueOrDefault("default‑value"));
        assertEquals("root‑value", map.getRootValueOrDefault(null));

        // 3. Adding non‑root entries must not affect the root lookup
        map.put("some.key", "some‑value");
        map.put("another.key", "another‑value");
        assertEquals("root‑value", map.getRootValueOrDefault("default‑value"));
    }
}
