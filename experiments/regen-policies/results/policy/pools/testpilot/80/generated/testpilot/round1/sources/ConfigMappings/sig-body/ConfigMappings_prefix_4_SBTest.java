package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappings_prefix_4_SBTest {

    @Test
    public void testPrefix() {
        // Case 1: empty prefix -> should return the path unchanged
        assertEquals("my.path", ConfigMappings.prefix("", "my.path"));
        // Case 2: empty path -> should return the prefix unchanged
        assertEquals("my.prefix", ConfigMappings.prefix("my.prefix", ""));
        // Case 3: path starts with '[' -> should concatenate without dot
        assertEquals("my.prefix[0].value", ConfigMappings.prefix("my.prefix", "[0].value"));
        // Case 4: normal case -> prefix and path separated by a dot
        assertEquals("my.prefix.sub.path", ConfigMappings.prefix("my.prefix", "sub.path"));
        // Additional edge cases
        // Both empty -> empty string
        assertEquals("", ConfigMappings.prefix("", ""));
        // Prefix empty, path starts with '[' -> just the path
        assertEquals("[0].value", ConfigMappings.prefix("", "[0].value"));
        // Prefix non‑empty, path is a single dot (should still add dot)
        assertEquals("pre..", ConfigMappings.prefix("pre", "."));
    }
}
