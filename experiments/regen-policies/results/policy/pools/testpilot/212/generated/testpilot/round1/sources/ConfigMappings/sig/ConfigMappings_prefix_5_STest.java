package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappings_prefix_5_STest {

    @Test
    public void testPrefix() {
        StringBuilder sb = new StringBuilder();

        // both prefix and path are non‑empty
        String result1 = ConfigMappings.prefix("my.prefix", "my.path", sb);
        assertEquals("my.prefix.my.path", result1);
        assertSame("Result should be the same instance as sb.toString()", result1, sb.toString());

        // prefix is empty, path non‑empty
        sb.setLength(0);
        String result2 = ConfigMappings.prefix("", "onlyPath", sb);
        assertEquals("onlyPath", result2);
        assertSame(result2, sb.toString());

        // path is empty, prefix non‑empty
        sb.setLength(0);
        String result3 = ConfigMappings.prefix("onlyPrefix", "", sb);
        assertEquals("onlyPrefix", result3);
        assertSame(result3, sb.toString());

        // both prefix and path are empty
        sb.setLength(0);
        String result4 = ConfigMappings.prefix("", "", sb);
        assertEquals("", result4);
        assertSame(result4, sb.toString());

        // null handling – treat null as empty string
        sb.setLength(0);
        String result5 = ConfigMappings.prefix(null, "pathOnly", sb);
        assertEquals("pathOnly", result5);
        assertSame(result5, sb.toString());

        sb.setLength(0);
        String result6 = ConfigMappings.prefix("prefixOnly", null, sb);
        assertEquals("prefixOnly", result6);
        assertSame(result6, sb.toString());

        sb.setLength(0);
        String result7 = ConfigMappings.prefix(null, null, sb);
        assertEquals("", result7);
        assertSame(result7, sb.toString());
    }
}
