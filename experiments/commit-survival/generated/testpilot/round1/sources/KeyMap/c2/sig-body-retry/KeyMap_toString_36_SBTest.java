package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class KeyMap_toString_36_SBTest {

    @Test
    public void testToString() {
        // Empty map should produce a string that ends with "{}"
        KeyMap empty = new KeyMap();
        String emptyStr = empty.toString();
        assertThat(emptyStr, Matchers.endsWith("{}"));

        // Populate a map and verify the string representation contains the expected entries
        KeyMap map = new KeyMap();
        map.put("foo", "bar");
        map.put("baz", "qux");

        String result = map.toString();

        // The representation should start with the class name, contain the key‑value pairs,
        // and end with a closing brace.
        assertThat(result, Matchers.allOf(
                Matchers.startsWith("KeyMap"),
                Matchers.endsWith("}"),
                Matchers.containsString("foo=bar"),
                Matchers.containsString("baz=qux")
        ));
    }
}
