package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link KeyMap#findOrAdd(NameIterator, StringBuilder)}.
 */
public class KeyMap_findOrAdd_19_STest {

    @Test
    public void testFindOrAdd() {
        // Create the root map that will hold the entries
        KeyMap<String> root = new KeyMap<>();

        // -----------------------------------------------------------------
        // First call – the key does not exist yet, so a new leaf node must be
        // created and the StringBuilder must contain the full key.
        // -----------------------------------------------------------------
        NameIterator ni1 = Mockito.mock(NameIterator.class);
        // hasNext() will be called three times: true (foo), true (bar), false (end)
        Mockito.when(ni1.hasNext()).thenReturn(true, true, false);
        // next() will be called twice, returning the two parts of the key
        Mockito.when(ni1.next()).thenReturn("foo", "bar");

        StringBuilder sb1 = new StringBuilder();
        KeyMap<String> leaf1 = root.findOrAdd(ni1, sb1);

        assertNotNull("The leaf node must be created on first call", leaf1);
        assertEquals("The StringBuilder must contain the full key after the call",
                "foo.bar", sb1.toString());

        // -----------------------------------------------------------------
        // Second call – the same key is looked up again. The method must return
        // the *same* leaf instance that was created previously and must rebuild
        // the key in the supplied StringBuilder.
        // -----------------------------------------------------------------
        NameIterator ni2 = Mockito.mock(NameIterator.class);
        Mockito.when(ni2.hasNext()).thenReturn(true, true, false);
        Mockito.when(ni2.next()).thenReturn("foo", "bar");

        StringBuilder sb2 = new StringBuilder();
        KeyMap<String> leaf2 = root.findOrAdd(ni2, sb2);

        assertSame("A subsequent lookup of the same key must return the same leaf node",
                leaf1, leaf2);
        assertEquals("The StringBuilder must again contain the full key",
                "foo.bar", sb2.toString());
    }
}
