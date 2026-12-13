package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link KeyMap#toString()}.
 */
public class KeyMap_toString_36_SBTest {

    @Test
    public void testToString() {
        // Empty map should produce the standard empty representation
        KeyMap<String, String> map = new KeyMap<>();
        assertEquals("{}", map.toString());

        // Populate the map with a couple of entries
        map.put("foo", "bar");
        map.put("hello", "world");

        // The string representation must contain both entries and be wrapped in braces
        String result = map.toString();
        assertTrue("Result should start with '{' and end with '}'", result.startsWith("{") && result.endsWith("}"));
        assertThat(result, Matchers.allOf(
                Matchers.containsString("foo=bar"),
                Matchers.containsString("hello=world")
        ));
    }
}
