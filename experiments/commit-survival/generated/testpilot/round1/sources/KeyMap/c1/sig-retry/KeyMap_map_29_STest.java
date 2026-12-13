package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.function.BiFunction;

/**
 * Tests for {@link KeyMap#map(Object, java.util.function.BiFunction)}.
 */
public class KeyMap_map_29_STest {

    @Test
    public void testMap() {
        // Arrange: create a KeyMap with a few entries (values are Strings because the
        // current KeyMap implementation stores String values)
        KeyMap<String> original = new KeyMap<>();
        original.put("one", "1");
        original.put("two", "2");
        original.put("three", "3");

        // The parameter that will be passed to the conversion function
        final String prefix = "val-";

        // Conversion: concatenate the prefix with the original string value
        BiFunction<String, String, String> conversion = (p, v) -> p + v;

        // Act: map the original KeyMap to a new KeyMap<String>
        KeyMap<String> transformed = original.map(prefix, conversion);

        // Assert: the transformed map contains the expected values
        assertThat(transformed, is(not(sameInstance(original))));
        assertThat(transformed.size(), is(original.size()));
        assertThat(transformed.get("one"), is("val-1"));
        assertThat(transformed.get("two"), is("val-2"));
        assertThat(transformed.get("three"), is("val-3"));

        // Ensure the original map is unchanged
        assertThat(original.get("one"), is("1"));
        assertThat(original.get("two"), is("2"));
        assertThat(original.get("three"), is("3"));
    }
}
