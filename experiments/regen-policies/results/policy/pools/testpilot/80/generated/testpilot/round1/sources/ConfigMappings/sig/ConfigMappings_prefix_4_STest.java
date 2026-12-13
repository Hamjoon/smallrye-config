package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ConfigMappings_prefix_4_STest {

    @Test
    public void testPrefix() {
        // both prefix and path are non‑empty
        assertEquals("my.prefix.value", ConfigMappings.prefix("my.prefix", "value"));
        // prefix ends with a dot, path starts without a dot
        assertEquals("my.prefix.value", ConfigMappings.prefix("my.prefix.", "value"));
        // prefix without dot, path starts with a dot
        assertEquals("my.prefix.value", ConfigMappings.prefix("my.prefix", ".value"));
        // both have dots – method should avoid double dot
        assertEquals("my.prefix.value", ConfigMappings.prefix("my.prefix.", ".value"));
        // empty prefix should return the path unchanged
        assertEquals("value", ConfigMappings.prefix("", "value"));
        // null prefix should behave like empty prefix
        assertEquals("value", ConfigMappings.prefix(null, "value"));
        // empty path should return the prefix unchanged
        assertEquals("my.prefix", ConfigMappings.prefix("my.prefix", ""));
        // null path should behave like empty path
        assertEquals("my.prefix", ConfigMappings.prefix("my.prefix", null));
        // both null – expected to return null (implementation dependent, but we assert null)
        assertNull(ConfigMappings.prefix(null, null));
    }
}
