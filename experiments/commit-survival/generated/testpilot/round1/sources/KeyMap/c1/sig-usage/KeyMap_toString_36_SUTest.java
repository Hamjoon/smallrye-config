package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class KeyMap_toString_36_SUTest {

    @Test
    public void testToString() {
        // Empty map should produce the standard empty map representation
        KeyMap<String> emptyMap = new KeyMap<>();
        assertEquals("{}", emptyMap.toString());

        // Populate a map with a couple of entries, including a dotted key
        KeyMap<String> map = new KeyMap<>();
        map.put("simple", "value1");
        map.put("nested.key", "value2");

        String result = map.toString();

        // The result should contain both entries in the typical Map toString format
        assertThat(result, Matchers.allOf(
                Matchers.containsString("simple=value1"),
                Matchers.containsString("nested.key=value2")
        ));

        // The result should start with '{' and end with '}' (standard Map format)
        assertTrue("Result should start with '{'", result.startsWith("{"));
        assertTrue("Result should end with '}'", result.endsWith("}"));
    }
}
