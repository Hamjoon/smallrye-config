package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_toString_35_STest {

    @Test
    public void testToString() {
        // Create a KeyMap and populate it with a few entries.
        // For hierarchical keys the KeyMap implementation expects nested KeyMap instances,
        // not a flat key containing a dot.
        KeyMap map = new KeyMap();
        map.put("alpha", "first");
        map.put("beta", 42);

        // Build a nested map for the "gamma.delta" entry.
        KeyMap gamma = new KeyMap();
        gamma.put("delta", true);
        map.put("gamma", gamma);

        // Build the string representation using the toString(StringBuilder) method.
        StringBuilder sb = new StringBuilder();
        StringBuilder returned = map.toString(sb);

        // The method should return the same StringBuilder instance that was passed in.
        assertSame("toString(StringBuilder) must return the supplied StringBuilder", sb, returned);

        // The content of the StringBuilder should match the default toString() representation.
        String expected = map.toString(); // the overridden toString() should delegate to the same logic
        assertEquals("StringBuilder content should match map.toString()", expected, sb.toString());
    }
}
