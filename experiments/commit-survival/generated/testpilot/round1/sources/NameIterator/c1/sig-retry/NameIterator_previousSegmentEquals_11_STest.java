package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_previousSegmentEquals_11_STest {

    @Test
    public void testPreviousSegmentEquals() {
        // The name consists of three segments: "foo", "bar", "baz"
        NameIterator it = new NameIterator("foo.bar.baz");

        // Advance the iterator to the first segment ("foo")
        assertTrue(it.hasNext());
        it.next(); // move to "foo"

        // At this point the iterator is positioned after the first segment,
        // therefore the *previous* segment is "foo".
        // Verify that previousSegmentEquals correctly matches the whole segment.
        assertTrue(it.previousSegmentEquals("foo", 0, 3));

        // Verify that a non‑matching segment returns false.
        assertFalse(it.previousSegmentEquals("bar", 0, 3));

        // Verify that the method works with offsets/lengths that do not start at 0.
        // The substring "foo" appears inside the larger string "xxfooYY" at offset 2.
        assertTrue(it.previousSegmentEquals("xxfooYY", 2, 3));

        // Move to the second segment ("bar") and test again.
        assertTrue(it.hasNext());
        it.next(); // move to "bar"

        // Now the previous segment is "foo".
        assertTrue(it.previousSegmentEquals("foo", 0, 3));
        // The previous segment is not "baz".
        assertFalse(it.previousSegmentEquals("baz", 0, 3));
    }
}
