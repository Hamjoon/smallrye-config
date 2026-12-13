package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_putAnyIfAbsent_5_STest {

    @Test
    public void testPutAnyIfAbsent() {
        // Create the primary map and populate it with one entry (the value itself is a KeyMap)
        KeyMap<Object> primary = new KeyMap<>();
        KeyMap<Object> primaryValue1 = new KeyMap<>();
        primary.put("key1", primaryValue1);

        // Create the 'any' map with an overlapping key and a new key
        KeyMap<Object> any = new KeyMap<>();
        // Overlapping key – a *different* KeyMap instance (should be ignored)
        KeyMap<Object> anyValue1 = new KeyMap<>();
        any.put("key1", anyValue1);
        // New key – a fresh KeyMap instance (should be added)
        KeyMap<Object> anyValue2 = new KeyMap<>();
        any.put("key2", anyValue2);

        // Invoke putAnyIfAbsent and capture the returned map
        KeyMap<Object> returned = primary.putAnyIfAbsent(any);

        // Verify that the returned map is the same instance as the primary map
        assertSame("putAnyIfAbsent should return the original map instance", primary, returned);

        // The existing key should retain its original value (not be overwritten)
        assertSame("Existing key should keep its original value", primaryValue1, primary.get("key1"));

        // The new key from the 'any' map should be added to the primary map
        assertSame("New key should be added from the any map", anyValue2, primary.get("key2"));

        // Ensure that the size reflects only the unique keys (2 in this case)
        assertEquals("Map size should reflect only unique keys after putAnyIfAbsent", 2, primary.size());
    }
}
