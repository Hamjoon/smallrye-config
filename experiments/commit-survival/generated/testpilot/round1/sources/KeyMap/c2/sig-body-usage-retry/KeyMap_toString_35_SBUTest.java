package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class KeyMap_toString_35_SBUTest {

    @Test
    public void testToString() throws Exception {
        // -----------------------------------------------------------------
        // Create the root KeyMap instance and give it a root value
        // -----------------------------------------------------------------
        KeyMap<String> root = new KeyMap<>();
        Field rootValueField = KeyMap.class.getDeclaredField("rootValue");
        rootValueField.setAccessible(true);
        rootValueField.set(root, "root");

        // -----------------------------------------------------------------
        // Create a child map for the key "foo" with its own root value
        // -----------------------------------------------------------------
        KeyMap<String> childFoo = new KeyMap<>();
        rootValueField.set(childFoo, "fooVal");

        // -----------------------------------------------------------------
        // Create the "(any)" child with its own root value
        // -----------------------------------------------------------------
        KeyMap<String> anyChild = new KeyMap<>();
        rootValueField.set(anyChild, "any");

        // -----------------------------------------------------------------
        // Install the "(any)" child into the root map
        // -----------------------------------------------------------------
        Field anyField = KeyMap.class.getDeclaredField("any");
        anyField.setAccessible(true);
        anyField.set(root, anyChild);

        // -----------------------------------------------------------------
        // Populate the internal map of the root with the entry "foo" => childFoo
        // -----------------------------------------------------------------
        Field mapField = null;
        for (Field f : KeyMap.class.getDeclaredFields()) {
            // we need the field that actually holds the child map; it is a Map
            // and it is NOT the field named "any" (which is a KeyMap)
            if (Map.class.isAssignableFrom(f.getType()) && !"any".equals(f.getName())) {
                mapField = f;
                break;
            }
        }
        assertNotNull("Unable to locate the internal map field of KeyMap", mapField);
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, KeyMap<String>> internalMap = new LinkedHashMap<>();
        internalMap.put("foo", childFoo);
        mapField.set(root, internalMap);

        // -----------------------------------------------------------------
        // Build the string representation using the toString(StringBuilder) method
        // -----------------------------------------------------------------
        StringBuilder sb = new StringBuilder();
        root.toString(sb);
        String result = sb.toString();

        // -----------------------------------------------------------------
        // Expected format according to the implementation of toString
        // -----------------------------------------------------------------
        String expected = "KeyMap(value=root) {foo=>KeyMap(value=fooVal) {},(any)=>KeyMap(value=any) }";

        assertEquals("The string representation of the KeyMap does not match the expected format",
                expected, result);
    }
}
