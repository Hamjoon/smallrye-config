package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_putAny_4_STest {

    @Test
    public void testPutAny() {
        // Create the target map and populate it with two entries
        KeyMap<String> target = new KeyMap<>();
        target.put("a", "value1");
        target.put("b", "value2");

        // Create the source map that will be merged into the target
        KeyMap<String> source = new KeyMap<>();
        source.put("b", "override"); // same key as in target – should be overridden
        source.put("c", "value3");   // new key – should be added

        // Perform the merge
        KeyMap<String> returned = target.putAny(source);

        // The method should return the same instance it was called on
        assertSame("putAny should return the original map instance", target, returned);

        // Existing entries that are not overridden must stay unchanged
        assertEquals("value1", target.get("a"));

        // The entry with the same key must be overridden by the source map's value
        assertEquals("override", target.get("b"));

        // New entries from the source map must be present
        assertEquals("value3", target.get("c"));

        // The resulting map must contain exactly three entries
        assertEquals("Map should contain three entries after merge", 3, target.size());

        // Ensure the source map is left untouched
        assertEquals("override", source.get("b"));
        assertEquals("value3", source.get("c"));
        assertEquals("Source map size must remain unchanged", 2, source.size());
    }
}
