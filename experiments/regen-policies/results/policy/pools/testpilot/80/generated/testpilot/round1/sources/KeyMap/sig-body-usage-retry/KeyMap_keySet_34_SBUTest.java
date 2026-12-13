package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.HashSet;

public class KeyMap_keySet_34_SBUTest {

    @Test
    public void testKeySet() {
        // Use Object as the generic type so that any value (e.g., String) can be stored.
        KeyMap<Object> map = new KeyMap<>();
        map.put("a", "1");                 // simple root key
        map.put("b.c", "2");               // nested key
        map.put("b.d", "3");               // another nested key under the same parent
        map.put("e[0]", "x");              // indexed key (array element)
        map.put("e[1].f", "y");            // indexed key with a nested child

        // Expected fully‑qualified keys
        Set<String> expected = new HashSet<>();
        expected.add("a");
        expected.add("b.c");
        expected.add("b.d");
        expected.add("e[0]");
        expected.add("e[1].f");

        // Actual keys returned by keySet()
        Set<String> actual = map.keySet();

        // Verify that the returned set matches the expectation exactly
        assertEquals("The keySet should contain all fully‑qualified property names", expected, actual);
    }
}
