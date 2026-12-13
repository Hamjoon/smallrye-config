package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class KeyMap_toString_35_SBUTest {

    @Test
    public void testToString() throws Exception {
        // Create the main KeyMap instance
        KeyMap<String> km = new KeyMap<>();

        // ---- set root value of the main map ----
        Field rootValueField = KeyMap.class.getDeclaredField("rootValue");
        rootValueField.setAccessible(true);
        rootValueField.set(km, "root");

        // ---- create a child map and set its root value ----
        KeyMap<String> child = new KeyMap<>();
        rootValueField.set(child, "child");

        // ---- insert the child into the main map's children map ----
        // The internal children map is the first field of type Map we can find
        Field childrenField = null;
        for (Field f : KeyMap.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                childrenField = f;
                break;
            }
        }
        assertNotNull("Could not locate the internal children map field", childrenField);
        childrenField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, KeyMap<String>> children = (Map<String, KeyMap<String>>) childrenField.get(km);

        // If the internal map has not been initialised yet, create one ourselves
        if (children == null) {
            children = new HashMap<>();
            childrenField.set(km, children);
        }

        children.put("childKey", child);

        // ---- create an 'any' map and set its root value ----
        KeyMap<String> any = new KeyMap<>();
        rootValueField.set(any, "anyValue");
        Field anyField = KeyMap.class.getDeclaredField("any");
        anyField.setAccessible(true);
        anyField.set(km, any);

        // ---- build the string representation ----
        StringBuilder sb = new StringBuilder();
        km.toString(sb);
        String result = sb.toString();

        // Expected format:
        // KeyMap(value=root) {childKey=>KeyMap(value=child) {},(any)=>KeyMap(value=anyValue) {}}
        String expected = "KeyMap(value=root) {childKey=>KeyMap(value=child) {},(any)=>KeyMap(value=anyValue) {}}";

        assertEquals("The toString(StringBuilder) output is not as expected", expected, result);
    }
}
