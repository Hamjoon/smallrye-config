package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.IdentityHashMap;
import java.util.function.BiFunction;

/**
 * Tests for {@link KeyMap#map(Object, BiFunction, IdentityHashMap)}.
 */
public class KeyMap_map_31_SBTest {

    @Test
    public void testMap() {
        // ---------- build source KeyMap ----------
        // root map
        KeyMap<String> root = new KeyMap<>(0);
        root.putRootValue("root"); // root value to be converted

        // child map that will be referenced twice (to test caching)
        KeyMap<String> child = new KeyMap<>(0);
        child.putRootValue("child");
        root.put("first", child);
        root.put("second", child); // same instance

        // any map (fallback) with its own root value
        KeyMap<String> any = new KeyMap<>(0);
        any.putRootValue("any");
        root.putAny(any);

        // ---------- conversion function ----------
        // Append the integer parameter to the original string value
        BiFunction<Integer, String, String> conversion = (p, v) -> v + p;

        // ---------- invoke map ----------
        IdentityHashMap<KeyMap<String>, KeyMap<String>> cache = new IdentityHashMap<>();
        KeyMap<String> mapped = root.map(5, conversion, cache);

        // ---------- assertions ----------
        // root value must be converted
        assertEquals("root5", mapped.getRootValue());

        // child maps must be present and be the SAME instance (cached)
        KeyMap<String> mappedFirst = mapped.get("first");
        KeyMap<String> mappedSecond = mapped.get("second");
        assertNotNull(mappedFirst);
        assertNotNull(mappedSecond);
        assertSame("Both entries should refer to the same cached child map", mappedFirst, mappedSecond);
        // child root value must be converted
        assertEquals("child5", mappedFirst.getRootValue());

        // any map must be present and converted
        KeyMap<String> mappedAny = mapped.getAny();
        assertNotNull("Any map must be present", mappedAny);
        assertEquals("any5", mappedAny.getRootValue());

        // cache must contain exactly three entries: root, child, any
        assertEquals("Cache should contain three entries (root, child, any)", 3, cache.size());
        assertTrue("Cache must contain the original root map", cache.containsKey(root));
        assertTrue("Cache must contain the original child map", cache.containsKey(child));
        assertTrue("Cache must contain the original any map", cache.containsKey(any));
    }
}
