package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_putAnyIfAbsent_5_STest {

    @Test
    public void testPutAnyIfAbsent() {
        // Create the primary map and populate it with one entry
        KeyMap<String> primary = new KeyMap<>();
        primary.put("key1", "primaryValue1");

        // Create the 'any' map with an overlapping key and a new key
        KeyMap<String> any = new KeyMap<>();
        any.put("key1", "anyValue1");   // same key as in primary
        any.put("key2", "anyValue2");   // new key not present in primary

        // Invoke putAnyIfAbsent and capture the returned map
        KeyMap<String> returned = primary.putAnyIfAbsent(any);

        // Verify that the returned map is the same instance as the primary map
        assertSame("putAnyIfAbsent should return the original map instance", primary, returned);

        // The existing key should retain its original value (not be overwritten)
        assertEquals("Existing key should keep its original value", "primaryValue1", primary.get("key1"));

        // The new key from the 'any' map should be added to the primary map
        assertEquals("New key should be added from the any map", "anyValue2", primary.get("key2"));

        // Ensure that the size reflects only the unique keys (2 in this case)
        assertEquals("Map size should reflect only unique keys after putAnyIfAbsent", 2, primary.size());
    }
}
