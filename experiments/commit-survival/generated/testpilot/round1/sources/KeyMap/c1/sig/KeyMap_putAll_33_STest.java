package io.smallrye.config;

import io.smallrye.config.KeyMap;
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
 *   <li>The nested {@code KeyMap} values are the same instances that were supplied.</li>
 * </ul>
 */
public class KeyMap_putAll_33_STest {

    @Test
    public void testPutAll() {
        // --- Prepare the target KeyMap (the one we will call putAll on) ---
        KeyMap<KeyMap<String>> target = new KeyMap<>();

        // Pre‑populate the target with a key that will later be overwritten
        KeyMap<String> preExistingInner = new KeyMap<>();
        preExistingInner.put("x", "old");
        target.put("first", preExistingInner);

        // --- Prepare the source map that will be passed to putAll ---
        KeyMap<String> inner1 = new KeyMap<>();
        inner1.put("a", "value1");
        inner1.put("b", "value2");

        KeyMap<String> inner2 = new KeyMap<>();
        inner2.put("c", "value3");

        Map<String, KeyMap<String>> source = new HashMap<>();
        source.put("first", inner1);   // same key as pre‑existing entry – should be replaced
        source.put("second", inner2); // new key – should be added

        // --- Execute the method under test ---
        target.putAll(source);

        // --- Verify the size and keys ---
        assertEquals("Target map should contain exactly two entries after putAll", 2, target.size());
        assertTrue("Target map should contain key 'first'", target.containsKey("first"));
        assertTrue("Target map should contain key 'second'", target.containsKey("second"));

        // --- Verify that the value for 'first' has been replaced ---
        KeyMap<String> resultFirst = target.get("first");
        assertSame("The value for key 'first' should be the exact instance supplied in the source map",
                inner1, resultFirst);
        assertEquals("Inner map for 'first' should contain the expected entries",
                2, resultFirst.size());
        assertEquals("value1", resultFirst.get("a"));
        assertEquals("value2", resultFirst.get("b"));

        // --- Verify the value for 'second' ---
        KeyMap<String> resultSecond = target.get("second");
        assertSame("The value for key 'second' should be the exact instance supplied in the source map",
                inner2, resultSecond);
        assertEquals("Inner map for 'second' should contain the expected entry",
                1, resultSecond.size());
        assertEquals("value3", resultSecond.get("c"));
    }
}
