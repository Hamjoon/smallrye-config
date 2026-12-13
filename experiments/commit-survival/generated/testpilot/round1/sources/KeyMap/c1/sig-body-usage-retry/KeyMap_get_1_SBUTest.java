package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_get_1_SBUTest {

    @Test
    public void testGet() {
        // Build a hierarchical KeyMap:
        //   foo
        //     ├─ bar → "value1"
        //     └─ baz → "value2"
        //   other → "value3" (not needed for the assertions but kept for completeness)
        KeyMap<String> map = new KeyMap<>();

        // sub‑map for the "foo" prefix
        KeyMap<String> fooSubMap = new KeyMap<>();
        fooSubMap.put("bar", "value1");
        fooSubMap.put("baz", "value2");

        // attach the sub‑map to the root map
        map.put("foo", fooSubMap);

        // a leaf entry that is not part of the hierarchical test
        KeyMap<String> otherSubMap = new KeyMap<>();
        otherSubMap.put("", "value3"); // using an empty key to store the leaf value
        map.put("other", otherSubMap);

        // Use the (String, int, int) overload – the substring "foo" (offset 0, length 3)
        KeyMap<String> subViaOffset = map.get("foo.bar", 0, 3); // equivalent to map.get("foo")
        // Direct call for comparison
        KeyMap<String> subDirect = map.get("foo");

        // The two sub‑maps must behave identically
        assertEquals(subDirect.get("bar"), subViaOffset.get("bar"));
        assertEquals(subDirect.get("baz"), subViaOffset.get("baz"));
        assertNull(subViaOffset.get("nonexistent"));

        // Verify that the values are the expected ones
        assertEquals("value1", subViaOffset.get("bar"));
        assertEquals("value2", subViaOffset.get("baz"));
    }
}
