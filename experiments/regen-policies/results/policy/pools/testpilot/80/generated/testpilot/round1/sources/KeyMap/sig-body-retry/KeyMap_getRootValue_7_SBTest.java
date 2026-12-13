package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_getRootValue_7_SBTest {

    @Test
    public void testGetRootValueDelegatesToGetRootValueOrDefault() {
        // Use a real instance of KeyMap – it is final, so we cannot subclass it.
        KeyMap<String> map = new KeyMap<>();

        // The expected value is whatever the implementation returns when
        // getRootValueOrDefault(null) is called.
        String expected = map.getRootValueOrDefault(null);
        String actual = map.getRootValue();

        assertEquals(expected, actual);
    }
}
