package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link KeyMap#putAll(Map)}.
 *
 * The {@code putAll} method is expected to copy all entries from the supplied map
 * into the target {@code KeyMap}. The test verifies that:
 * <ul>
 *   <li>All entries are added.</li>
 *   <li>Existing entries with the same key are replaced.</li>
 *   <li>The values stored are exactly the ones supplied by the source map.</li>
 * </ul>
 */
public class KeyMap_putAll_33_STest {

    @Test
    public void testPutAll() {
        // --- Prepare the target KeyMap (the one we will call putAll on) ---
        KeyMap target = new KeyMap();

        // Pre‑populate the target with a key that will later be overwritten
        target.put("first", "old");

        // --- Prepare the source map that will be passed to putAll ---
        Map<String, String> source = new HashMap<>();
        source.put("first", "value1");   // same key as pre‑existing entry – should be replaced
        source.put("second", "value2");  // new key – should be added

        // --- Execute the method under test ---
        target.putAll(source);

        // --- Verify the size and keys ---
        assertEquals("Target map should contain exactly two entries after putAll", 2, target.size());
        assertTrue("Target map should contain key 'first'", target.containsKey("first"));
        assertTrue("Target map should contain key 'second'", target.containsKey("second"));

        // --- Verify that the value for 'first' has been replaced ---
        assertEquals("The value for key 'first' should be the one supplied in the source map",
                "value1", target.get("first"));

        // --- Verify the value for 'second' ---
        assertEquals("The value for key 'second' should be the one supplied in the source map",
                "value2", target.get("second"));
    }
}
