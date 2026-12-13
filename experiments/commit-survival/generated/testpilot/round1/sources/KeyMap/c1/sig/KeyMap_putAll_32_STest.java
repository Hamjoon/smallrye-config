package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_putAll_32_STest {

    @Test
    public void testPutAll() {
        // Prepare the target map with some initial entries
        KeyMap<String> target = new KeyMap<>();
        target.put("a", "1");
        target.put("b", "2");

        // Prepare the source map whose entries will be merged into the target
        KeyMap<String> source = new KeyMap<>();
        source.put("b", "3"); // overlapping key – should overwrite target's value
        source.put("c", "4"); // new key – should be added to target

        // Perform the operation under test
        target.putAll(source);

        // Verify that all expected entries are present in the target map
        assertEquals("Target map should contain three entries after putAll", 3, target.size());
        assertEquals("Value for key 'a' should remain unchanged", "1", target.get("a"));
        assertEquals("Value for overlapping key 'b' should be overwritten by source", "3", target.get("b"));
        assertEquals("Value for new key 'c' should be added", "4", target.get("c"));

        // Verify that the source map has not been altered by the operation
        assertEquals("Source map should still contain its original value for 'b'", "3", source.get("b"));
        assertEquals("Source map should still contain its original value for 'c'", "4", source.get("c"));
        assertEquals("Source map size should remain unchanged", 2, source.size());

        // Verify that passing a null argument results in a NullPointerException
        try {
            target.putAll(null);
            fail("putAll(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
