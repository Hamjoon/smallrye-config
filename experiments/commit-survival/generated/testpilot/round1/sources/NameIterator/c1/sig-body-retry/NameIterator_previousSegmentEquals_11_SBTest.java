package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_previousSegmentEquals_11_SBTest {

    @Test
    public void testPreviousSegmentEquals() {
        // Simple case: the iterator is positioned at the end of the name,
        // so the previous segment is the last one ("baz").
        NameIterator it1 = new NameIterator("foo.bar.baz");
        while (it1.hasNext()) {
            it1.next(); // move cursor to the end (after the last segment)
        }

        // The last segment should match "baz"
        assertTrue("The last segment should match \"baz\"",
                it1.previousSegmentEquals("baz", 0, 3));
        // The last segment should not match "bar"
        assertFalse("The last segment should not match \"bar\"",
                it1.previousSegmentEquals("bar", 0, 3));

        // After the two calls above the cursor is now positioned before "bar",
        // so the previous segment is "bar".
        assertTrue("After moving back, the previous segment should match \"bar\"",
                it1.previousSegmentEquals("bar", 0, 3));
        assertFalse("After moving back, the previous segment should not match \"foo\"",
                it1.previousSegmentEquals("foo", 0, 3));

        // Edge case: a name consisting of a single segment.
        NameIterator it2 = new NameIterator("single");
        while (it2.hasNext()) {
            it2.next(); // move to the end
        }
        assertTrue("Single‑segment name should match the whole segment",
                it2.previousSegmentEquals("single", 0, 6));
        assertFalse("Single‑segment name should not match a different string",
                it2.previousSegmentEquals("different", 0, 9));

        // Edge case: the supplied substring is longer than the actual segment.
        NameIterator it3 = new NameIterator("a.b");
        while (it3.hasNext()) {
            it3.next(); // move to the end
        }
        assertFalse("Substring longer than segment should return false",
                it3.previousSegmentEquals("bb", 0, 2));

        // Edge case: empty substring (len == 0) – should be false because
        // a segment is never empty.
        NameIterator it4 = new NameIterator("x.y");
        while (it4.hasNext()) {
            it4.next(); // move to the end
        }
        assertFalse("Empty substring should not match a non‑empty segment",
                it4.previousSegmentEquals("", 0, 0));
    }
}
