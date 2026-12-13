package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_putRootValue_11_STest {

    @Test
    public void testPutRootValue() {
        // Create an empty KeyMap for String values
        KeyMap<String> map = new KeyMap<>();

        // Initially there is no root value
        assertNull("Root value should be null before any putRootValue call", map.getRootValue());

        // First insertion – should return the previous (null) value
        String previous = map.putRootValue("root");
        assertNull("First putRootValue should return null (no previous value)", previous);
        assertEquals("Root value should be set to 'root'", "root", map.getRootValue());

        // Second insertion – should return the previous value ("root")
        previous = map.putRootValue("newRoot");
        assertEquals("Second putRootValue should return the previous root value", "root", previous);
        assertEquals("Root value should be updated to 'newRoot'", "newRoot", map.getRootValue());

        // Verify that the map still reports the correct size (root value counts as one entry)
        // The size contract of KeyMap counts the root entry, so it should be 1.
        assertEquals("KeyMap size should be 1 after setting root value", 1, map.size());

        // Ensure that a lookup for the empty key returns the root value
        assertEquals("Lookup for empty key should return the root value", "newRoot", map.get(""));
    }
}
