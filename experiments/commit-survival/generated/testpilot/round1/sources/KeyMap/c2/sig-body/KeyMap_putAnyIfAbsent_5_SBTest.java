package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_putAnyIfAbsent_5_SBTest {

    @Test
    public void testPutAnyIfAbsent() {
        // Create the map under test
        KeyMap<String> map = new KeyMap<>();

        // First insertion – the internal 'any' field is null, so the method should store the argument
        // and return null.
        KeyMap<String> any1 = new KeyMap<>();
        assertNull("First putAnyIfAbsent should return null when 'any' is not set", map.putAnyIfAbsent(any1));

        // Second insertion with a different instance – the method must not replace the existing
        // 'any' value and must return the previously stored instance.
        KeyMap<String> any2 = new KeyMap<>();
        assertSame("Second putAnyIfAbsent should return the previously stored any (any1)",
                any1, map.putAnyIfAbsent(any2));

        // A third call with the original instance again – still should return the original stored value.
        assertSame("Subsequent putAnyIfAbsent calls must keep returning the original any (any1)",
                any1, map.putAnyIfAbsent(any1));
    }
}
