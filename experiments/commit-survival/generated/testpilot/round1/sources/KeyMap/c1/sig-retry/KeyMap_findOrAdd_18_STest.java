package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class KeyMap_findOrAdd_18_STest {

    @Test
    public void testFindOrAdd() {
        // Create the root map
        KeyMap<String> root = new KeyMap<>();

        // First iterator – will add the path "a.b"
        NameIterator it1 = mockNameIterator(new String[] { "a", "b" });
        KeyMap<String> node1 = root.findOrAdd(it1);
        assertNotNull("The node returned for the first path must not be null", node1);

        // Second iterator – same path "a.b", should return the same node instance
        NameIterator it2 = mockNameIterator(new String[] { "a", "b" });
        KeyMap<String> node2 = root.findOrAdd(it2);
        assertSame("A second call with the same path must return the same node instance", node1, node2);

        // Third iterator – a different path "a.c", must create a new child node
        NameIterator it3 = mockNameIterator(new String[] { "a", "c" });
        KeyMap<String> node3 = root.findOrAdd(it3);
        assertNotNull("A new path must result in a non‑null node", node3);
        assertNotSame("A different path must not return the same node as the previous one", node1, node3);
    }

    /**
     * Helper that creates a Mockito mock of {@link NameIterator} which iterates over the supplied parts.
     *
     * @param parts the sequence of name parts the iterator should return
     * @return a mocked {@code NameIterator}
     */
    private static NameIterator mockNameIterator(final String[] parts) {
        NameIterator iterator = mock(NameIterator.class);
        // Use an array to hold the mutable index inside the lambda
        final int[] index = { 0 };

        // hasNext() returns true while there are remaining parts
        when(iterator.hasNext()).thenAnswer(invocation -> index[0] < parts.length);

        // next() returns the current part and advances the index.
        // Use doAnswer because the method is declared to return void in the
        // current version of NameIterator (the original test caused a compile error).
        doAnswer(invocation -> {
            if (index[0] >= parts.length) {
                throw new IllegalStateException("No more elements");
            }
            return parts[index[0]++];
        }).when(iterator).next();

        return iterator;
    }
}
