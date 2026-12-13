package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_toString_35_STest {

    @Test
    public void testToString() {
        // Create a KeyMap and populate it with a few entries
        KeyMap map = new KeyMap();
        map.put("alpha", "first");
        map.put("beta", 42);
        map.put("gamma.delta", true);

        // Build the string representation using the toString(StringBuilder) method
        StringBuilder sb = new StringBuilder();
        StringBuilder returned = map.toString(sb);

        // The method should return the same StringBuilder instance that was passed in
        assertSame("toString(StringBuilder) must return the supplied StringBuilder", sb, returned);

        // The content of the StringBuilder should match the default toString() representation
        String expected = map.toString(); // the overridden toString() should delegate to the same logic
        assertEquals("StringBuilder content should match map.toString()", expected, sb.toString());
    }
}
