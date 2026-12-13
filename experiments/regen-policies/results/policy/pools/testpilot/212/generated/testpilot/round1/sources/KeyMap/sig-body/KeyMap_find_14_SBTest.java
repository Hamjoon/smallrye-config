package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link KeyMap#find(NameIterator, StringBuilder)}.
 */
public class KeyMap_find_14_SBTest {

    /**
     * Simple {@link NameIterator} implementation that iterates over a fixed array of
     * name segments. It mimics the contract used by {@link KeyMap#find}.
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
        public StringBuilder getNextSegment(StringBuilder sb) {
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
        // Build a three‑level map: root -> "a" -> childA -> "b" -> childB
        KeyMap<String> root = new KeyMap<>();
        KeyMap<String> childA = Mockito.spy(new KeyMap<>());
        KeyMap<String> childB = Mockito.spy(new KeyMap<>());

        // Stub the hierarchical navigation performed by find()
        Mockito.doReturn(childA).when(root).findOrDefault("a");
        Mockito.doReturn(childB).when(childA).findOrDefault("b");
        // childB has no further children – default behaviour (null) is fine

        // Name iterator that will supply the segments "a" and "b"
        NameIterator iterator = new SimpleNameIterator("a", "b");
        StringBuilder sb = new StringBuilder();

        // Execute the method under test
        KeyMap<String> result = root.find(iterator, sb);

        // Verify that the recursion reached the deepest map (childB)
        assertSame("The find method should return the deepest matching KeyMap", childB, result);

        // Verify that the iterator was advanced correctly (two calls to next())
        // The spy objects allow us to check that find was invoked on each level.
        Mockito.verify(root).findOrDefault("a");
        Mockito.verify(childA).findOrDefault("b");
        // No further navigation should have been attempted on childB
        Mockito.verify(childB, Mockito.never()).findOrDefault(Mockito.anyString());
    }
}
