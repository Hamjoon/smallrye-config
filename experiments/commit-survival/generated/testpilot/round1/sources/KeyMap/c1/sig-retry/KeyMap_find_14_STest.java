package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_find_14_STest {

    @Test
    public void testFind() {
        // -----------------------------------------------------------------
        // 1. Build a KeyMap containing a few hierarchical keys.
        //    The API of KeyMap stores the *leaf* value via the
        //    putValue(String, V) method – the ordinary Map.put method
        //    expects a child KeyMap and therefore does not accept a plain
        //    value.
        // -----------------------------------------------------------------
        KeyMap<String> map = new KeyMap<>();
        map.putValue("a.b.c", "value-abc");
        map.putValue("a.b",   "value-ab");
        map.putValue("x",     "value-x");

        // -----------------------------------------------------------------
        // 2. Exact match – the iterator points to a key that exists in the map.
        //    The find method returns the leaf node (KeyMap<String>) that holds
        //    the value; the StringBuilder is filled with the fully matched key.
        // -----------------------------------------------------------------
        NameIterator exactIter = new NameIterator("a.b.c");
        StringBuilder exactSb = new StringBuilder();
        KeyMap<String> exactNode = map.find(exactIter, exactSb);

        assertNotNull("Exact match should return a node", exactNode);
        assertEquals("value-abc", exactNode.getValue());
        assertEquals("a.b.c", exactSb.toString());

        // -----------------------------------------------------------------
        // 3. Prefix match – the iterator points to a key that is a *prefix*
        //    of an existing entry but not an exact entry itself.
        //    The method must return null and leave the StringBuilder empty.
        // -----------------------------------------------------------------
        NameIterator prefixIter = new NameIterator("a.b.d");
        StringBuilder prefixSb = new StringBuilder();
        KeyMap<String> prefixNode = map.find(prefixIter, prefixSb);

        assertNull("Prefix without an exact entry should return null", prefixNode);
        assertEquals("", prefixSb.toString());

        // -----------------------------------------------------------------
        // 4. Different top‑level key – ensure that unrelated keys do not affect
        //    the result.
        // -----------------------------------------------------------------
        NameIterator otherIter = new NameIterator("x");
        StringBuilder otherSb = new StringBuilder();
        KeyMap<String> otherNode = map.find(otherIter, otherSb);

        assertNotNull("Top‑level key should be found", otherNode);
        assertEquals("value-x", otherNode.getValue());
        assertEquals("x", otherSb.toString());
    }
}
