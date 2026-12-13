package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Iterator;
import java.util.Arrays;

/**
 * Tests for {@link KeyMap#find(Iterator)}.
 */
public class KeyMap_find_15_SBTest {

    @Test
    public void testFind() {
        // Create an empty KeyMap instance.
        KeyMap<String> map = new KeyMap<>();

        // 1. When the iterator has no elements, find should return the map itself.
        Iterator<String> emptyIter = Collections.emptyIterator();
        assertSame("find(empty iterator) should return the original map", map, map.find(emptyIter));

        // 2. When the iterator contains an empty segment, find should return null.
        Iterator<String> emptySegmentIter = Arrays.asList("").iterator();
        assertNull("find(iterator with empty segment) should return null", map.find(emptySegmentIter));

        // 3. When the iterator contains a non‑existent key, find should also return null
        // (the implementation falls back to the wildcard child which is null by default).
        Iterator<String> missingKeyIter = Arrays.asList("missing").iterator();
        assertNull("find(iterator with missing key) should return null", map.find(missingKeyIter));
    }
}
