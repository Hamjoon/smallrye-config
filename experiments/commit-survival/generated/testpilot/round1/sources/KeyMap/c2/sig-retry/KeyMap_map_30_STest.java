package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.Function;

/**
 * Fixed version of {@code KeyMap_map_30_STest}.
 *
 * <p>The original test used the generic form {@code KeyMap<String>} but the
 * {@code KeyMap} implementation in the SmallRye Config code‑base is a
 * non‑generic class (it extends {@code HashMap<String, Object>}).  Trying to
 * instantiate it with a type argument therefore caused the compiler to treat
 * the second argument of {@code put} as a {@code KeyMap<String>} instead of a
 * plain {@code String}, resulting in the compilation errors shown in the
 * description.</p>
 *
 * <p>To make the test compile and still verify the behaviour of the {@code map}
 * method we use the raw {@code KeyMap} type and perform the necessary casts.
 * The test logic remains unchanged: we verify that {@code map} returns a new
 * instance, preserves the size, correctly transforms each value, and leaves the
 * original map untouched.</p>
 */
public class KeyMap_map_30_STest {

    @Test
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void testMap() {
        // Arrange: create a (raw) KeyMap with known entries
        KeyMap original = new KeyMap();
        original.put("first", "alpha");
        original.put("second", "beta");
        original.put("third", "gamma");

        // Act: map the values to their lengths
        Function<String, Integer> lengthFn = String::length;
        KeyMap mapped = original.map(lengthFn);

        // Assert: the returned map is a new instance
        assertNotSame("map should return a new KeyMap instance", original, mapped);

        // Assert: size is preserved
        assertEquals("mapped map should have same size as original",
                original.size(), mapped.size());

        // Assert: each key maps to the correct transformed value
        assertEquals(Integer.valueOf(5), (Integer) mapped.get("first"));
        assertEquals(Integer.valueOf(4), (Integer) mapped.get("second"));
        assertEquals(Integer.valueOf(5), (Integer) mapped.get("third"));

        // Assert: original map remains unchanged
        assertEquals("alpha", original.get("first"));
        assertEquals("beta", original.get("second"));
        assertEquals("gamma", original.get("third"));
    }
}
