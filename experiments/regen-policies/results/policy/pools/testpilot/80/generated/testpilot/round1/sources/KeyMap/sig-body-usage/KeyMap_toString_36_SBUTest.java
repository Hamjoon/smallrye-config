package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link KeyMap#toString()} implementation.
 */
public class KeyMap_toString_36_SBUTest {

    @Test
    public void testToString() {
        // Create a KeyMap and populate it with a couple of entries.
        KeyMap map = new KeyMap();
        map.put("simpleKey", "simpleValue");
        map.put("nested.key", "nestedValue");

        // Obtain the string representation.
        String result = map.toString();

        // Basic sanity checks – it should look like a map representation.
        assertNotNull("toString() must not return null", result);
        assertTrue("Result should start with '{' and end with '}'", result.startsWith("{") && result.endsWith("}"));

        // Verify that both entries appear in the output, regardless of order.
        assertThat(result, Matchers.allOf(
                Matchers.containsString("simpleKey=simpleValue"),
                Matchers.containsString("nested.key=nestedValue")
        ));
    }
}
