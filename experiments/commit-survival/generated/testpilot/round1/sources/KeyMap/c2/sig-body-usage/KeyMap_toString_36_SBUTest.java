package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class KeyMap_toString_36_SBUTest {

    @Test
    public void testToString() {
        // Empty map should produce "{}"
        KeyMap emptyMap = new KeyMap();
        assertEquals("{}", emptyMap.toString());

        // Populate a map with a few entries
        KeyMap map = new KeyMap();
        map.put("foo.bar", "baz");
        map.put("hello", "world");
        map.put("number", "42");

        String result = map.toString();

        // The string representation should be surrounded by braces
        assertTrue("Result should start with '{'", result.startsWith("{"));
        assertTrue("Result should end with '}'", result.endsWith("}"));

        // All key‑value pairs must be present in the output
        assertThat(result, Matchers.containsString("foo.bar=baz"));
        assertThat(result, Matchers.containsString("hello=world"));
        assertThat(result, Matchers.containsString("number=42"));

        // The commas separating entries should be present (order is not guaranteed)
        // Verify that there are exactly three key‑value pairs by counting commas
        int commaCount = result.length() - result.replace(",", "").length();
        assertEquals("There should be two commas separating three entries", 2, commaCount);
    }
}
