package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_previousSegmentEquals_11_SBTest {

    @Test
    public void testPreviousSegmentEquals() {
        // Simple case: the iterator is positioned at the end of the name,
        // so the previous segment is the last one ("baz").
        NameIterator it1 = new NameIterator("foo.bar.baz");
        assertTrue("The last segment should match \"baz\"",
                it1.previousSegmentEquals("baz", 0, 3));
        assertFalse("The last segment should not match \"bar\"",
                it1.previousSegmentEquals("bar", 0, 3));

        // Move the iterator back one segment (to after "bar").
        // The NameIterator API does not expose a direct way to set the cursor,
        // but calling previousSegmentEquals once will advance the internal cursor
        // to the start of the previous segment. We can therefore call it a
        // dummy time to shift the cursor.
        it1.previousSegmentEquals("dummy", 0, 0); // advance cursor to after "bar"

        // Now the previous segment is "bar".
        assertTrue("After moving back, the previous segment should match \"bar\"",
                it1.previousSegmentEquals("bar", 0, 3));
        assertFalse("After moving back, the previous segment should not match \"foo\"",
                it1.previousSegmentEquals("foo", 0, 3));

        // Edge case: a name consisting of a single segment.
        NameIterator it2 = new NameIterator("single");
        assertTrue("Single‑segment name should match the whole segment",
                it2.previousSegmentEquals("single", 0, 6));
        assertFalse("Single‑segment name should not match a different string",
                it2.previousSegmentEquals("different", 0, 9));

        // Edge case: the supplied substring is longer than the actual segment.
        NameIterator it3 = new NameIterator("a.b");
        assertFalse("Substring longer than segment should return false",
                it3.previousSegmentEquals("bb", 0, 2));

        // Edge case: empty substring (len == 0) – should be true only if the
        // previous segment is also empty, which never happens, so we expect false.
        NameIterator it4 = new NameIterator("x.y");
        assertFalse("Empty substring should not match a non‑empty segment",
                it4.previousSegmentEquals("", 0, 0));
    }
}
