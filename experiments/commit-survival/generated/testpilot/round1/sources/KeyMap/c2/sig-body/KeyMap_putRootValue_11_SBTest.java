package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_putRootValue_11_SBTest {

    @Test
    public void testPutRootValue() {
        // Create a KeyMap instance for String values
        KeyMap<String> map = new KeyMap<>();

        // 1. First insertion – there is no previous root value, so the method should return null
        String old1 = map.putRootValue("first");
        assertNull("The first call should return null because there was no previous root value", old1);

        // 2. Second insertion – the previous root value was "first", so it should be returned
        String old2 = map.putRootValue("second");
        assertEquals("The second call should return the previous root value 'first'", "first", old2);

        // 3. Third insertion with null – the previous root value was "second"
        String old3 = map.putRootValue(null);
        assertEquals("The third call should return the previous root value 'second'", "second", old3);
    }
}
