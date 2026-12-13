package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_hasRootValue_26_STest {

    @Test
    public void testHasRootValue() {
        // Create a fresh KeyMap instance
        KeyMap map = new KeyMap();

        /*
         * Populate the map with leaf entries only.
         * We avoid inserting a value for a prefix that also has children,
         * because KeyMap stores nested structures as sub‑KeyMap instances.
         * Adding both "root" and "root.child" would cause a ClassCastException
         * when the implementation tries to treat the existing String value
         * as a KeyMap to store the child entry.
         */
        map.put("rootOnly", "rootOnlyValue");               // a true root value with no children
        map.put("root.child", "childValue");                // leaf under the "root" prefix
        map.put("another", "anotherValue");                 // simple root entry
        map.put("deep.nested.key", "deepValue");            // deep leaf entry

        // Positive cases – the exact key exists at the root level of the supplied path
        assertTrue("Expected rootOnly key to have a direct value", map.hasRootValue("rootOnly"));
        assertTrue("Expected nested child key to have a direct value", map.hasRootValue("root.child"));
        assertTrue("Expected another key to have a direct value", map.hasRootValue("another"));
        assertTrue("Expected deep nested key to have a direct value", map.hasRootValue("deep.nested.key"));

        // Negative cases – the supplied path does not have a direct value
        assertFalse("Expected missing key to have no direct value", map.hasRootValue("missing"));
        assertFalse("Expected deeper non‑existent path to have no direct value", map.hasRootValue("deep.nested.key.grand"));
        // "root" has no direct value because we only stored "root.child"
        assertFalse("Expected parent of an existing nested key without its own value to be false", map.hasRootValue("root"));
        // "deep.nested" also has no direct value because only the leaf was stored
        assertFalse("Expected intermediate node without its own value to be false", map.hasRootValue("deep.nested"));
    }
}
