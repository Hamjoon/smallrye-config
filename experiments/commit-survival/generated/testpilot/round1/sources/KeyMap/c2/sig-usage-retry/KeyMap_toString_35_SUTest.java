package io.smallrye.config;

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

        // Act: use the public toString() method which respects insertion order
        String result = map.toString();

        // Assert: the format should be "key=value" pairs separated by ", " in insertion order
        assertEquals("first=1, second=2, third=3", result);
    }
}
