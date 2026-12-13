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

        // For an empty map the builder should contain a representation of the empty map.
        // The exact format is implementation‑specific, but it must be non‑empty and
        // should include the class name (or a recognizable marker) to indicate that
        // a map representation was produced.
        assertTrue("StringBuilder should contain a non‑empty representation for an empty KeyMap",
                sb.length() > 0);
        assertTrue("StringBuilder representation should contain the class name 'KeyMap'",
                sb.toString().contains("KeyMap"));
    }
}
