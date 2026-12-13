package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class KeyMap_toString_35_SBTest {

    /**
     * Utility that returns the first field that exists among the supplied names.
     */
    private static Field findField(Class<?> clazz, String... possibleNames) throws NoSuchFieldException {
        for (String name : possibleNames) {
            try {
                Field f = clazz.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {
                // try next name
            }
        }
        throw new NoSuchFieldException(
                "None of the fields " + String.join(", ", possibleNames) + " exist in " + clazz.getName());
    }

    @Test
    public void testToString() throws Exception {
        // -----------------------------------------------------------------
        // 1. Empty map, root value = NO_VALUE, no "any" child
        // -----------------------------------------------------------------
        KeyMap<Object> emptyMap = new KeyMap<>();

        // set rootValue to NO_VALUE
        Field rootValueField = findField(KeyMap.class, "rootValue");
        Field noValueField = findField(KeyMap.class, "NO_VALUE");
        Object NO_VALUE = noValueField.get(null);
        rootValueField.set(emptyMap, NO_VALUE);

        // ensure 'any' is null (default) and children map is empty
        StringBuilder sb1 = new StringBuilder();
        emptyMap.toString(sb1);
        assertEquals("KeyMap(no value) {}", sb1.toString());

        // -----------------------------------------------------------------
        // 2. Map with a root value, one child entry, no "any"
        // -----------------------------------------------------------------
        KeyMap<Object> rootMap = new KeyMap<>();
        rootValueField.set(rootMap, "root");

        // child map
        KeyMap<Object> childMap = new KeyMap<>();
        rootValueField.set(childMap, "leaf");

        // inject child into root's internal children map
        Field childrenField = findField(KeyMap.class, "children", "childMap", "childrenMap");
        @SuppressWarnings("unchecked")
        Map<String, KeyMap<Object>> rootChildren = (Map<String, KeyMap<Object>>) childrenField.get(rootMap);
        if (rootChildren == null) {
            // In case the field is final and already initialised we just replace its contents
            rootChildren = new LinkedHashMap<>();
            childrenField.set(rootMap, rootChildren);
        }
        rootChildren.put("child", childMap);

        StringBuilder sb2 = new StringBuilder();
        rootMap.toString(sb2);
        assertEquals("KeyMap(value=root) {child=>KeyMap(value=leaf) {}}", sb2.toString());

        // -----------------------------------------------------------------
        // 3. Same map as (2) but with an \"any\" child
        // -----------------------------------------------------------------
        KeyMap<Object> anyMap = new KeyMap<>();
        rootValueField.set(anyMap, "anyVal");
        // set the 'any' field of rootMap
        Field anyField = findField(KeyMap.class, "any");
        anyField.set(rootMap, anyMap);

        StringBuilder sb3 = new StringBuilder();
        rootMap.toString(sb3);
        assertEquals(
                "KeyMap(value=root) {child=>KeyMap(value=leaf) {},(any)=>KeyMap(value=anyVal) {}}",
                sb3.toString()
        );
    }
}
