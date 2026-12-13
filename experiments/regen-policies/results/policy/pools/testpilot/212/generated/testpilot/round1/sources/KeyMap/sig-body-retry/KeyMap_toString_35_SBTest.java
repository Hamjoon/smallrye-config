package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link KeyMap#toString(StringBuilder)}.
 */
public class KeyMap_toString_35_SBTest {

    /**
     * Creates a {@link KeyMap} instance and sets its internal state (root value,
     * any‑node and the entry map) via reflection.
     */
    @SuppressWarnings("unchecked")
    private static <V> KeyMap<V> newKeyMap(V rootValue, KeyMap<V> any) {
        try {
            // instantiate KeyMap (it has a no‑arg constructor, possibly non‑public)
            Constructor<KeyMap> ctor = KeyMap.class.getDeclaredConstructor();
            ctor.setAccessible(true);
            KeyMap<V> km = ctor.newInstance();

            // set rootValue (the field is named "rootValue")
            Field rootField = KeyMap.class.getDeclaredField("rootValue");
            rootField.setAccessible(true);
            rootField.set(km, rootValue);

            // set any‑node (the field is named "any")
            Field anyField = KeyMap.class.getDeclaredField("any");
            anyField.setAccessible(true);
            anyField.set(km, any);

            return km;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Adds an entry to the internal map used by {@link KeyMap#entrySet()}.
     */
    @SuppressWarnings("unchecked")
    private static <V> void putEntry(KeyMap<V> map, String key, KeyMap<V> child) {
        try {
            // locate the first field of type Map<String,KeyMap<V>>
            Field mapField = null;
            for (Field f : KeyMap.class.getDeclaredFields()) {
                if (Map.class.isAssignableFrom(f.getType())) {
                    mapField = f;
                    break;
                }
            }
            if (mapField == null) {
                throw new IllegalStateException("Unable to locate the internal map field in KeyMap");
            }
            mapField.setAccessible(true);
            Map<String, KeyMap<V>> internal = (Map<String, KeyMap<V>>) mapField.get(map);
            if (internal == null) {
                internal = new HashMap<>();
                mapField.set(map, internal);
            }
            internal.put(key, child);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testToString() {
        // child node (no entries, no any‑node)
        KeyMap<String> child = newKeyMap("childVal", null);

        // any‑node (no entries)
        KeyMap<String> any = newKeyMap("anyVal", null);

        // parent node with a root value, one entry and an any‑node
        KeyMap<String> parent = newKeyMap("parentVal", any);
        putEntry(parent, "key1", child);

        StringBuilder sb = new StringBuilder();
        parent.toString(sb);

        String expected = "KeyMap(value=parentVal) {key1=>KeyMap(value=childVal) {},(any)=>KeyMap(value=anyVal) {}}";
        assertEquals(expected, sb.toString());
    }
}
