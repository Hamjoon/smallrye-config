package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.assertEquals;

public class KeyMap_toString_35_SBTest {

    @Test
    public void testToString() throws Exception {
        // ---------- First scenario: root value, one child entry and an "any" child ----------
        KeyMap<String> map = new KeyMap<>();

        // set rootValue = "root"
        Field rootValueField = KeyMap.class.getDeclaredField("rootValue");
        rootValueField.setAccessible(true);
        rootValueField.set(map, "root");

        // create child for entry "first"
        KeyMap<String> childFirst = new KeyMap<>();
        rootValueField.set(childFirst, "child1");

        // create child for "(any)"
        KeyMap<String> childAny = new KeyMap<>();
        rootValueField.set(childAny, "anyValue");

        // set the "any" field
        Field anyField = KeyMap.class.getDeclaredField("any");
        anyField.setAccessible(true);
        anyField.set(map, childAny);

        // locate the internal map that stores the entries and add the "first" entry
        Field mapField = null;
        for (Field f : KeyMap.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                mapField = f;
                break;
            }
        }
        if (mapField == null) {
            throw new IllegalStateException("Unable to locate internal map field in KeyMap");
        }
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, KeyMap<String>> internal = (Map<String, KeyMap<String>>) mapField.get(map);
        internal.put("first", childFirst);

        // build the string
        StringBuilder sb = new StringBuilder();
        map.toString(sb);
        String result = sb.toString();

        // expected format – note that the "(any)" child is rendered before regular entries
        String expected = "KeyMap(value=root) {(any)=>KeyMap(value=anyValue) {},first=>KeyMap(value=child1) {}}";
        assertEquals(expected, result);

        // ---------- Second scenario: no root value, no entries, only an "any" child ----------
        KeyMap<String> mapNoRoot = new KeyMap<>();

        // rootValue stays as NO_VALUE (default)
        // set the "any" child (reuse childAny – its rootValue is "anyValue")
        anyField.set(mapNoRoot, childAny);

        // ensure internal map is empty
        @SuppressWarnings("unchecked")
        Map<String, KeyMap<String>> internal2 = (Map<String, KeyMap<String>>) mapField.get(mapNoRoot);
        internal2.clear();

        // build the string
        StringBuilder sb2 = new StringBuilder();
        mapNoRoot.toString(sb2);
        String result2 = sb2.toString();

        // expected when root has no value and only "(any)" child
        String expected2 = "KeyMap(no value) {(any)=>KeyMap(value=anyValue) {}}";
        assertEquals(expected2, result2);
    }
}
