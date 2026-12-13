package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Tests for {@link KeyMap#toString(StringBuilder)}.
 */
public class KeyMap_toString_35_SBTest {

    /**
     * Helper subclass that allows us to set the internal state of {@link KeyMap}
     * (root value, any‑node and the entry map) via reflection.
     */
    private static class TestKeyMap<V> extends KeyMap<V> {

        TestKeyMap(V rootValue, TestKeyMap<V> any) {
            try {
                // set rootValue (or NO_VALUE if null)
                Field rootField = KeyMap.class.getDeclaredField("rootValue");
                rootField.setAccessible(true);
                rootField.set(this, rootValue != null ? rootValue : KeyMap.NO_VALUE);

                // set any
                Field anyField = KeyMap.class.getDeclaredField("any");
                anyField.setAccessible(true);
                anyField.set(this, any);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        /** Adds an entry to the underlying map used by {@link KeyMap#entrySet()}. */
        void putEntry(String key, TestKeyMap<V> child) {
            try {
                // Find the first field of type Map<String,KeyMap<V>>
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
                @SuppressWarnings("unchecked")
                Map<String, KeyMap<V>> map = (Map<String, KeyMap<V>>) mapField.get(this);
                if (map == null) {
                    map = new HashMap<>();
                    mapField.set(this, map);
                }
                map.put(key, child);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Test
    public void testToString() {
        // child node (no entries, no any‑node)
        TestKeyMap<String> child = new TestKeyMap<>("childVal", null);

        // any‑node (no entries)
        TestKeyMap<String> any = new TestKeyMap<>("anyVal", null);

        // parent node with a root value, one entry and an any‑node
        TestKeyMap<String> parent = new TestKeyMap<>("parentVal", any);
        parent.putEntry("key1", child);

        StringBuilder sb = new StringBuilder();
        parent.toString(sb);

        String expected = "KeyMap(value=parentVal) {key1=>KeyMap(value=childVal) {},(any)=>KeyMap(value=anyVal) {}}";
        assertEquals(expected, sb.toString());
    }
}
