package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappings_prefix_4_SBTest {

    @Test
    public void testPrefix() {
        // Normal concatenation without any leading/trailing dots
        assertEquals("my.prefix.path", ConfigMappings.prefix("my.prefix", "path"));

        // Prefix already ends with a dot
        assertEquals("my.prefix.path", ConfigMappings.prefix("my.prefix.", "path"));

        // Path starts with a dot
        assertEquals("my.prefix.path", ConfigMappings.prefix("my.prefix", ".path"));

        // Both prefix ends with a dot and path starts with a dot
        // The current implementation does not collapse duplicate dots, so we expect a double dot here.
        assertEquals("my.prefix..path", ConfigMappings.prefix("my.prefix.", ".path"));

        // Empty prefix should return the path unchanged
        assertEquals("path", ConfigMappings.prefix("", "path"));

        // Empty path should return the prefix unchanged
        assertEquals("my.prefix", ConfigMappings.prefix("my.prefix", ""));

        // Null prefix should throw NullPointerException
        try {
            ConfigMappings.prefix(null, "path");
            fail("Expected NullPointerException for null prefix");
        } catch (NullPointerException expected) {
            // expected
        }

        // Null path should throw NullPointerException
        try {
            ConfigMappings.prefix("my.prefix", null);
            fail("Expected NullPointerException for null path");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
