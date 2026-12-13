package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class KeyMap_hasRootValue_28_SBTest {

    @Test
    public void testHasRootValue() {
        // Create a KeyMap instance and populate it with several keys/values
        KeyMap<String> map = new KeyMap<>();

        // Root node has a value
        map.put(Collections.emptyList(), "rootValue");

        // Simple key with a value
        map.put(Arrays.asList("foo"), "fooValue");

        // Nested key with a value; intermediate node "foo" already has a value
        map.put(Arrays.asList("foo", "bar"), "barValue");

        // Nested key where the intermediate node does NOT have a value
        map.put(Arrays.asList("x", "y"), "xyValue");

        // ---- Positive cases -------------------------------------------------
        // The root node itself has a value
        assertTrue("Root node should report having a root value",
                map.hasRootValue(Collections.emptyList()));

        // The node "foo" has a value
        assertTrue("Node 'foo' should report having a root value",
                map.hasRootValue(Arrays.asList("foo")));

        // The node "foo.bar" has a value
        assertTrue("Node 'foo.bar' should report having a root value",
                map.hasRootValue(Arrays.asList("foo", "bar")));

        // ---- Negative cases -------------------------------------------------
        // The intermediate node "x" exists (because "x.y" was added) but has no value
        assertFalse("Intermediate node 'x' should NOT report having a root value",
                map.hasRootValue(Arrays.asList("x")));

        // A completely unknown key should return false
        assertFalse("Unknown node should NOT report having a root value",
                map.hasRootValue(Arrays.asList("unknown")));

        // An empty iterable that does NOT have a root value (remove it and test)
        map.put(Collections.emptyList(), null); // clear root value
        assertFalse("Root node without a value should NOT report having a root value",
                map.hasRootValue(Collections.emptyList()));
    }
}
