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
        // Create a root KeyMap.
        KeyMap<String> root = new KeyMap<>();

        // Create a child node that will hold the actual value.
        KeyMap<String> child = new KeyMap<>();

        // Set the private 'value' field of the child node to "value".
        Field valueField = KeyMap.class.getDeclaredField("value");
        valueField.setAccessible(true);
        valueField.set(child, "value");

        // Insert the child under the key "foo".
        root.put("foo", child);

        // Mock a NameIterator that will iterate over a single segment "foo".
        NameIterator ni = Mockito.mock(NameIterator.class);
        // hasNext() returns true once, then false.
        Mockito.when(ni.hasNext()).thenReturn(true, false);
        // next() is a void method – just make it do nothing.
        Mockito.doNothing().when(ni).next();
        // After next() is called, getSegment() should return the current segment.
        Mockito.when(ni.getSegment()).thenReturn("foo");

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
        Object storedValue = valueField.get(found);
        assertEquals("The stored value should be the one we put into the map", "value", storedValue);
    }
}
