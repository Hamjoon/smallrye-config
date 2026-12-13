package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class KeyMap_removeRootValue_10_SBTest {

    @Test
    public void testRemoveRootValue() throws Exception {
        // Create a KeyMap instance (generic type does not matter for the test)
        KeyMap<String> map = new KeyMap<>();

        // Access the private static sentinel NO_VALUE
        Field noValueField = KeyMap.class.getDeclaredField("NO_VALUE");
        noValueField.setAccessible(true);
        Object NO_VALUE = noValueField.get(null);

        // Access the private instance field rootValue
        Field rootField = KeyMap.class.getDeclaredField("rootValue");
        rootField.setAccessible(true);

        // -----------------------------------------------------------------
        // Scenario 1: rootValue is set to a concrete value.
        // -----------------------------------------------------------------
        // Set rootValue to a known value via reflection
        rootField.set(map, "root");

        // Invoke removeRootValue and verify the returned value
        Object removed = map.removeRootValue();
        assertEquals("root", removed);

        // After removal the internal rootValue must be reset to NO_VALUE
        assertSame("rootValue should be reset to the sentinel after removal",
                NO_VALUE, rootField.get(map));

        // -----------------------------------------------------------------
        // Scenario 2: rootValue is already NO_VALUE.
        // -----------------------------------------------------------------
        // Calling removeRootValue again must return the sentinel unchanged
        Object secondCall = map.removeRootValue();
        assertSame("When rootValue is NO_VALUE the method must return the sentinel",
                NO_VALUE, secondCall);
    }
}
