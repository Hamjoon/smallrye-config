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

    /**
     * Puts a child {@link KeyMap} under the given key into the internal children map.
     * The implementation of {@link KeyMap} stores its children in a field named
     * {@code children}.  This helper therefore looks for that exact field name;
     * if it cannot be found it falls back to the first {@link Map} field it encounters.
     */
    private static void putChild(KeyMap<?> parent, String key, KeyMap<?> child) throws Exception {
        Field mapField = null;

        // Prefer the field that is explicitly named "children"
        try {
            mapField = parent.getClass().getDeclaredField("children");
        } catch (NoSuchFieldException ignored) {
            // fall back to searching for any Map<String, KeyMap<?>> field
        }

        if (mapField == null) {
            for (Field f : parent.getClass().getDeclaredFields()) {
                if (Map.class.isAssignableFrom(f.getType())) {
                    // crude generic check – we assume the first Map we find is the children map
                    mapField = f;
                    break;
                }
            }
        }

        if (mapField == null) {
            throw new IllegalStateException("Unable to locate internal children map field in KeyMap");
        }

        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, KeyMap<?>> map = (Map<String, KeyMap<?>>) mapField.get(parent);
        if (map == null) {
            map = new HashMap<>();
            mapField.set(parent, map);
        }
        map.put(key, child);
    }
}
