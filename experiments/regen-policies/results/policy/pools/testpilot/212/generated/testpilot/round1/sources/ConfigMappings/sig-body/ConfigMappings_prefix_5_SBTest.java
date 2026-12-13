package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappings_prefix_5_SBTest {

    @Test
    public void testPrefix() {
        // 1. prefix is empty → should return the path unchanged, sb untouched
        StringBuilder sb1 = new StringBuilder("base");
        String result1 = ConfigMappings.prefix("", "my.path", sb1);
        assertEquals("my.path", result1);
        assertEquals("base", sb1.toString());

        // 2. path is empty → should return the prefix unchanged, sb untouched
        StringBuilder sb2 = new StringBuilder("base");
        String result2 = ConfigMappings.prefix("my.prefix", "", sb2);
        assertEquals("my.prefix", result2);
        assertEquals("base", sb2.toString());

        // 3. path starts with '[' → sb should be appended with the path directly
        StringBuilder sb3 = new StringBuilder("base");
        String result3 = ConfigMappings.prefix("my.prefix", "[0].value", sb3);
        assertEquals("base[0].value", result3);
        assertEquals("base[0].value", sb3.toString());

        // 4. normal path (does not start with '[') → sb should get a leading '.' before the path
        StringBuilder sb4 = new StringBuilder("base");
        String result4 = ConfigMappings.prefix("my.prefix", "sub", sb4);
        assertEquals("base.sub", result4);
        assertEquals("base.sub", sb4.toString());

        // 5. sb initially empty, normal path → result should start with a dot
        StringBuilder sb5 = new StringBuilder();
        String result5 = ConfigMappings.prefix("pre", "sub", sb5);
        assertEquals(".sub", result5);
        assertEquals(".sub", sb5.toString());
    }
}
