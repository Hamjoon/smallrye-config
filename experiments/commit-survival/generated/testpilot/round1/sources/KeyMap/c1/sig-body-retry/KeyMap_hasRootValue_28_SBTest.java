package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_hasRootValue_28_SBTest {

    @Test
    public void testHasRootValue() {
        // Create a KeyMap instance and populate it with several keys/values
        KeyMap<String> map = new KeyMap<>();

        // Root node has a value (empty string represents the root)
        map.put("", "rootValue");

        // Simple key with a value
        map.put("foo", "fooValue");

        // Nested key with a value; intermediate node "foo" already has a value
        map.put("foo.bar", "barValue");

        // Nested key where the intermediate node does NOT have a value
        map.put("x.y", "xyValue");

        // ---- Positive cases -------------------------------------------------
        // The root node itself has a value
        assertTrue("Root node should report having a root value",
                map.hasRootValue(""));

        // The node "foo" has a value
        assertTrue("Node 'foo' should report having a root value",
                map.hasRootValue("foo"));

        // The node "foo.bar" has a value
        assertTrue("Node 'foo.bar' should report having a root value",
                map.hasRootValue("foo.bar"));

        // ---- Negative cases -------------------------------------------------
        // The intermediate node "x" exists (because "x.y" was added) but has no value
        assertFalse("Intermediate node 'x' should NOT report having a root value",
                map.hasRootValue("x"));

        // A completely unknown key should return false
        assertFalse("Unknown node should NOT report having a root value",
                map.hasRootValue("unknown"));

        // An empty key that does NOT have a root value (remove it and test)
        map.put("", null); // clear root value
        assertFalse("Root node without a value should NOT report having a root value",
                map.hasRootValue(""));
    }
}
