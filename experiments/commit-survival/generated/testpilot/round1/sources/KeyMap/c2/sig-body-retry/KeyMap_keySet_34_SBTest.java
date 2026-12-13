package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link KeyMap#keySet()}.
 */
public class KeyMap_keySet_34_SBTest {

    @Test
    public void testKeySet() {
        // Build the map using the public API only.
        KeyMap<Object> map = new KeyMap<>();

        // Root values
        map.put("a", "valueA");
        map.put("c", "valueC");          // a simple root key without children

        // Children of "a"
        map.put("a.x", "valueX");
        map.put("a.y", "valueY");

        // Nested child under "a.x"
        map.put("a.x.z", "valueZ");

        // Children of "b[" (note the bracket handling)
        map.put("b[[0]", "value0");
        map.put("b[]1", "value1");
        // No root value for "b[" itself, matching the original test scenario

        // Expected keys according to the algorithm in KeyMap#keySet()
        Set<String> expected = new HashSet<>();
        expected.add("a");          // root value for "a"
        expected.add("c");          // root value for "c"
        expected.add("a.x");        // child of "a"
        expected.add("a.y");        // child of "a"
        expected.add("a.x.z");      // nested child
        expected.add("b[[0]");      // child of "b["
        expected.add("b[]1");        // child of "b["

        Set<String> actual = map.keySet();

        assertEquals("The keySet does not match the expected set of keys", expected, actual);
    }
}
