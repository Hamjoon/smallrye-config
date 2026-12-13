package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link KeyMap#find(NameIterator, StringBuilder)}.
 */
public class KeyMap_find_14_SBTest {

    /**
     * Simple {@link NameIterator} implementation that iterates over a fixed array of
     * segments. It mutates the supplied {@link StringBuilder} with the current segment.
     */
    private static class SimpleNameIterator implements NameIterator {
        private final String[] segments;
        private int index = 0;

        SimpleNameIterator(String... segments) {
            this.segments = segments;
        }

        @Override
        public boolean hasNext() {
            return index < segments.length;
        }

        @Override
        public CharSequence getNextSegment(StringBuilder sb) {
            sb.append(segments[index]);
            return sb;
        }

        @Override
        public void next() {
            index++;
        }
    }

    @Test
    public void testFind() {
        // --------------------------------------------------------------------
        // Scenario 1: a two‑segment path "a.b" resolves to the deepest child map.
        // --------------------------------------------------------------------
        // Create a spy hierarchy: root -> childA -> childB
        KeyMap<String> root = Mockito.spy(new KeyMap<>());
        KeyMap<String> childA = Mockito.spy(new KeyMap<>());
        KeyMap<String> childB = Mockito.spy(new KeyMap<>());

        // Stub findOrDefault so that the recursion follows the expected path.
        Mockito.doReturn(childA).when(root).findOrDefault("a");
        Mockito.doReturn(childB).when(childA).findOrDefault("b");
        // Any further lookup on childB should return null (leaf node).
        Mockito.doReturn(null).when(childB).findOrDefault(Mockito.anyString());

        // Name iterator that yields the segments "a" and "b".
        NameIterator iterator = new SimpleNameIterator("a", "b");
        StringBuilder sb = new StringBuilder();

        // Execute the method under test.
        KeyMap<String> result = root.find(iterator, sb);

        // The result must be the leaf map (childB).
        assertSame("The find method should return the deepest matching KeyMap", childB, result);

        // --------------------------------------------------------------------
        // Scenario 2: a single segment that does not exist should yield null.
        // --------------------------------------------------------------------
        KeyMap<String> root2 = Mockito.spy(new KeyMap<>());
        // No stub for "missing" – findOrDefault will return null by default.
        NameIterator missingIter = new SimpleNameIterator("missing");
        StringBuilder sb2 = new StringBuilder();

        KeyMap<String> missingResult = root2.find(missingIter, sb2);
        assertNull("When the first segment is not present, find should return null", missingResult);
    }
}
