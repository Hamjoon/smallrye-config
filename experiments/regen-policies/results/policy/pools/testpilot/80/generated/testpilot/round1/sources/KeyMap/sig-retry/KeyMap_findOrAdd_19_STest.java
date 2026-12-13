package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Tests for {@link KeyMap#findOrAdd(NameIterator, StringBuilder)}.
 */
public class KeyMap_findOrAdd_19_STest {

    /**
     * Simple {@link NameIterator} implementation that iterates over a fixed
     * sequence of name parts. This avoids the need for Mockito stubbing of
     * {@code next()}, which in the real {@code NameIterator} returns {@code void}
     * and therefore cannot be used with {@code thenReturn(...)}.
     */
    private static final class SimpleNameIterator implements NameIterator {
        private final String[] parts;
        private int index = 0;

        SimpleNameIterator(String... parts) {
            this.parts = parts;
        }

        @Override
        public boolean hasNext() {
            return index < parts.length;
        }

        @Override
        public String next() {
            return parts[index++];
        }
    }

    @Test
    public void testFindOrAdd() {
        // Create the root map that will hold the entries
        KeyMap<String> root = new KeyMap<>();

        // -----------------------------------------------------------------
        // First call – the key does not exist yet, so a new leaf node must be
        // created and the StringBuilder must contain the full key.
        // -----------------------------------------------------------------
        NameIterator ni1 = new SimpleNameIterator("foo", "bar");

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
        NameIterator ni2 = new SimpleNameIterator("foo", "bar");

        StringBuilder sb2 = new StringBuilder();
        KeyMap<String> leaf2 = root.findOrAdd(ni2, sb2);

        assertSame("A subsequent lookup of the same key must return the same leaf node",
                leaf1, leaf2);
        assertEquals("The StringBuilder must again contain the full key",
                "foo.bar", sb2.toString());
    }
}
