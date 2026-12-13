package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_putAny_4_SBTest {

    @Test
    public void testPutAny() {
        // Create three distinct KeyMap instances (using String as the generic type)
        KeyMap<String> target = new KeyMap<>();
        KeyMap<String> any1 = new KeyMap<>();
        KeyMap<String> any2 = new KeyMap<>();

        // First insertion: the previous 'any' should be null
        KeyMap<String> oldAny = target.putAny(any1);
        assertNull("The first call to putAny should return null because there was no previous any map", oldAny);

        // Second insertion: the previous 'any' should be the map we just set (any1)
        oldAny = target.putAny(any2);
        assertSame("The second call to putAny should return the previously stored any map (any1)",
                any1, oldAny);

        // Third insertion with null: should return the last stored any map (any2)
        oldAny = target.putAny(null);
        assertSame("Putting null should return the last any map that was stored (any2)",
                any2, oldAny);
    }
}
