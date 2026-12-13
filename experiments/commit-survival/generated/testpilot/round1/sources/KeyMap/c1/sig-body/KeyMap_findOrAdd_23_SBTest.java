package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_findOrAdd_23_SBTest {

    @Test
    public void testFindOrAdd() {
        // Create a root KeyMap instance
        KeyMap<String> root = new KeyMap<>();

        // Define a hierarchy of keys
        String[] keys = new String[] { "first", "second", "third" };
        int off = 0;
        int len = keys.length;

        // First call should create the hierarchy and return the leaf node
        KeyMap<String> leafNodeFirstCall = root.findOrAdd(keys, off, len);
        assertNotNull("The leaf node returned on first call must not be null", leafNodeFirstCall);

        // Second call with the same key array should return the exact same leaf node
        KeyMap<String> leafNodeSecondCall = root.findOrAdd(keys, off, len);
        assertSame("Repeated findOrAdd with identical keys must return the same node",
                leafNodeFirstCall, leafNodeSecondCall);

        // Verify that a single‑segment key also works correctly
        String[] singleKey = new String[] { "solo" };
        KeyMap<String> soloNodeFirst = root.findOrAdd(singleKey, 0, singleKey.length);
        assertNotNull("Node for a single‑segment key must not be null", soloNodeFirst);
        KeyMap<String> soloNodeSecond = root.findOrAdd(singleKey, 0, singleKey.length);
        assertSame("Repeated findOrAdd for a single‑segment key must return the same node",
                soloNodeFirst, soloNodeSecond);
    }
}
