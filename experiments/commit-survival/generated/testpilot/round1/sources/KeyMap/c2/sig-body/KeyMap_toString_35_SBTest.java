package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.StringJoiner;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@code KeyMap#toString(StringBuilder)} implementation.
 */
public class KeyMap_toString_35_SBTest {

    @Test
    public void testToString() throws Exception {
        // Create the parent map (rootValue will be the sentinel NO_VALUE → “no value”)
        KeyMap<String> parent = new KeyMap<>();

        // Child entry: key "a" → child map with a concrete value
        KeyMap<String> child = new KeyMap<>();
        setRootValue(child, "valA");               // child will render as “value=valA”

        // “any” child: used when a wildcard entry is present
        KeyMap<String> any = new KeyMap<>();
        setRootValue(any, "anyVal");               // any will render as “value=anyVal”

        // Populate the parent map
        parent.put("a", child);                    // normal entry
        setAny(parent, any);                       // set the private “any” field

        // Build the expected string manually – it must match the exact format used in KeyMap#toString
        String expected = new StringBuilder()
                .append("KeyMap(no value) {")
                .append("a=>")
                .append("KeyMap(value=valA) {}")
                .append(",(any)=>")
                .append("KeyMap(value=anyVal) {}")
                .append('}')
                .toString();

        // Execute the method under test
        StringBuilder sb = new StringBuilder();
        parent.toString(sb);
        String actual = sb.toString();

        // Verify the result
        assertEquals(expected, actual);
    }

    /**
     * Uses reflection to set the private {@code rootValue} field of a {@link KeyMap}.
     */
    private static void setRootValue(KeyMap<?> map, Object value) throws Exception {
        Field rootValueField = KeyMap.class.getDeclaredField("rootValue");
        rootValueField.setAccessible(true);
        rootValueField.set(map, value);
    }

    /**
     * Uses reflection to set the private {@code any} field of a {@link KeyMap}.
     */
    private static void setAny(KeyMap<?> map, KeyMap<?> any) throws Exception {
        Field anyField = KeyMap.class.getDeclaredField("any");
        anyField.setAccessible(true);
        anyField.set(map, any);
    }
}
