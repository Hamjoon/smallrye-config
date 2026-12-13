package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.function.BiFunction;

/**
 * Tests for {@link KeyMap#map(Object, java.util.function.BiFunction)}.
 */
public class KeyMap_map_29_SBTest {

    @Test
    public void testMap() {
        // Create a source KeyMap with a few entries
        KeyMap<String> source = new KeyMap<>();
        source.put("first", "one");
        source.put("second", "two");
        source.put("third", "three");

        // Parameter that will be passed to the conversion function
        final String prefix = "val";

        // Conversion function: concatenate the prefix with the original value
        BiFunction<String, String, String> conversion = (p, v) -> p + "-" + v;

        // Perform the mapping
        KeyMap<String> result = source.map(prefix, conversion);

        // Verify that the result contains the transformed values
        assertThat(result, aMapWithSize(3));
        assertThat(result.get("first"), is("val-one"));
        assertThat(result.get("second"), is("val-two"));
        assertThat(result.get("third"), is("val-three"));

        // Verify that the original map is unchanged
        assertThat(source.get("first"), is("one"));
        assertThat(source.get("second"), is("two"));
        assertThat(source.get("third"), is("three"));
    }
}
