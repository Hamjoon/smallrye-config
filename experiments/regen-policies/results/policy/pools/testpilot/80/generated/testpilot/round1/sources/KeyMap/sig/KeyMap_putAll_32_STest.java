package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_putAll_32_STest {

    @Test
    public void testPutAll() {
        // Create a source KeyMap and populate it
        KeyMap<String> source = new KeyMap<>();
        source.put("a.b", "value1");
        source.put("c", "value2");

        // Create a target KeyMap with some pre‑existing entries,
        // including one that will be overwritten by putAll
        KeyMap<String> target = new KeyMap<>();
        target.put("a.b", "oldValue"); // will be overwritten
        target.put("d", "value3");     // should stay untouched

        // Perform the operation under test
        target.putAll(source);

        // Verify that all entries from the source are now present in the target
        assertEquals("value1", target.get("a.b"));
        assertEquals("value2", target.get("c"));

        // Verify that the existing entry that collides with the source was overwritten
        assertEquals("value1", target.get("a.b"));

        // Verify that entries that did not collide remain unchanged
        assertEquals("value3", target.get("d"));

        // Verify the resulting size (source has 2 entries, target had 2 with 1 overlap)
        assertEquals(3, target.size());

        // Ensure that subsequent modifications to the source do not affect the target
        source.put("a.b", "newSourceValue");
        assertEquals("value1", target.get("a.b"));
    }
}
