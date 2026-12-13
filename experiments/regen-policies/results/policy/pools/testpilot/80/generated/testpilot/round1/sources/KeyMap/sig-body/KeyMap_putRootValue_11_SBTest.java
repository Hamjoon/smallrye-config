package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_putRootValue_11_SBTest {

    @Test
    public void testPutRootValue() {
        // Create a KeyMap instance with a concrete type (String)
        KeyMap<String> map = new KeyMap<>();

        // First insertion: the map has no root value yet, so the method should return null
        String returnedFirst = map.putRootValue("first");
        assertNull("The first call should return null because there was no previous root value", returnedFirst);

        // Second insertion: now a root value exists, the method should return the previous value ("first")
        String returnedSecond = map.putRootValue("second");
        assertEquals("The second call should return the previous root value", "first", returnedSecond);

        // Third insertion: verify that the method continues to return the last set value
        String returnedThird = map.putRootValue("third");
        assertEquals("The third call should return the previous root value", "second", returnedThird);
    }
}
