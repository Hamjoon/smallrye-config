package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_putAnyIfAbsent_5_STest {

    @Test
    public void testPutAnyIfAbsent() {
        // Create the primary map and populate it with two entries
        KeyMap<String> primary = new KeyMap<>();
        primary.put("key1", "value1");
        primary.put("key2", "value2");

        // Create the 'any' map that contains one overlapping key and one new key
        KeyMap<String> any = new KeyMap<>();
        any.put("key2", "newValue2"); // overlapping key – should NOT replace existing value
        any.put("key3", "value3");    // new key – should be added

        // Invoke the method under test
        KeyMap<String> result = primary.putAnyIfAbsent(any);

        // The method should return the same instance for fluent usage
        assertSame("putAnyIfAbsent should return the original map instance", primary, result);

        // Verify that existing entries are untouched
        assertEquals("Existing value for key1 should remain unchanged", "value1", primary.get("key1"));
        assertEquals("Existing value for key2 should remain unchanged", "value2", primary.get("key2"));

        // Verify that the new entry from 'any' has been added
        assertEquals("New entry from any should be added", "value3", primary.get("key3"));
    }
}
