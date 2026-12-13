package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_getRootValueOrDefault_8_STest {

    @Test
    public void testGetRootValueOrDefault() {
        // Create an empty KeyMap – no root entry present
        KeyMap<String> emptyMap = new KeyMap<>();
        assertEquals("default", emptyMap.getRootValueOrDefault("default"));

        // Add a root entry (empty string key) and verify it is returned
        emptyMap.put("", "rootValue");
        assertEquals("rootValue", emptyMap.getRootValueOrDefault("default"));

        // Replace the root entry with a null value – the method should return null,
        // not the supplied default, because a root entry exists (even though its value is null)
        emptyMap.put("", null);
        assertNull(emptyMap.getRootValueOrDefault("default"));

        // When the default value itself is null, the method should still return the
        // (null) root value, confirming that the default is only used when no root entry exists
        assertNull(emptyMap.getRootValueOrDefault(null));

        // Finally, verify that a map without a root entry returns the supplied default,
        // even when the default is null
        KeyMap<String> noRootMap = new KeyMap<>();
        assertNull(noRootMap.getRootValueOrDefault(null));
        assertEquals("fallback", noRootMap.getRootValueOrDefault("fallback"));
    }
}
