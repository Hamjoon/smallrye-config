package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class KeyMap_toString_36_SBTest {

    @Test
    public void testToString() {
        // Empty map should produce "{}"
        KeyMap empty = new KeyMap();
        assertEquals("{}", empty.toString());

        // Populate a map and verify the string representation contains the expected entries
        KeyMap map = new KeyMap();
        map.put("foo", "bar");
        map.put("baz", "qux");

        String result = map.toString();

        // The representation should be a typical map style string:
        // it must start with '{', end with '}', and contain the key‑value pairs.
        assertThat(result, Matchers.allOf(
                Matchers.startsWith("{"),
                Matchers.endsWith("}"),
                Matchers.containsString("foo=bar"),
                Matchers.containsString("baz=qux")
        ));
    }
}
