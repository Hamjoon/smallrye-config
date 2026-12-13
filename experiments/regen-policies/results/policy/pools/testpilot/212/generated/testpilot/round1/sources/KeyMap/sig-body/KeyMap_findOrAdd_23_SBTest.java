package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_findOrAdd_23_SBTest {

    @Test
    public void testFindOrAdd() {
        // Create a root KeyMap instance
        KeyMap<String> root = new KeyMap<>();

        // First path to add
        String[] keys = {"one", "two", "three"};
        KeyMap<String> leaf = root.findOrAdd(keys, 0, keys.length);
        assertNotNull("The leaf node returned for the first path must not be null", leaf);

        // Adding the same path again must return the same leaf instance
        KeyMap<String> leafAgain = root.findOrAdd(keys, 0, keys.length);
        assertSame("Repeated insertion of the same key sequence should return the same node",
                leaf, leafAgain);

        // A different path that shares a prefix must create a distinct leaf node
        String[] otherKeys = {"one", "two", "four"};
        KeyMap<String> otherLeaf = root.findOrAdd(otherKeys, 0, otherKeys.length);
        assertNotNull("The leaf node returned for a different path must not be null", otherLeaf);
        assertNotSame("Different key sequences should result in different leaf nodes",
                leaf, otherLeaf);
    }
}
