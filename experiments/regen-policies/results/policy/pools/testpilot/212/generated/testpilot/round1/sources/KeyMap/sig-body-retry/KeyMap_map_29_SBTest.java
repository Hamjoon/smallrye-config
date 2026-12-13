package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.function.BiFunction;

/**
 * Tests for {@link KeyMap#map(Object, java.util.function.BiFunction)}.
 */
public class KeyMap_map_29_SBTest {

    @Test
    public void testMap() {
        // Arrange: create a source KeyMap whose values are themselves KeyMaps holding integers
        KeyMap<KeyMap<Integer>> source = new KeyMap<>();

        KeyMap<Integer> firstInner = new KeyMap<>();
        firstInner.put("value", 10);
        source.put("first", firstInner);

        KeyMap<Integer> secondInner = new KeyMap<>();
        secondInner.put("value", 20);
        source.put("second", secondInner);

        // Parameter that will be supplied to the conversion function
        String prefix = "value-";

        // Conversion function that combines the supplied parameter with the integer stored in the inner map
        BiFunction<String, KeyMap<Integer>, String> conversion = (p, v) -> p + v.get("value");

        // Act: invoke the map method
        KeyMap<String> result = source.map(prefix, conversion);

        // Assert: the result is a new KeyMap (not the same instance)
        assertNotSame("Resulting KeyMap should be a new instance", source, result);

        // Assert: all keys are preserved
        assertThat("Result should contain the same keys as source",
                result.keySet(), Matchers.containsInAnyOrder("first", "second"));

        // Assert: values are correctly transformed using the supplied parameter
        assertEquals("value-10", result.get("first"));
        assertEquals("value-20", result.get("second"));

        // Ensure the original map is unchanged
        assertEquals(Integer.valueOf(10), source.get("first").get("value"));
        assertEquals(Integer.valueOf(20), source.get("second").get("value"));
    }
}
