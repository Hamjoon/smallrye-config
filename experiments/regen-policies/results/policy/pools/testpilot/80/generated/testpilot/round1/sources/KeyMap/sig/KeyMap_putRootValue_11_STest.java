package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class KeyMap_putRootValue_11_STest {

    @Test
    public void testPutRootValue() throws Exception {
        // Create a KeyMap instance for String values
        KeyMap<String> map = new KeyMap<>();

        // -----------------------------------------------------------------
        // 1. First insertion – there is no previous root value, so null must be returned
        // -----------------------------------------------------------------
        String previous = map.putRootValue("first");
        assertNull("The first call should return null because there was no previous root value", previous);

        // Verify that the internal root value field now holds "first"
        Field rootField = KeyMap.class.getDeclaredField("rootValue");
        rootField.setAccessible(true);
        Object internalValue = rootField.get(map);
        assertEquals("The internal root value should be set to 'first'", "first", internalValue);

        // -----------------------------------------------------------------
        // 2. Second insertion – the previous root value ("first") must be returned
        // -----------------------------------------------------------------
        previous = map.putRootValue("second");
        assertEquals("The second call should return the previous root value 'first'", "first", previous);

        // Verify that the internal root value field now holds "second"
        internalValue = rootField.get(map);
        assertEquals("The internal root value should be updated to 'second'", "second", internalValue);

        // -----------------------------------------------------------------
        // 3. Setting the root value to null – the previous value ("second") must be returned
        // -----------------------------------------------------------------
        previous = map.putRootValue(null);
        assertEquals("Setting the root value to null should return the previous value 'second'", "second", previous);

        // Verify that the internal root value field is now null
        internalValue = rootField.get(map);
        assertNull("The internal root value should now be null", internalValue);
    }
}
