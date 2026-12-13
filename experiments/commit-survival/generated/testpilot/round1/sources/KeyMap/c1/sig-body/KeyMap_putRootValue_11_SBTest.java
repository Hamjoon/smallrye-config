package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class KeyMap_putRootValue_11_SBTest {

    @Test
    public void testPutRootValue() throws Exception {
        // Create a KeyMap instance (generic type String for this test)
        KeyMap<String> map = new KeyMap<>();

        // Access the private fields that hold the root value and the NO_VALUE sentinel
        Field rootValueField = KeyMap.class.getDeclaredField("rootValue");
        rootValueField.setAccessible(true);
        Field noValueField = KeyMap.class.getDeclaredField("NO_VALUE");
        noValueField.setAccessible(true);
        Object noValue = noValueField.get(null); // static field, pass null for instance

        // Verify the initial state is the sentinel NO_VALUE
        assertSame("Initial rootValue should be the NO_VALUE sentinel", noValue, rootValueField.get(map));

        // First call: previous value is NO_VALUE, so the method should return null
        String first = "firstValue";
        Object returned1 = map.putRootValue(first);
        assertNull("When the previous root value is NO_VALUE, putRootValue should return null", returned1);
        assertEquals("Root value should be updated to the first value supplied", first, rootValueField.get(map));

        // Second call: previous value is the first value, so it should be returned
        String second = "secondValue";
        Object returned2 = map.putRootValue(second);
        assertEquals("putRootValue should return the previous root value", first, returned2);
        assertEquals("Root value should be updated to the second value supplied", second, rootValueField.get(map));
    }
}
