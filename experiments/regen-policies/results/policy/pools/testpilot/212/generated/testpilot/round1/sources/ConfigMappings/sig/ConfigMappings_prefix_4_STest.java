package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappings_prefix_4_STest {

    @Test
    public void testPrefix() {
        // normal concatenation
        assertEquals("my.prefix.path", ConfigMappings.prefix("my.prefix", "path"));

        // prefix already ends with a dot and path starts with a dot – only one dot should appear
        assertEquals("my.prefix.path", ConfigMappings.prefix("my.prefix.", ".path"));

        // empty prefix – result should be the path unchanged
        assertEquals("only.path", ConfigMappings.prefix("", "only.path"));

        // empty path – result should be the prefix unchanged
        assertEquals("only.prefix", ConfigMappings.prefix("only.prefix", ""));

        // both empty – result should be empty string
        assertEquals("", ConfigMappings.prefix("", ""));
    }
}
