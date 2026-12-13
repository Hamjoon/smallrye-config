package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.NameIterator;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class KeyMap_find_14_STest {

    @Test
    public void testFind() throws Exception {
        // Create a KeyMap and insert a simple key/value pair.
        KeyMap<String> root = new KeyMap<>();
        root.put("foo", "value");

        // Mock a NameIterator that will iterate over a single segment "foo".
        NameIterator ni = Mockito.mock(NameIterator.class);
        // First call to hasNext() returns true (there is a segment), second call returns false.
        Mockito.when(ni.hasNext()).thenReturn(true, false);
        // The only segment returned by next() is "foo".
        Mockito.when(ni.next()).thenReturn("foo");

        // Prepare a StringBuilder that the find method will fill with the matched key.
        StringBuilder sb = new StringBuilder();

        // Invoke the method under test.
        KeyMap<String> found = root.find(ni, sb);

        // Verify that a node was found.
        assertNotNull("find should return a non‑null node for an existing key", found);
        // Verify that the StringBuilder now contains the matched key segment.
        assertEquals("StringBuilder should contain the matched key", "foo", sb.toString());

        // The node returned by find should hold the value we inserted.
        // The value field in KeyMap is private, so we access it via reflection.
        Field valueField = KeyMap.class.getDeclaredField("value");
        valueField.setAccessible(true);
        Object storedValue = valueField.get(found);
        assertEquals("The stored value should be the one we put into the map", "value", storedValue);
    }
}
