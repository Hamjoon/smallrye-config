package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_previousSegmentEquals_11_SBTest {

    /**
     * Advances the iterator to the end of the name so that {@code previousSegmentEquals}
     * can be evaluated against the last segment (or the only segment when no delimiter is present).
     */
    private static void moveToEnd(NameIterator it) {
        while (it.hasNext()) {
            it.next();
        }
    }

    @Test
    public void testPreviousSegmentEquals() {
        // Simple positive match: the previous segment of "foo.bar" is "bar"
        NameIterator it1 = new NameIterator("foo.bar");
        moveToEnd(it1);
        assertTrue("Exact match of whole previous segment should succeed",
                it1.previousSegmentEquals("bar", 0, 3));

        // Simple negative match: different content
        NameIterator it2 = new NameIterator("foo.bar");
        moveToEnd(it2);
        assertFalse("Different content should fail",
                it2.previousSegmentEquals("baz", 0, 3));

        // Sub‑string match: only the last two characters of the previous segment
        NameIterator it3 = new NameIterator("foo.bar");
        moveToEnd(it3);
        assertTrue("Partial match of the tail of the previous segment should succeed",
                it3.previousSegmentEquals("ar", 0, 2));

        // Too long substring: the previous segment is shorter than the requested length
        NameIterator it4 = new NameIterator("foo.bar");
        moveToEnd(it4);
        assertFalse("Requesting more characters than the segment length should fail",
                it4.previousSegmentEquals("obar", 0, 4));

        // Delimiter encountered before the whole substring is consumed
        // The previous segment is "bar", we ask for "obar" (4 chars) – delimiter appears after 3 chars
        NameIterator it5 = new NameIterator("foo.bar");
        moveToEnd(it5);
        assertFalse("Delimiter before consuming all characters should cause failure",
                it5.previousSegmentEquals("obar", 0, 4));

        // Name with a single segment (no delimiter). The whole name is the previous segment.
        NameIterator it6 = new NameIterator("single");
        moveToEnd(it6);
        assertTrue("Whole name without delimiters should match when lengths are equal",
                it6.previousSegmentEquals("single", 0, 6));
        assertFalse("Requesting a longer substring than the single segment should fail",
                it6.previousSegmentEquals("singles", 0, 7));
    }
}
