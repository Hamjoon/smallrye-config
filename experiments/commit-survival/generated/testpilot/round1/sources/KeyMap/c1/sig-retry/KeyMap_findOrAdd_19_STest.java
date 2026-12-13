package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link KeyMap#findOrAdd(NameIterator, StringBuilder)}.
 */
public class KeyMap_findOrAdd_19_STest {

    @Test
    public void testFindOrAdd() {
        // Create the root map
        KeyMap<String> root = new KeyMap<>();

        // -----------------------------------------------------------------
        // First insertion – path "foo.bar"
        // -----------------------------------------------------------------
        NameIterator ni1 = Mockito.mock(NameIterator.class);
        // hasNext() will be called three times: true (foo), true (bar), false (end)
        Mockito.when(ni1.hasNext()).thenReturn(true, true, false);
        // next() is a void method – just do nothing
        Mockito.doNothing().when(ni1).next();
        // get() returns the current part after each next()
        Mockito.when(ni1.get()).thenReturn("foo", "bar");

        KeyMap<String> node1 = root.findOrAdd(ni1, new StringBuilder());
        assertNotNull("The node returned for the first insertion must not be null", node1);

        // -----------------------------------------------------------------
        // Second call with the same path – should return the *same* node
        // -----------------------------------------------------------------
        NameIterator ni2 = Mockito.mock(NameIterator.class);
        Mockito.when(ni2.hasNext()).thenReturn(true, true, false);
        Mockito.doNothing().when(ni2).next();
        Mockito.when(ni2.get()).thenReturn("foo", "bar");

        KeyMap<String> node2 = root.findOrAdd(ni2, new StringBuilder());
        assertSame("A second lookup of the same key must return the identical node", node1, node2);

        // -----------------------------------------------------------------
        // Third call with a different leaf – should create a *different* node
        // -----------------------------------------------------------------
        NameIterator ni3 = Mockito.mock(NameIterator.class);
        Mockito.when(ni3.hasNext()).thenReturn(true, true, false);
        Mockito.doNothing().when(ni3).next();
        Mockito.when(ni3.get()).thenReturn("foo", "baz");

        KeyMap<String> node3 = root.findOrAdd(ni3, new StringBuilder());
        assertNotNull("The node for a new leaf must not be null", node3);
        assertNotSame("A different leaf under the same parent must yield a different node", node1, node3);
    }
}
