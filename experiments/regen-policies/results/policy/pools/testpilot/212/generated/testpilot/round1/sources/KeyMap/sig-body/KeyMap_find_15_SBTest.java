package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.lang.reflect.*;

public class KeyMap_find_15_SBTest {

    @Test
    public void testFind() throws Exception {
        // Create root and child nodes
        KeyMap<Integer> root = new KeyMap<>();
        KeyMap<Integer> childA = new KeyMap<>();
        KeyMap<Integer> childAny = new KeyMap<>();
        KeyMap<Integer> childAA = new KeyMap<>();

        // Helper to set the private 'any' field
        setAnyField(root, childAny);
        setAnyField(childA, childAA);

        // Helper to put a child into the internal map of a KeyMap
        putChild(root, "a", childA);

        // 1. Empty iterator → should return the original map
        assertSame("Empty iterator must return the original map", root,
                root.find(Collections.emptyIterator()));

        // 2. Exact segment match
        assertSame("Segment 'a' must resolve to childA", childA,
                root.find(Arrays.asList("a").iterator()));

        // 3. Wild‑card segment '*'
        assertSame("Wildcard '*' must resolve to the any child", childAny,
                root.find(Arrays.asList("*").iterator()));

        // 4. Unknown segment → null
        assertNull("Unknown segment should yield null", root.find(Arrays.asList("b").iterator()));

        // 5. Empty segment string → null
        assertNull("Empty segment should yield null", root.find(Arrays.asList("").iterator()));

        // 6. Deep recursion: 'a' followed by wildcard should reach childAA
        assertSame("Recursive wildcard after 'a' must resolve to childAA", childAA,
                root.find(Arrays.asList("a", "*").iterator()));
    }

    // -----------------------------------------------------------------------
    // Reflection helpers
    // -----------------------------------------------------------------------
    private static void setAnyField(KeyMap<?> map, KeyMap<?> anyValue) throws Exception {
        Field anyField = KeyMap.class.getDeclaredField("any");
        anyField.setAccessible(true);
        anyField.set(map, anyValue);
    }

    private static void putChild(KeyMap<?> parent, String key, KeyMap<?> child) throws Exception {
        // Find the first field that is a Map<String, KeyMap<?>>
        for (Field f : parent.getClass().getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                @SuppressWarnings("unchecked")
                Map<String, KeyMap<?>> map = (Map<String, KeyMap<?>>) f.get(parent);
                if (map == null) {
                    map = new HashMap<>();
                    f.set(parent, map);
                }
                map.put(key, child);
                return;
            }
        }
        throw new IllegalStateException("Unable to locate internal map field in KeyMap");
    }
}
