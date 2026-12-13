package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_toString_35_SUTest {

    @Test
    public void testToString() {
        // Arrange: create a KeyMap with a known insertion order
        KeyMap map = new KeyMap();
        map.put("first", "1");
        map.put("second", "2");
        map.put("third", "3");

        // Act: build the string representation using the package‑private toString(StringBuilder) method
        StringBuilder sb = new StringBuilder();
        map.toString(sb);
        String result = sb.toString();

        // Assert: the format should be "key=value" pairs separated by ", " in insertion order
        assertEquals("first=1, second=2, third=3", result);
    }
}
