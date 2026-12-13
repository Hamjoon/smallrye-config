package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_putAny_4_STest {

    @Test
    public void testPutAny() {
        // Create the target map and populate it with some entries
        KeyMap<String> target = new KeyMap<>();
        target.putValue("alpha", "first");
        target.putValue("beta.gamma", "second");

        // Create the map that will be merged into the target
        KeyMap<String> any = new KeyMap<>();
        any.putValue("beta.gamma", "overwritten"); // this key exists in target and should be overwritten
        any.putValue("delta", "third");            // new key that does not exist in target

        // Perform the merge
        KeyMap<String> returned = target.putAny(any);

        // The method should return the original target instance
        assertSame("putAny should return the original map", target, returned);

        // Verify that existing keys are overwritten
        assertEquals("overwritten", target.get("beta.gamma"));

        // Verify that new keys are added
        assertEquals("third", target.get("delta"));

        // Verify that original keys that were not touched remain unchanged
        assertEquals("first", target.get("alpha"));

        // Verify the size reflects the merged content (3 distinct keys)
        assertEquals(3, target.size());

        // Ensure the source map (any) is left untouched
        assertEquals("overwritten", any.get("beta.gamma"));
        assertEquals("third", any.get("delta"));
        assertEquals(2, any.size());
    }
}
