package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test that {@link KeyMap#removeRootValue()} correctly returns the current root value
 * and resets it to the internal {@code NO_VALUE} sentinel.
 *
 * The original test failed because {@code KeyMap} only takes a single type argument
 * (the value type). The generic declaration has been corrected accordingly.
 */
public class KeyMap_removeRootValue_10_SBTest {

    @Test
    public void testRemoveRootValue() throws Exception {
        // Create a KeyMap instance (the key type is fixed inside the class, only the value type is generic)
        KeyMap<String> map = new KeyMap<>();

        // Access the private fields 'rootValue' and the sentinel 'NO_VALUE'
        Class<?> clazz = map.getClass();
        Field rootField = clazz.getDeclaredField("rootValue");
        rootField.setAccessible(true);
        Field noValueField = clazz.getDeclaredField("NO_VALUE");
        noValueField.setAccessible(true);
        Object noValueSentinel = noValueField.get(null); // static field, pass null

        // -----------------------------------------------------------------
        // Scenario 1: rootValue is set to a real value
        // -----------------------------------------------------------------
        // Manually set the root value to a known string
        rootField.set(map, "root");

        // Invoke removeRootValue and verify it returns the previously set value
        Object removed = map.removeRootValue();
        assertEquals("root", removed);

        // After removal the internal rootValue must be reset to the sentinel
        Object afterRemoval = rootField.get(map);
        assertSame("Root value should be reset to NO_VALUE sentinel", noValueSentinel, afterRemoval);

        // -----------------------------------------------------------------
        // Scenario 2: rootValue is already the sentinel (NO_VALUE)
        // -----------------------------------------------------------------
        // Calling removeRootValue again should return the sentinel and leave it unchanged
        Object secondCall = map.removeRootValue();
        assertSame("When no root value is present, removeRootValue should return NO_VALUE", noValueSentinel, secondCall);
        Object stillNoValue = rootField.get(map);
        assertSame("Root value should remain the NO_VALUE sentinel", noValueSentinel, stillNoValue);
    }
}
