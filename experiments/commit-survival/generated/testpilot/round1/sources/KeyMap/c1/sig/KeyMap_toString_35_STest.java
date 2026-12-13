package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_toString_35_STest {

    @Test
    public void testToString() {
        // Create an empty KeyMap instance
        KeyMap<Object> map = new KeyMap<>();

        // Prepare a StringBuilder to receive the output
        StringBuilder sb = new StringBuilder();

        // Invoke the method under test
        StringBuilder result = map.toString(sb);

        // The method should return the same StringBuilder instance that was passed in
        assertSame("toString should return the supplied StringBuilder", sb, result);

        // For an empty map the builder should remain unchanged (i.e., empty)
        assertEquals("StringBuilder should be empty for an empty KeyMap", 0, sb.length());
    }
}
