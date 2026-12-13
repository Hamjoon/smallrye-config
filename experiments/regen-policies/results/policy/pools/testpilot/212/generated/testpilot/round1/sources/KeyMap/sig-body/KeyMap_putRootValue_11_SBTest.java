package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_putRootValue_11_SBTest {

    @Test
    public void testPutRootValue() {
        // Create a KeyMap instance with a concrete generic type
        KeyMap<String> map = new KeyMap<>();

        // First call – there is no previous root value, so the method should return null
        String old1 = map.putRootValue("first");
        assertNull("When no previous root value exists, putRootValue should return null", old1);

        // Second call – the previous root value was "first", so it should be returned
        String old2 = map.putRootValue("second");
        assertEquals("The previous root value should be returned", "first", old2);

        // Verify that the current root value is now "second" by clearing it and checking the returned old value
        String old3 = map.putRootValue(null);
        assertEquals("The current root value before clearing should be 'second'", "second", old3);
    }
}
