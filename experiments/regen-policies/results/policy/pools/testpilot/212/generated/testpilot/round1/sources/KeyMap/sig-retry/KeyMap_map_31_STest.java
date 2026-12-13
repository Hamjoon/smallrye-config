package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.IdentityHashMap;
import java.util.function.BiFunction;

/**
 * Tests for {@link KeyMap#map(Object, java.util.function.BiFunction, java.util.IdentityHashMap)}.
 */
public class KeyMap_map_31_STest {

    @Test
    public void testMap() {
        // -----------------------------------------------------------------
        // 1. Prepare an original KeyMap with a couple of entries
        // -----------------------------------------------------------------
        // Use a raw KeyMap to avoid generic‑type mismatches in the generated stub.
        @SuppressWarnings("unchecked")
        KeyMap original = new KeyMap();
        original.put("a", 1);
        original.put("b", 2);

        // -----------------------------------------------------------------
        // 2. Create a cache that will hold the mapping results
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        IdentityHashMap<KeyMap, KeyMap<String>> cache = new IdentityHashMap<>();

        // -----------------------------------------------------------------
        // 3. Define a conversion function that uses the supplied parameter
        // -----------------------------------------------------------------
        BiFunction<String, Integer, String> conversion = (prefix, value) -> prefix + "-" + value;

        // -----------------------------------------------------------------
        // 4. First call – should create a new mapped KeyMap and store it in the cache
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        KeyMap<String> mapped1 = (KeyMap<String>) original.map("pre", conversion, cache);

        // Verify that the conversion was applied correctly
        assertEquals(2, mapped1.size());
        assertEquals("pre-1", mapped1.get("a"));
        assertEquals("pre-2", mapped1.get("b"));

        // Verify that the cache now contains the mapping
        assertSame(mapped1, cache.get(original));
        assertEquals(1, cache.size());

        // -----------------------------------------------------------------
        // 5. Second call with the same original map but a different parameter
        //    – the cached instance must be returned unchanged
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        KeyMap<String> mapped2 = (KeyMap<String>) original.map("different", conversion, cache);
        assertSame("The cached map should be returned on subsequent calls", mapped1, mapped2);
        // The values must still reflect the first conversion (the cache is keyed only by the original map)
        assertEquals("pre-1", mapped2.get("a"));
        assertEquals("pre-2", mapped2.get("b"));

        // -----------------------------------------------------------------
        // 6. Mapping a different original map should produce a new result and be cached separately
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        KeyMap otherOriginal = new KeyMap();
        otherOriginal.put("c", 3);
        @SuppressWarnings("unchecked")
        KeyMap<String> mapped3 = (KeyMap<String>) otherOriginal.map("x", conversion, cache);

        assertNotSame("A different original map must yield a different mapped instance", mapped1, mapped3);
        assertEquals("x-3", mapped3.get("c"));
        assertSame(mapped3, cache.get(otherOriginal));
        assertEquals(2, cache.size());
    }
}
