package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_nextSegmentEquals_7_SBTest {

    @Test
    public void testNextSegmentEquals() {
        // 1. Exact match – should return true
        NameIterator it1 = new NameIterator("foo.bar");
        assertTrue("Exact segment match failed", it1.nextSegmentEquals("foo", 0, 3));

        // 2. Segment longer than the compared substring – should return false
        NameIterator it2 = new NameIterator("foobar.baz");
        assertFalse("Longer segment incorrectly reported as equal", it2.nextSegmentEquals("foo", 0, 3));

        // 3. Different characters – should return false
        NameIterator it3 = new NameIterator("baz.qux");
        assertFalse("Mismatching characters incorrectly reported as equal", it3.nextSegmentEquals("foo", 0, 3));

        // 4. Matching the second segment – should return true
        // Use a single iterator and advance it after the first successful match
        NameIterator it4 = new NameIterator("alpha.beta");
        // first segment
        assertTrue("First segment match failed", it4.nextSegmentEquals("alpha", 0, 5));
        // advance to the next segment (the iterator is already positioned after the delimiter,
        // but calling nextSegment() ensures we move past any internal state)
        it4.nextSegment(); // discard the returned segment; we only need the position to be advanced
        // second segment
        assertTrue("Second segment match failed", it4.nextSegmentEquals("beta", 0, 4));

        // 5. Empty segment (name starts with a delimiter) – should return true only if len == 0
        NameIterator it5 = new NameIterator(".start");
        assertTrue("Empty segment with zero length should be true", it5.nextSegmentEquals("", 0, 0));
        // non‑empty comparison against an empty segment must be false
        NameIterator it5b = new NameIterator(".start");
        assertFalse("Non‑empty comparison against empty segment should be false", it5b.nextSegmentEquals("x", 0, 1));
    }
}
