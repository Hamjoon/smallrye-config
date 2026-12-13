package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class KeyMap_removeRootValue_10_SBTest {

    @Test
    public void testRemoveRootValue() throws Exception {
        // Create a KeyMap instance (generic type does not matter for the root value)
        KeyMap<String> map = new KeyMap<>();

        // Access the private static NO_VALUE field
        Field noValueField = KeyMap.class.getDeclaredField("NO_VALUE");
        noValueField.setAccessible(true);
        Object NO_VALUE = noValueField.get(null);

        // Access the private rootValue field
        Field rootValueField = KeyMap.class.getDeclaredField("rootValue");
        rootValueField.setAccessible(true);

        // -----------------------------------------------------------------
        // 1. When a root value is present, removeRootValue should return it
        //    and reset the internal rootValue to NO_VALUE.
        // -----------------------------------------------------------------
        // Set a custom root value via reflection
        rootValueField.set(map, "myRoot");

        // Invoke removeRootValue
        String removed = map.removeRootValue();

        // Verify the returned value is the one we set
        assertEquals("myRoot", removed);

        // Verify the internal rootValue has been reset to NO_VALUE
        Object afterRemoval = rootValueField.get(map);
        assertSame("Root value should be reset to NO_VALUE after removal", NO_VALUE, afterRemoval);

        // -----------------------------------------------------------------
        // 2. When the root value is already NO_VALUE, removeRootValue should
        //    simply return NO_VALUE and leave the state unchanged.
        // -----------------------------------------------------------------
        // Call removeRootValue again (rootValue is currently NO_VALUE)
        Object secondCall = map.removeRootValue();

        // The returned object should be the same NO_VALUE sentinel
        assertSame("When no root value is present, removeRootValue should return NO_VALUE", NO_VALUE, secondCall);

        // The internal rootValue should still be NO_VALUE
        Object stillNoValue = rootValueField.get(map);
        assertSame("Root value should remain NO_VALUE", NO_VALUE, stillNoValue);
    }
}
