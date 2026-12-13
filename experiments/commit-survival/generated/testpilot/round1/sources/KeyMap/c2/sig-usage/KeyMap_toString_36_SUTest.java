package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class KeyMap_toString_36_SUTest {

    @Test
    public void testToString() {
        // Empty map should produce "{}"
        KeyMap<String, String> empty = new KeyMap<>();
        assertEquals("{}", empty.toString());

        // Populate a map with a few entries
        KeyMap<String, String> map = new KeyMap<>();
        map.put("foo", "bar");
        map.put("baz", "qux");

        String result = map.toString();

        // Basic structural checks
        assertTrue("Result should start with '{' and end with '}'", result.startsWith("{") && result.endsWith("}"));

        // Verify that each entry appears in the string representation
        assertThat(result, Matchers.allOf(
                Matchers.containsString("foo=bar"),
                Matchers.containsString("baz=qux")
        ));

        // Verify that entries are separated by a comma and a space (the default Map toString format)
        assertThat(result, Matchers.containsString(", "));
    }
}
