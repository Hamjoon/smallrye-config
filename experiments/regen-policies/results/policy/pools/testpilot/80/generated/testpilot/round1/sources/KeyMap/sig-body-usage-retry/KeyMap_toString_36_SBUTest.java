package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link KeyMap#toString()} implementation.
 *
 * The original test used dot‑separated keys (e.g. {@code "nested.key"}).  The current
 * {@code KeyMap} implementation does not treat a dot as a hierarchy delimiter when
 * inserting values – it stores the literal key string.  Consequently the {@code toString()}
 * output for a nested entry is represented as a nested {@code KeyMap} instance rather than
 * a flattened {@code "nested.key"} entry.  The test has been updated to reflect this
 * behaviour by explicitly creating a nested {@code KeyMap} and inserting it under the
 * {@code "nested"} key.
 */
public class KeyMap_toString_36_SBUTest {

    @Test
    public void testToString() {
        // Create a KeyMap and populate it with a simple entry.
        KeyMap map = new KeyMap();
        map.put("simpleKey", "simpleValue");

        // Create a nested KeyMap for the "nested" entry.
        KeyMap nested = new KeyMap();
        nested.put("key", "nestedValue");
        map.put("nested", nested);

        // Obtain the string representation.
        String result = map.toString();

        // Basic sanity checks – it should look like a map representation.
        assertNotNull("toString() must not return null", result);
        assertTrue("Result should start with '{' and end with '}'",
                result.startsWith("{") && result.endsWith("}"));

        // Verify that both entries appear in the output, regardless of order.
        // The nested map is rendered using its own toString(), e.g. {key=nestedValue}
        assertThat(result, Matchers.allOf(
                Matchers.containsString("simpleKey=simpleValue"),
                Matchers.containsString("nested={key=nestedValue}")
        ));
    }
}
