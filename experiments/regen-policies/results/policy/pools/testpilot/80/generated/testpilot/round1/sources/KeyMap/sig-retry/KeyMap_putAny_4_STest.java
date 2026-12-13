package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_putAny_4_STest {

    @Test
    public void testPutAny() {
        // Prepare the target map with two entries
        KeyMap<String> target = new KeyMap<>();
        target.putValue("a", "value1");
        target.putValue("b", "value2");

        // Prepare the source map with an overlapping key and a new key
        KeyMap<String> source = new KeyMap<>();
        source.putValue("b", "newValue2"); // should overwrite target's "b"
        source.putValue("c", "value3");    // new entry

        // Invoke putAny and capture the returned map
        KeyMap<String> returned = target.putAny(source);

        // Verify that the returned map is the same instance as the target
        assertSame("putAny should return the original target map", target, returned);

        // Verify that all expected entries are present after the merge
        assertEquals("Target map should contain three entries after merge", 3, target.size());
        assertEquals("Original entry 'a' must be unchanged", "value1", target.getValue("a"));
        assertEquals("Entry 'b' must be overwritten by source map", "newValue2", target.getValue("b"));
        assertEquals("Entry 'c' must be added from source map", "value3", target.getValue("c"));
    }
}
