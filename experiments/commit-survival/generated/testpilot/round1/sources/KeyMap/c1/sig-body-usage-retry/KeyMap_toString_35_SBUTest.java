package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

public class KeyMap_toString_35_SBUTest {

    @Test
    public void testToString() throws Exception {
        // ---------- scenario 1 : map with root value, one child and an "any" map ----------
        KeyMap<String> rootMap = new KeyMap<>();
        setRootValue(rootMap, "root");

        // child entry
        KeyMap<String> childMap = new KeyMap<>();
        setRootValue(childMap, "childVal");
        putEntry(rootMap, "child", childMap);

        // any map
        KeyMap<String> anyMap = new KeyMap<>();
        setRootValue(anyMap, "anyVal");
        setAny(rootMap, anyMap);

        StringBuilder sb1 = new StringBuilder();
        rootMap.toString(sb1);
        String expected1 = "KeyMap(value=root) {child=>KeyMap(value=childVal) {},(any)=>KeyMap(value=anyVal) {}}";
        assertEquals("String representation with root value, child and any map", expected1, sb1.toString());

        // ---------- scenario 2 : map with NO_VALUE sentinel and no children ----------
        KeyMap<String> emptyMap = new KeyMap<>();
        Object noValue = getNoValueSentinel();
        setRootValue(emptyMap, noValue); // simulate NO_VALUE

        StringBuilder sb2 = new StringBuilder();
        emptyMap.toString(sb2);
        String expected2 = "KeyMap(no value) {}";
        assertEquals("String representation when root value is NO_VALUE and no children", expected2, sb2.toString());
    }

    // -------------------------------------------------------------------------
    // Helper methods that use reflection to manipulate the private state of KeyMap
    // -------------------------------------------------------------------------

    private static void setRootValue(KeyMap<?> map, Object value) throws Exception {
        Field f = KeyMap.class.getDeclaredField("rootValue");
        f.setAccessible(true);
        f.set(map, value);
    }

    private static void setAny(KeyMap<?> map, KeyMap<?> any) throws Exception {
        Field f = KeyMap.class.getDeclaredField("any");
        f.setAccessible(true);
        f.set(map, any);
    }

    @SuppressWarnings("unchecked")
    private static void putEntry(KeyMap<?> map, String key, KeyMap<?> child) throws Exception {
        // Locate the internal map that stores children (type Map<String, KeyMap<V>>)
        Field mapField = null;
        for (Field f : KeyMap.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                mapField = f;
                break;
            }
        }
        if (mapField == null) {
            throw new IllegalStateException("Unable to locate children map field in KeyMap");
        }
        mapField.setAccessible(true);
        Map<String, KeyMap<?>> children = (Map<String, KeyMap<?>>) mapField.get(map);
        // Initialise the map if it is still null
        if (children == null) {
            children = new HashMap<>();
            mapField.set(map, children);
        }
        children.put(key, child);
    }

    private static Object getNoValueSentinel() throws Exception {
        Field f = KeyMap.class.getDeclaredField("NO_VALUE");
        f.setAccessible(true);
        return f.get(null);
    }
}
