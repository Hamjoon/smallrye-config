package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.HashSet;

public class KeyMap_keySet_34_SBUTest {

    @Test
    public void testKeySet() {
        // Create a KeyMap and populate it with a mixture of simple, nested and indexed keys
        KeyMap<String> map = new KeyMap<>();
        map.put("a", "1");                 // simple root key
        map.put("b.c", "2");               // nested key
        map.put("b.d", "3");               // another nested key under the same parent
        map.put("e[0]", "x");              // indexed key (array element)
        map.put("e[1].f", "y");            // indexed key with a nested child

        // Build the expected set of fully‑qualified keys that keySet() should return
        Set<String> expected = new HashSet<>();
        expected.add("a");
        expected.add("b.c");
        expected.add("b.d");
        expected.add("e[0]");
        expected.add("e[1].f");

        // Invoke the method under test
        Set<String> actual = map.keySet();

        // Verify that the returned set matches the expectation exactly
        assertEquals("The keySet should contain all fully‑qualified property names", expected, actual);
    }
}
