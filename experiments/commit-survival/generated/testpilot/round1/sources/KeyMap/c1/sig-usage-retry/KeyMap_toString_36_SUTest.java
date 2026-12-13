package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Fixed test for {@link KeyMap#toString()}.
 *
 * <p>The original test attempted to store {@code String} values directly in a {@code KeyMap<String>},
 * but {@code KeyMap} is a recursive map whose values are themselves {@code KeyMap}s.  To store leaf
 * values we first create a child {@code KeyMap} and then put the leaf value into that child map.
 * This version reflects that contract while still exercising the string representation.</p>
 */
public class KeyMap_toString_36_SUTest {

    @Test
    public void testToString() {
        // Empty map should produce the standard empty map representation
        KeyMap<String> emptyMap = new KeyMap<>();
        assertEquals("{}", emptyMap.toString());

        // Populate a map with a couple of entries, including a dotted key.
        // Because KeyMap stores nested maps, we create a child map for each leaf value.
        KeyMap<String> map = new KeyMap<>();

        // simple -> value1
        KeyMap<String> simpleChild = new KeyMap<>();
        simpleChild.put("value", "value1");
        map.put("simple", simpleChild);

        // nested.key -> value2
        KeyMap<String> nestedChild = new KeyMap<>();
        nestedChild.put("value", "value2");
        map.put("nested.key", nestedChild);

        String result = map.toString();

        // The result should contain both entries in the typical Map toString format.
        // Each entry's value is itself a map, so we look for the nested representation.
        assertThat(result, Matchers.allOf(
                Matchers.containsString("simple={value=value1}"),
                Matchers.containsString("nested.key={value=value2}")
        ));

        // The result should start with '{' and end with '}' (standard Map format)
        assertTrue("Result should start with '{'", result.startsWith("{"));
        assertTrue("Result should end with '}'", result.endsWith("}"));
    }
}
