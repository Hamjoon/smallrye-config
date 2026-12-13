package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link KeyMap#findOrAdd(NameIterator, StringBuilder)}.
 */
public class KeyMap_findOrAdd_19_SBTest {

    /**
     * Simple {@code NameIterator} implementation that works over an array of
     * string segments. It mimics the contract used by {@code KeyMap#findOrAdd}.
     */
    private static class SimpleNameIterator implements NameIterator {
        private final String[] segments;
        private int index = 0; // points to the current segment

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
            if (hasNext()) {
                index++;
            }
        }

        @Override
        public void previous() {
            if (index > 0) {
                index--;
            }
        }
    }

    /**
     * Concrete {@code KeyMap} implementation that stores its children in a
     * mutable map. This allows us to build a deterministic hierarchy without
     * relying on the internal implementation of {@code KeyMap}.
     */
    private static class TestKeyMap extends KeyMap<Object> {
        private final Map<String, TestKeyMap> children = new HashMap<>();

        @Override
        public TestKeyMap getNext(String segment) {
            return children.get(segment);
        }

        void setNext(String segment, TestKeyMap child) {
            children.put(segment, child);
        }
    }

    @Test
    public void testFindOrAdd() {
        // Build a three‑level map: root -> "a" -> "b"
        TestKeyMap root = new TestKeyMap();
        TestKeyMap childA = new TestKeyMap();
        TestKeyMap childB = new TestKeyMap();

        root.setNext("a", childA);
        childA.setNext("b", childB);

        // Iterator over the two segments "a" and "b"
        SimpleNameIterator iterator = new SimpleNameIterator("a", "b");
        StringBuilder sb = new StringBuilder();

        // Execute the method under test
        KeyMap<Object> result = root.findOrAdd(iterator, sb);

        // The deepest map (childB) must be returned
        assertSame("findOrAdd should return the deepest child map", childB, result);

        // The StringBuilder must be cleared after the call
        assertEquals("StringBuilder should be empty after findOrAdd", 0, sb.length());

        // The iterator must be restored to its original position (pointing at the first segment)
        assertTrue("Iterator should be restored to the start (hasNext true)", iterator.hasNext());
        sb.setLength(0);
        iterator.getNextSegment(sb);
        assertEquals("Iterator should be positioned at the first segment after restoration", "a", sb.toString());
    }
}
