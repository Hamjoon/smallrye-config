package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_toString_35_SUTest {

    @Test
    public void testToString() {
        // Create a KeyMap and populate it with a few entries
        KeyMap<String, String> map = new KeyMap<>();
        map.put("alpha", "1");
        map.put("beta", "2");
        map.put("gamma", "3");

        // Build the string representation using the StringBuilder overload
        StringBuilder sb = new StringBuilder();
        StringBuilder returned = map.toString(sb);

        // The method should return the same StringBuilder instance that was passed in
        assertSame("toString(StringBuilder) should return the supplied builder", sb, returned);

        // The content of the builder must be identical to the default toString() result
        assertEquals("StringBuilder content must match map.toString()", map.toString(), returned.toString());
    }
}
