package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;

/**
 * Tests for {@link KeyMap#removeRootValue()}.
 */
public class KeyMap_removeRootValue_10_SBTest {

    @Test
    public void testRemoveRootValue() throws Exception {
        // Create an empty KeyMap instance (generic types are irrelevant for this test)
        KeyMap<String, String> map = new KeyMap<>();

        // Access the private static NO_VALUE sentinel
        Field noValueField = KeyMap.class.getDeclaredField("NO_VALUE");
        noValueField.setAccessible(true);
        Object NO_VALUE = noValueField.get(null);

        // Access the private instance field that holds the root value
        Field rootValueField = KeyMap.class.getDeclaredField("rootValue");
        rootValueField.setAccessible(true);

        // --------------------------------------------------------------------
        // 1. When a real root value is present, removeRootValue() should
        //    return that value and reset the internal root value to NO_VALUE.
        // --------------------------------------------------------------------
        // Set a concrete root value
        rootValueField.set(map, "initialRoot");

        // Invoke the method under test
        Object removed = map.removeRootValue();

        // Verify the returned value is the one we set
        assertEquals("initialRoot", removed);

        // Verify the internal root value has been reset to the sentinel
        assertThat(rootValueField.get(map), Matchers.sameInstance(NO_VALUE));

        // --------------------------------------------------------------------
        // 2. When the root value is already NO_VALUE, removeRootValue() should
        //    simply return NO_VALUE and leave the state unchanged.
        // --------------------------------------------------------------------
        Object secondCall = map.removeRootValue();

        // The returned object must be the sentinel instance
        assertThat(secondCall, Matchers.sameInstance(NO_VALUE));

        // The internal field must still be the sentinel
        assertThat(rootValueField.get(map), Matchers.sameInstance(NO_VALUE));
    }
}
