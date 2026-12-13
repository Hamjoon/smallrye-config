package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_putAny_4_STest {

    @Test
    public void testPutAny() {
        // Create the target map and populate it with two entries
        KeyMap<String> target = new KeyMap<>();
        target.put("a", "1");
        target.put("b", "2");

        // Create the source map with an overlapping key ("b") and a new key ("c")
        KeyMap<String> source = new KeyMap<>();
        source.put("b", "3"); // this should overwrite the value in the target map
        source.put("c", "4"); // this should be added to the target map

        // Invoke putAny – it should merge source into target and return the target instance
        KeyMap<String> result = target.putAny(source);

        // Verify that the returned map is the same instance as the target
        assertSame("putAny should return the original map instance", target, result);

        // Verify that all expected keys are present
        assertEquals("Map should contain three keys after merge", 3, target.size());
        assertTrue("Key 'a' should be present", target.containsKey("a"));
        assertTrue("Key 'b' should be present", target.containsKey("b"));
        assertTrue("Key 'c' should be present", target.containsKey("c"));

        // Verify that values are as expected (including overwrite semantics)
        assertEquals("Value for key 'a' should remain unchanged", "1", target.get("a"));
        assertEquals("Value for key 'b' should be overwritten by source map", "3", target.get("b"));
        assertEquals("Value for key 'c' should be taken from source map", "4", target.get("c"));
    }
}
