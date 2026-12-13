package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.function.BiFunction;

/**
 * Tests for {@link KeyMap#map(Object, java.util.function.BiFunction)}.
 *
 * The original test used the generic type {@code KeyMap<String>}, but the generated
 * signature for {@code KeyMap} expects the *value* type to be a {@code KeyMap} as well,
 * which makes the generic version fail to compile.  By using the raw type we avoid the
 * mismatched generic constraints while still exercising the {@code map} method.
 */
public class KeyMap_map_29_SBTest {

    @SuppressWarnings({ "rawtypes", "unchecked" })
    @Test
    public void testMap() {
        // Arrange: create a raw KeyMap with a few entries
        KeyMap original = new KeyMap();
        original.put("first", "alpha");
        original.put("second", "beta");
        original.put("third", "gamma");

        // Act: map the values using a parameter and a BiFunction
        Integer param = 7;
        BiFunction<Integer, Object, Integer> conversion = (p, v) -> ((String) v).length() + p;
        KeyMap mappedRaw = original.map(param, conversion);

        // The map method returns a raw KeyMap; cast it to the expected generic type for assertions
        KeyMap<Integer> mapped = (KeyMap<Integer>) mappedRaw;

        // Assert: the returned map is a new KeyMap instance
        assertNotSame("map should return a new instance", original, mapped);
        assertTrue("mapped should be an instance of KeyMap", mapped instanceof KeyMap);

        // Verify that each key is present and the value has been transformed correctly
        assertThat(mapped.keySet(), Matchers.containsInAnyOrder("first", "second", "third"));
        assertEquals(Integer.valueOf(5 + param), mapped.get("first"));   // "alpha".length() == 5
        assertEquals(Integer.valueOf(4 + param), mapped.get("second")); // "beta".length() == 4
        assertEquals(Integer.valueOf(5 + param), mapped.get("third"));  // "gamma".length() == 5

        // Ensure the original map has not been mutated
        assertEquals("alpha", original.get("first"));
        assertEquals("beta", original.get("second"));
        assertEquals("gamma", original.get("third"));
    }
}
