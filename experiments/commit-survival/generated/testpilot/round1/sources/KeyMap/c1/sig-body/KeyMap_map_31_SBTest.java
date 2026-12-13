package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.IdentityHashMap;
import java.util.function.BiFunction;

public class KeyMap_map_31_SBTest {

    @Test
    public void testMap() {
        // -----------------------------------------------------------------
        // Build a complex KeyMap structure that exercises all branches of
        // KeyMap#map: normal entries, a shared entry (to test caching),
        // an “any” entry and a root value.
        // -----------------------------------------------------------------
        KeyMap<String> root = new KeyMap<>();

        // Normal child map
        KeyMap<String> child = new KeyMap<>();
        child.putRootValue("child");
        root.put("a", child);

        // Shared child map – placed under two different keys to trigger the cache
        KeyMap<String> shared = new KeyMap<>();
        shared.putRootValue("shared");
        root.put("b", shared);
        root.put("c", shared);

        // “Any” child map
        KeyMap<String> any = new KeyMap<>();
        any.putRootValue("anyRoot");
        root.putAny(any);

        // Root value
        root.putRootValue("root");

        // -----------------------------------------------------------------
        // Conversion function: append the integer parameter to the original string
        // -----------------------------------------------------------------
        Integer param = 5;
        BiFunction<Integer, String, String> conversion = (p, v) -> v + p;

        // Cache that will be populated by the map operation
        IdentityHashMap<KeyMap<String>, KeyMap<String>> cache = new IdentityHashMap<>();

        // -----------------------------------------------------------------
        // Execute the method under test
        // -----------------------------------------------------------------
        KeyMap<String> mapped = root.map(param, conversion, cache);

        // -----------------------------------------------------------------
        // Verify the results
        // -----------------------------------------------------------------
        // Root value must be converted
        assertEquals("root5", mapped.getRootValue());

        // “Any” map must be present and converted
        assertNotNull(mapped.getAny());
        assertEquals("anyRoot5", mapped.getAny().getRootValue());

        // Normal child must be converted
        KeyMap<String> mappedChild = mapped.get("a");
        assertNotNull(mappedChild);
        assertEquals("child5", mappedChild.getRootValue());

        // Shared child must be converted and the same instance must appear under both keys
        KeyMap<String> mappedB = mapped.get("b");
        KeyMap<String> mappedC = mapped.get("c");
        assertNotNull(mappedB);
        assertNotNull(mappedC);
        assertSame("Shared sub‑maps should be cached and therefore identical", mappedB, mappedC);
        assertEquals("shared5", mappedB.getRootValue());

        // Cache should contain exactly one entry for each distinct original map
        // (root, child, shared, any)
        assertEquals(4, cache.size());
    }
}
