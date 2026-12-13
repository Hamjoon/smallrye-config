package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link KeyMap#toString(StringBuilder)}.
 */
public class KeyMap_toString_35_SUTest {

    @Test
    public void testToString() {
        // 1. Verify behaviour on an empty KeyMap
        KeyMap emptyMap = new KeyMap();
        StringBuilder emptyBuilder = new StringBuilder();
        emptyMap.toString(emptyBuilder);
        String emptyResult = emptyBuilder.toString().trim();

        // The empty map prints a prefix (e.g. "KeyMap(no value)") followed by "{}"
        assertThat("Empty map should contain the prefix and empty braces",
                emptyResult,
                Matchers.allOf(
                        Matchers.startsWith("KeyMap("),
                        Matchers.containsString("no value"),
                        Matchers.endsWith("{}")
                ));

        // 2. Populate the map with a few entries and verify the string representation
        KeyMap map = new KeyMap();
        map.put("alpha", "1");
        map.put("beta", "2");
        map.put("gamma", "three");

        StringBuilder sb = new StringBuilder();
        map.toString(sb);
        String result = sb.toString().trim();

        // The result should start with the same prefix and be surrounded by braces
        assertTrue("Result should start with 'KeyMap('", result.startsWith("KeyMap("));
        assertTrue("Result should end with '}'", result.endsWith("}"));

        // All key‑value pairs must be present (order is not guaranteed)
        assertThat(result, Matchers.allOf(
                Matchers.containsString("alpha=1"),
                Matchers.containsString("beta=2"),
                Matchers.containsString("gamma=three")
        ));
    }
}
