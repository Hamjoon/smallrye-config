package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_putAny_4_SBTest {

    @Test
    public void testPutAny() {
        // Create the primary KeyMap that will hold the "any" map
        KeyMap<String> primary = new KeyMap<>();

        // First "any" map
        KeyMap<String> any1 = new KeyMap<>();
        any1.put("key1", "value1");

        // Second "any" map
        KeyMap<String> any2 = new KeyMap<>();
        any2.put("key2", "value2");

        // 1. Put the first any map – should return null because there was no previous any
        KeyMap<String> oldAny = primary.putAny(any1);
        assertNull("The first putAny should return null (no previous any)", oldAny);

        // 2. Put the second any map – should return the first any map
        oldAny = primary.putAny(any2);
        assertSame("The second putAny should return the previously stored any map (any1)", any1, oldAny);

        // 3. Put a null any map – should return the second any map
        oldAny = primary.putAny(null);
        assertSame("Putting null should return the previously stored any map (any2)", any2, oldAny);
    }
}
