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
        // Create a source KeyMap whose values are themselves KeyMap<String> instances.
        // Each inner map holds a single entry with key "value" and the actual string we want to transform.
        KeyMap<KeyMap<String>> source = new KeyMap<>();

        source.put("first", new KeyMap<String>().put("value", "one"));
        source.put("second", new KeyMap<String>().put("value", "two"));
        source.put("third", new KeyMap<String>().put("value", "three"));

        // Parameter that will be passed to the conversion function
        final String prefix = "val";

        // Conversion function: concatenate the prefix with the original inner value
        BiFunction<String, KeyMap<String>, String> conversion = (p, v) -> p + "-" + v.get("value");

        // Perform the mapping – the resulting map has String values
        KeyMap<String> result = source.map(prefix, conversion);

        // Verify that the result contains the transformed values
        assertThat(result, aMapWithSize(3));
        assertThat(result.get("first"), is("val-one"));
        assertThat(result.get("second"), is("val-two"));
        assertThat(result.get("third"), is("val-three"));

        // Verify that the original map is unchanged (its inner maps still contain the original strings)
        assertThat(source.get("first").get("value"), is("one"));
        assertThat(source.get("second").get("value"), is("two"));
        assertThat(source.get("third").get("value"), is("three"));
    }
}
