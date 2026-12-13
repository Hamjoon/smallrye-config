package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.IdentityHashMap;
import java.util.function.BiFunction;

/**
 * Tests the {@code KeyMap#map(P, BiFunction<P, V, V2>, IdentityHashMap<KeyMap<V>, KeyMap<V2>>)} method.
 *
 * The test builds a small hierarchy of {@code KeyMap<String>} instances that contain:
 * <ul>
 *   <li>a root value at the top level</li>
 *   <li>a child map with its own root value</li>
 *   <li>an “any” map (the wildcard entry) with a root value</li>
 * </ul>
 *
 * It then maps the structure using a simple conversion function that appends the supplied
 * parameter to each value. The test asserts that:
 * <ul>
 *   <li>all values are correctly converted</li>
 *   <li>the hierarchy (child and any) is preserved</li>
 *   <li>the supplied {@code IdentityHashMap} is used for caching – a second call with the same
 *       cache returns the exact same {@code KeyMap} instances.</li>
 * </ul>
 */
public class KeyMap_map_31_SBTest {

    @Test
    public void testMap() {
        // -----------------------------------------------------------------
        // 1. Build the original KeyMap hierarchy
        // -----------------------------------------------------------------
        KeyMap<String> root = new KeyMap<>(0);
        root.putRootValue("root");                     // top‑level root value

        KeyMap<String> child = new KeyMap<>(0);
        child.putRootValue("child");                   // child map root value
        root.put("child", child);                      // add child under key "child"

        KeyMap<String> any = new KeyMap<>(0);
        any.putRootValue("any");                       // wildcard (any) map root value
        root.putAny(any);                              // set the any map

        // -----------------------------------------------------------------
        // 2. Define a conversion function: append the supplied param
        // -----------------------------------------------------------------
        BiFunction<String, String, String> conversion = (param, value) -> value + "-" + param;

        // -----------------------------------------------------------------
        // 3. First mapping – populate the cache
        // -----------------------------------------------------------------
        IdentityHashMap<KeyMap<String>, KeyMap<String>> cache = new IdentityHashMap<>();
        KeyMap<String> mappedRoot = root.map("param", conversion, cache);

        // -----------------------------------------------------------------
        // 4. Verify that all values have been converted correctly
        // -----------------------------------------------------------------
        assertEquals("root-param", mappedRoot.getRootValue());

        KeyMap<String> mappedChild = mappedRoot.get("child");
        assertNotNull("Child map must be present after mapping", mappedChild);
        assertEquals("child-param", mappedChild.getRootValue());

        KeyMap<String> mappedAny = mappedRoot.getAny();
        assertNotNull("Any map must be present after mapping", mappedAny);
        assertEquals("any-param", mappedAny.getRootValue());

        // -----------------------------------------------------------------
        // 5. Verify caching behaviour – a second call with the same cache
        //    must return the *same* instances (no new objects created)
        // -----------------------------------------------------------------
        KeyMap<String> mappedRootAgain = root.map("param", conversion, cache);
        assertSame("Root map should be cached and reused", mappedRoot, mappedRootAgain);
        assertSame("Child map should be cached and reused", mappedChild, mappedRootAgain.get("child"));
        assertSame("Any map should be cached and reused", mappedAny, mappedRootAgain.getAny());

        // -----------------------------------------------------------------
        // 6. Sanity check: a fresh cache yields a *different* instance hierarchy
        // -----------------------------------------------------------------
        IdentityHashMap<KeyMap<String>, KeyMap<String>> freshCache = new IdentityHashMap<>();
        KeyMap<String> freshMappedRoot = root.map("param", conversion, freshCache);
        assertNotSame("With a fresh cache a new root map must be created", mappedRoot, freshMappedRoot);
    }
}
