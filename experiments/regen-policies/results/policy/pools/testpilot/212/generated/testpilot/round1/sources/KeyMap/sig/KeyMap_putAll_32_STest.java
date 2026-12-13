package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_putAll_32_STest {

    @Test
    public void testPutAll() {
        // Prepare the target map with two entries
        KeyMap<String> target = new KeyMap<>();
        target.put("a", "1");
        target.put("b", "2");

        // Prepare the source map – one entry overlaps with the target,
        // the other is new
        KeyMap<String> source = new KeyMap<>();
        source.put("b", "override");
        source.put("c", "3");

        // Execute the method under test
        target.putAll(source);

        // Verify that the target now contains the merged view:
        // - original entry "a" is unchanged
        // - entry "b" has been replaced by the source value
        // - entry "c" has been added
        assertEquals(3, target.size());
        assertEquals("1", target.get("a"));
        assertEquals("override", target.get("b"));
        assertEquals("3", target.get("c"));

        // Verify that the source map itself has not been altered by the operation
        assertEquals(2, source.size());
        assertEquals("override", source.get("b"));
        assertEquals("3", source.get("c"));
    }
}
