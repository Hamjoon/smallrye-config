package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_find_14_STest {

    @Test
    public void testFind() {
        // Prepare a KeyMap with a few hierarchical keys
        KeyMap<String> map = new KeyMap<>();
        map.put("a.b.c", "value-abc");
        map.put("a.b", "value-ab");
        map.put("x", "value-x");

        // -----------------------------------------------------------------
        // 1. Exact match – the iterator points to a key that exists in the map.
        //    The method should return the associated value and the StringBuilder
        //    should contain the fully matched key.
        // -----------------------------------------------------------------
        NameIterator exactIter = new NameIterator("a.b.c");
        StringBuilder exactSb = new StringBuilder();
        String exactResult = map.find(exactIter, exactSb);

        assertEquals("value-abc", exactResult);
        assertEquals("a.b.c", exactSb.toString());

        // -----------------------------------------------------------------
        // 2. Prefix match – the iterator points to a key that is a *prefix* of
        //    an existing entry but not an exact entry itself.  The method should
        //    return null (no exact match) and leave the StringBuilder empty.
        // -----------------------------------------------------------------
        NameIterator prefixIter = new NameIterator("a.b.d");
        StringBuilder prefixSb = new StringBuilder();
        String prefixResult = map.find(prefixIter, prefixSb);

        assertNull(prefixResult);
        assertEquals("", prefixSb.toString());

        // -----------------------------------------------------------------
        // 3. Different top‑level key – ensure that unrelated keys do not affect
        //    the result.
        // -----------------------------------------------------------------
        NameIterator otherIter = new NameIterator("x");
        StringBuilder otherSb = new StringBuilder();
        String otherResult = map.find(otherIter, otherSb);

        assertEquals("value-x", otherResult);
        assertEquals("x", otherSb.toString());
    }
}
