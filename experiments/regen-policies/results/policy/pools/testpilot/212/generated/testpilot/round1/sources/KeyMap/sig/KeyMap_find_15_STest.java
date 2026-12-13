package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;

import java.util.Arrays;
import java.util.Iterator;

import static org.junit.Assert.*;

public class KeyMap_find_15_STest {

    @Test
    public void testFind() {
        // Create a KeyMap and populate it with hierarchical keys
        KeyMap<String> map = new KeyMap<>();
        map.put("alpha", "value-alpha");          // simple key
        map.put("beta.gamma", "value-beta-gamma"); // nested key (beta -> gamma)

        // 1. Find a simple key
        Iterator<String> simpleIter = Arrays.asList("alpha").iterator();
        String simpleResult = map.find(simpleIter);
        assertEquals("value-alpha", simpleResult);

        // 2. Find a nested key using two iterator elements
        Iterator<String> nestedIter = Arrays.asList("beta", "gamma").iterator();
        String nestedResult = map.find(nestedIter);
        assertEquals("value-beta-gamma", nestedResult);

        // 3. Attempt to find a non‑existent key – should return null
        Iterator<String> missingIter = Arrays.asList("delta").iterator();
        String missingResult = map.find(missingIter);
        assertNull(missingResult);
    }
}
