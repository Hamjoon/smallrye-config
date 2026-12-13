package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class KeyMap_toString_35_SBTest {

    @Test
    public void testToString() throws Exception {
        // -----------------------------------------------------------------
        // 1. Empty map, root value = NO_VALUE, no "any" child
        // -----------------------------------------------------------------
        KeyMap<Object> emptyMap = new KeyMap<>();

        // set rootValue to NO_VALUE
        Field rootValueField = KeyMap.class.getDeclaredField("rootValue");
        rootValueField.setAccessible(true);
        Field noValueField = KeyMap.class.getDeclaredField("NO_VALUE");
        noValueField.setAccessible(true);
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
        Field childrenField = KeyMap.class.getDeclaredField("children");
        childrenField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, KeyMap<Object>> rootChildren = (Map<String, KeyMap<Object>>) childrenField.get(rootMap);
        if (rootChildren == null) {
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
        Field anyField = KeyMap.class.getDeclaredField("any");
        anyField.setAccessible(true);
        anyField.set(rootMap, anyMap);

        StringBuilder sb3 = new StringBuilder();
        rootMap.toString(sb3);
        assertEquals(
                "KeyMap(value=root) {child=>KeyMap(value=leaf) {},(any)=>KeyMap(value=anyVal) {}}",
                sb3.toString()
        );
    }
}
