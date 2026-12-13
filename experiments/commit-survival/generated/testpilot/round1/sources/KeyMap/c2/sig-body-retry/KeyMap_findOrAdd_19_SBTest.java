package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.StringTokenizer;

/**
 * Tests for {@link KeyMap#findOrAdd(NameIterator, StringBuilder)}.
 */
public class KeyMap_findOrAdd_19_SBTest {

    /**
     * Simple {@code NameIterator} implementation that works over an array of
     * string segments. It extends the library's {@code NameIterator} class
     * (which is not an interface) and provides the minimal behaviour required
     * for the test.
     */
    private static class SimpleNameIterator extends NameIterator {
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

    @Test
    public void testFindOrAdd() {
        // Create an empty root map – findOrAdd will populate it.
        KeyMap<Object> root = new KeyMap<>();

        // Iterator over the two segments "a" and "b"
        SimpleNameIterator iterator = new SimpleNameIterator("a", "b");
        StringBuilder sb = new StringBuilder();

        // Execute the method under test – it should create the hierarchy
        // root -> "a" -> "b" and return the deepest node ("b").
        KeyMap<Object> result = root.findOrAdd(iterator, sb);

        // The deepest map (the node for "b") must be returned.
        assertSame("findOrAdd should return the deepest child map", root.getNext("a").getNext("b"), result);

        // The StringBuilder must be cleared after the call.
        assertEquals("StringBuilder should be empty after findOrAdd", 0, sb.length());

        // The iterator must be restored to its original position (pointing at the first segment).
        assertTrue("Iterator should be restored to the start (hasNext true)", iterator.hasNext());
        sb.setLength(0);
        iterator.getNextSegment(sb);
        assertEquals("Iterator should be positioned at the first segment after restoration", "a", sb.toString());
    }
}
