package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_putRootValue_11_STest {

    @Test
    public void testPutRootValue() {
        // Create an empty KeyMap instance
        KeyMap<String> map = new KeyMap<>();

        // The first call should return null because no root value was set before
        assertNull("First putRootValue should return null when no previous root exists", map.putRootValue("root"));

        // The root value should now be stored and retrievable via getRootValue()
        assertEquals("Root value should be stored after first putRootValue", "root", map.getRootValue());

        // Setting a new root value should return the previous one
        assertEquals("Second putRootValue should return the previous root value", "root", map.putRootValue("newRoot"));

        // The new root value should replace the old one
        assertEquals("Root value should be updated to the new value", "newRoot", map.getRootValue());

        // Setting the root value to null should return the previous non‑null value
        assertEquals("Putting null should return the previous root value", "newRoot", map.putRootValue(null));

        // After setting to null, getRootValue should now return null
        assertNull("Root value should be null after putting null", map.getRootValue());
    }
}
