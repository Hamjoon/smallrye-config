package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Iterator;

/**
 * Tests for {@link KeyMap#find(Iterator)}.
 */
public class KeyMap_find_15_STest {

    @Test
    public void testFind() {
        // Create a KeyMap and populate it with a hierarchical key "foo.bar" → "baz"
        KeyMap<String> root = new KeyMap<>();

        // Build the hierarchy manually because {@code KeyMap#put} expects a child {@code KeyMap}
        KeyMap<String> fooNode = new KeyMap<>();
        root.put("foo", fooNode);

        KeyMap<String> barNode = new KeyMap<>();
        fooNode.put("bar", barNode);

        // Store the actual value at the leaf node
        barNode.setValue("baz");

        // Successful lookup – the iterator points to an existing path
        Iterator<String> existingIter = Arrays.asList("foo", "bar").iterator();
        KeyMap<String> foundNode = root.find(existingIter);
        assertNotNull("The node for an existing path should be found", foundNode);
        assertEquals("The value stored at the node should match the inserted value",
                     "baz", foundNode.getValue());

        // Unsuccessful lookup – the iterator points to a non‑existent path
        Iterator<String> missingIter = Arrays.asList("foo", "missing").iterator();
        KeyMap<String> missingNode = root.find(missingIter);
        assertNull("A non‑existent path should result in a null node", missingNode);
    }
}
